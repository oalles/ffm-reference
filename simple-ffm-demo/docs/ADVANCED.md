# Advanced FFM Examples (Complex Types, Arenas, Callbacks)

This document extends the `simple-ffm-demo` walkthrough with **advanced interop shapes** that you will encounter in real
native libraries:

- **Structs** (output + input)
- **Structs with embedded fixed-size arrays**
- **Callbacks** (native code calling back into Java via an *upcall stub*)
- **Arena lifecycle patterns** beyond “confined per operation”

Prerequisites and build/run steps are unchanged; see `simple-ffm-demo/docs/RUNNING.md`.

---

## 1) Complex native types added to `svc.h`

The demo native library now contains extra types and functions:

- `simple-ffm-demo/native-lib/src/main/native/svc.h`
- `simple-ffm-demo/native-lib/src/main/native/svc.c`

### 1.1) `svc_point` (struct)

```c
typedef struct {
  int x;
  int y;
} svc_point;

int svc_make_point(svc_ctx* ctx, int x, int y, svc_point* out_point);
int svc_point_sum(svc_ctx* ctx, const svc_point* p, int* out_sum);
```

This gives you two key shapes:

- **struct output** (`out_point`)
- **struct input** (`const svc_point* p`)

### 1.2) `svc_vec8` (struct with embedded array)

```c
typedef struct {
  int count;
  int values[8];
} svc_vec8;

int svc_fill_vec8(svc_ctx* ctx, int start, svc_vec8* out_vec);
```

This models a common C pattern: “return multiple values” via a struct containing an array.

---

## 2) Java API: complex types without leaking FFM

The public Java-facing surface stays “clean Java”:

- `simple-ffm-demo/demo-app/src/main/java/es/omarall/ffm/api/SvcAdvancedApi.java`
- `simple-ffm-demo/demo-app/src/main/java/es/omarall/ffm/api/SvcPoint.java`

`SvcNativeWrapper` implements `SvcAdvancedApi` and keeps all `MemorySegment`/`Arena` code internal:

- `simple-ffm-demo/demo-app/src/main/java/es/omarall/ffm/wrapper/SvcNativeWrapper.java`

### 2.1) Manual layout definition (why it exists even with jextract)

jextract can generate layouts and accessors for structs, but for learning purposes this repo shows the manual approach
too:

- define a `StructLayout`
- allocate a segment with that layout
- read/write fields using offsets

This is useful when:

- you want to understand what jextract is doing
- you need a small “hand-written” layout for a specific use case

---

## 3) Callback example (native → Java): upcalls

The C library defines a function pointer type and a function that invokes it:

```c
typedef int (*svc_int_callback)(int value, void* user_data);
int svc_apply_int(svc_ctx* ctx, int value, svc_int_callback cb, void* user_data, int* out_value);
```

In Java (`SvcNativeWrapper#applyInt`), we:

1) take an `IntUnaryOperator`
2) build a `MethodHandle` to `applyAsInt(int)`
3) adapt it to match the native callback signature `(int, void*) -> int`
4) create an **upcall stub** using `Linker.upcallStub(...)`
5) pass that stub pointer to native code

### Arena lifecycle for upcalls

The upcall stub must stay alive while native code may call it.

In this demo the call is synchronous, so it’s safe to allocate the stub inside a confined arena inside the method:

- arena opens
- upcall stub is created inside the arena
- native function is called and returns
- arena closes

If you ever store a callback pointer for later use (async / background native threads), you must allocate the stub in an
arena whose lifetime you control explicitly (typically `Arena.ofShared()` owned by the adapter and closed in `close()`).

---

## 4) Arena lifecycle patterns (beyond “confined per operation”)

### 4.1) Confined per operation (default safe choice)

Used throughout this repo:

```java
try (Arena a = Arena.ofConfined()) {
  // allocate scratch segments, call native, copy out
}
```

It’s deterministic, thread-confined, and prevents most lifetime bugs.

### 4.2) Shared arena for long-lived resources

Use `Arena.ofShared()` when you need off-heap memory to outlive a single method and possibly be accessed across
threads—but:

- you must synchronize concurrent access yourself
- you must ensure `close()` cannot race with in-flight operations

`mymodbus` demonstrates the “serialize close + ops” rule at the session layer (see `ModbusSession`).

### 4.3) Slicing allocator (bump allocation inside one arena)

If you need many small allocations during a single operation, you can allocate one big segment and slice it:

```java
MemorySegment base = arena.allocate(1024);
MemorySegment a = base.asSlice(0, 64);
MemorySegment b = base.asSlice(64, 128);
```

This can reduce allocation overhead, but it’s easy to make mistakes:

- alignment requirements
- bounds tracking
- not reusing slices concurrently

For most applications, stick to “allocate what you need inside a confined arena” unless profiling shows it matters.

---

## 5) Where to go next

- Thread safety rules for wrappers/adapters: `docs/ffm/thread-safety.md`
- Ports & adapters lens for native libraries: `docs/architecture/hexagonal-ffm.md`
- Full FFM article-style walkthrough: `docs/ffm/article.md`
