# Start Here: Introduction to Java's Foreign Function & Memory API

This guide is for Java developers who have never used the FFM API. It explains what FFM is, why it replaces JNI, and walks through the core concepts with code from this project.

## What is FFM?

The **Foreign Function & Memory (FFM) API** (`java.lang.foreign`) is Java's modern replacement for JNI (Java Native Interface). It allows Java programs to:

- **Call native C/C++ functions** directly (downcalls) without writing C glue code.
- **Allocate and manipulate native memory** safely from Java, with deterministic lifetimes.
- **Generate bindings automatically** from C headers using the `jextract` tool.

FFM was finalized in JDK 22 ([JEP 454](https://openjdk.org/jeps/454)) and continues to receive enhancements in JDK 25 with preview features like Structured Concurrency and Scoped Values.

## Why FFM over JNI?

| Aspect | JNI | FFM |
|--------|-----|-----|
| **Safety** | Manual memory management, easy to crash the JVM | `Arena` and `MemorySegment` enforce lifetimes; use-after-free is prevented |
| **Boilerplate** | Requires C glue code, `javah`/`javac -h`, `.so`/`.dll` compilation | Zero glue code; call native functions directly from Java |
| **Tooling** | Manual header translation | `jextract` generates complete bindings from C headers |
| **Performance** | Significant crossing overhead | Optimized downcalls with minimal overhead; zero-copy possible |
| **Memory** | `ByteBuffer` (limited to 2 GB), manual `malloc`/`free` | `MemorySegment` (no size limit), automatic cleanup via `Arena` |
| **Debugging** | Errors often manifest as JVM crashes | Exceptions with clear messages; no JVM crashes from API misuse |

## Core concepts

### Arena — lifetime management for native memory

An `Arena` controls the lifetime of all native memory allocated through it. When the arena is closed, all its memory is freed. This prevents memory leaks and use-after-free bugs.

```java
// Confined arena: single-thread, freed when the try block exits
try (Arena arena = Arena.ofConfined()) {
    MemorySegment buffer = arena.allocate(1024);  // 1 KB native memory
    // use buffer...
}  // buffer is automatically freed here

// Shared arena: can be used across threads
Arena shared = Arena.ofShared();
MemorySegment segment = shared.allocate(256);
// ... pass segment to other threads ...
shared.close();  // explicitly free when done
```

**When to use which:**
- `Arena.ofConfined()` — default choice. Use for per-operation allocations (e.g., one Modbus read).
- `Arena.ofShared()` — when memory must be accessed from multiple threads (e.g., a native context handle kept as a field).

### MemorySegment — typed view over native memory

A `MemorySegment` is a reference to a contiguous region of native (off-heap) memory. You read and write typed values using `ValueLayout`:

```java
try (Arena arena = Arena.ofConfined()) {
    // Allocate space for one int
    MemorySegment out = arena.allocate(ValueLayout.JAVA_INT);

    // After a native call fills it:
    int value = out.get(ValueLayout.JAVA_INT, 0);  // read at offset 0

    // Allocate a C string
    MemorySegment str = arena.allocateFrom("hello");  // UTF-8 null-terminated

    // Read a C string returned by native code
    String result = someSegment.getString(0);
}
```

### Linker + FunctionDescriptor — calling native functions (downcalls)

The `Linker` creates a `MethodHandle` that calls a native function. You describe the function signature with `FunctionDescriptor`:

```java
// Look up the native function
Linker linker = Linker.nativeLinker();
SymbolLookup lookup = SymbolLookup.loaderLookup();
MemorySegment symbol = lookup.find("svc_add").orElseThrow();

// Describe the C signature: int svc_add(void*, int, int, int*)
FunctionDescriptor desc = FunctionDescriptor.of(
    ValueLayout.JAVA_INT,       // return type
    ValueLayout.ADDRESS,        // svc_ctx*
    ValueLayout.JAVA_INT,       // a
    ValueLayout.JAVA_INT,       // b
    ValueLayout.ADDRESS          // int* out_sum
);

// Create the downcall handle
MethodHandle svcAdd = linker.downcallHandle(symbol, desc);

// Call it
int rc = (int) svcAdd.invokeExact(ctx, 2, 3, outSegment);
```

In practice, **you rarely write this by hand**. The `jextract` tool generates all of this automatically.

### SymbolLookup — finding native symbols

`SymbolLookup` locates native functions and global variables in loaded libraries:

```java
// Look up symbols from libraries loaded via System.load/loadLibrary
SymbolLookup lookup = SymbolLookup.loaderLookup();
MemorySegment fn = lookup.find("svc_version").orElseThrow();

// Or look up from the default C library (libc)
SymbolLookup stdlib = Linker.nativeLinker().defaultLookup();
MemorySegment strlen = stdlib.find("strlen").orElseThrow();
```

### jextract — automated binding generation from C headers

`jextract` reads a C header file and generates a Java class with static methods for every function, constant, and type. This eliminates manual `Linker`/`FunctionDescriptor` boilerplate.

```bash
# Generate bindings from svc.h
jextract \
  -t es.omarall.ffm.nativeapi \
  --header-class-name svc_h \
  -l svc \
  -I native-lib/src/main/native \
  native-lib/src/main/native/svc.h \
  --output bindings/target/generated-sources/jextract
```

This produces a class `svc_h` with methods like:

```java
// Generated — you just call them
MemorySegment ctx = svc_h.svc_create();
int rc = svc_h.svc_add(ctx, 2, 3, outSegment);
String version = svc_h.svc_version().getString(0);
svc_h.svc_destroy(ctx);
```

## The wrapper pattern

A well-designed FFM project has four layers. The public API never exposes `MemorySegment` or any FFM type:

```
Public API  →  Wrapper  →  Binding (jextract)  →  Native C library
(SvcApi)       (SvcNativeWrapper)  (svc_h)         (libsvc.so)
```

### Layer 1: C library

A C library with an opaque handle, error codes, and buffer operations. From this project's `svc.h`:

```c
typedef struct svc_ctx svc_ctx;

svc_ctx* svc_create(void);
void     svc_destroy(svc_ctx* ctx);
int      svc_add(svc_ctx* ctx, int a, int b, int* out_sum);
int      svc_format_result(svc_ctx* ctx, int value, char* out_buffer, size_t len);
const char* svc_version(void);
```

### Layer 2: jextract binding

`jextract` generates `svc_h` with static methods matching every C function. You call `svc_h.svc_add(ctx, a, b, out)` and it performs the downcall.

### Layer 3: Java wrapper

The wrapper handles memory management, error mapping, and library loading. It uses `Arena.ofConfined()` for each operation:

```java
// From simple-ffm-demo/demo-app — SvcNativeWrapper.java (simplified)
public final class SvcNativeWrapper implements SvcApi {
    private final MemorySegment ctx;

    public SvcNativeWrapper() {
        this.ctx = svc_h.svc_create();
        if (ctx == MemorySegment.NULL) {
            throw new IllegalStateException("svc_create returned NULL");
        }
    }

    @Override
    public int add(int a, int b) {
        try (Arena arena = Arena.ofConfined()) {
            MemorySegment out = arena.allocate(JAVA_INT);
            int rc = svc_h.svc_add(ctx, a, b, out);
            if (rc != svc_h.SVC_OK) throw mapError("svc_add", rc);
            return out.get(JAVA_INT, 0);
        }
    }

    @Override
    public void close() {
        svc_h.svc_destroy(ctx);
    }
}
```

Key patterns:
- **Confined arena per operation**: allocations are freed when the `try` block exits.
- **Error mapping**: native return codes are translated to Java exceptions.
- **Opaque handle**: the `MemorySegment ctx` is kept as a field and freed in `close()`.

### Layer 4: Public API

A clean Java interface with no FFM types:

```java
public interface SvcApi extends AutoCloseable {
    int add(int a, int b);
    String format(int value);
    String version();
    void close();
}
```

Consumers use `SvcApi` without knowing that native code is involved.

## Running the demo

The `simple-ffm-demo` module demonstrates this entire workflow:

```bash
# Run from the simple demo directory
cd simple-ffm-demo

# 1. Build the C library
make -C native-lib

# 2. Compile Java
mvn -pl demo-app -am compile

# 3. Run
java --enable-native-access=ALL-UNNAMED --enable-preview \
  -cp demo-app/target/classes:bindings/target/classes \
  es.omarall.ffm.Main
```

On Windows, replace `:` with `;` in the `-cp` argument.

## Learning path

Now that you understand the basics, explore the project in this order:

| Step | Resource | What you'll learn |
|------|----------|-------------------|
| 1 | [`simple-ffm-demo/`](../simple-ffm-demo/) | Hands-on: build a C library, generate bindings, write a wrapper |
| 2 | [`docs/ffm/fundamentals.md`](fundamentals.md) | Deep-dive into FFM patterns: arenas, buffers, error handling, jextract |
| 3 | [`mymodbus/`](../mymodbus/) | Real-world patterns: production Modbus client with sessions, partitioning, deadlines |
| 4 | [`docs/concurrency/jdk25-concurrency.md`](../concurrency/jdk25-concurrency.md) | Virtual Threads + Structured Concurrency + FFM: modern concurrency for native interop |
| 5 | [`benchmarks/`](../../benchmarks/) | JMH benchmarks comparing FFM-based Modbus client against pure-Java alternatives |
| 6 | [`report/BENCHMARK_REPORT.md`](../../report/BENCHMARK_REPORT.md) | Benchmark results with statistical analysis and performance charts |

## Key JDK flags

FFM requires explicit opt-in at runtime:

```bash
# Required: allow native access
--enable-native-access=ALL-UNNAMED

# Required for JDK 25 preview features (Structured Concurrency, Scoped Values)
--enable-preview
```

## Further reading

- [JEP 454: Foreign Function & Memory API](https://openjdk.org/jeps/454) — the specification
- [jextract documentation](https://jdk.java.net/jextract/) — binding generation tool
- [Project Panama](https://openjdk.org/projects/panama/) — the umbrella project
- [JEP 462: Structured Concurrency](https://openjdk.org/jeps/462) — task lifecycle management
- [JEP 464: Scoped Values](https://openjdk.org/jeps/464) — lightweight thread-local alternatives
