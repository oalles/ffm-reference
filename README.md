# ffm-reference

Practical reference project for **Java's Foreign Function & Memory API (FFM)** on JDK 25. Demonstrates how to safely call native C libraries from Java without JNI, using `jextract` for binding generation and modern JDK features like Virtual Threads, Scoped Values, and Structured Concurrency.

## Project structure

```
ffm-reference/
├── simple-ffm-demo/     Introductory FFM demo (C library + jextract + Java wrapper)
├── mymodbus/             Real-world FFM client: Modbus TCP over libmodbus
├── benchmarks/           JMH benchmarks: mymodbus FFM vs j2mod vs modbus4j
└── docs/                 Guides, design docs, and references
```

### simple-ffm-demo

A minimal, end-to-end example of the FFM workflow:

| Module | Purpose |
|---|---|
| `native-lib/` | Trivial C library (`svc.h/svc.c`) with opaque handles and error codes |
| `bindings/` | jextract-generated bindings (with manual fallback) |
| `demo-app/` | Java wrapper, public API (`SvcApi`), and demo `Main` |

**Quick start:**

```bash
# Run the simple demo (no jextract required)
cd simple-ffm-demo

# Build native library
make -C native-lib

# Compile (uses the fallback binding unless you enable the jextract profile)
mvn -pl demo-app -am compile

# Run
java --enable-native-access=ALL-UNNAMED --enable-preview \
  -cp demo-app/target/classes:bindings/target/classes \
  es.omarall.ffm.Main
```

On Windows, replace `:` with `;` in the `-cp` argument.

### mymodbus

A production-oriented Modbus TCP client built on FFM and `jextract` (targeting libmodbus). Features:

- **Auto-partitioning** of large register/coil reads (<=125 regs, <=2000 coils per PDU)
- **Virtual Threads** and **Platform Thread** session modes
- **ScopedValue-based deadlines** for timeout propagation
- **Echo readback** verification on writes
- **FakeModbusNative** for unit testing without libmodbus

**Quick start:**

```bash
# Unit tests (no native deps)
mvn test -pl mymodbus

# Full build with jextract (requires libmodbus-dev + JEXTRACT_BIN)
export JEXTRACT_BIN=/path/to/jextract
mvn -pl mymodbus compile

# Integration tests (requires Docker)
ENABLE_MODBUS_IT=true mvn verify -pl mymodbus
```

## Technologies

- **JDK 25** with preview features
- **FFM API** (`java.lang.foreign`) — Arena, MemorySegment, Linker, SymbolLookup
- **jextract** — automated native binding generation
- **Virtual Threads** (Project Loom)
- **Structured Concurrency** (`StructuredTaskScope`)
- **Scoped Values** (`ScopedValue`)
- **JMH** — microbenchmarking
- **Testcontainers** — integration testing with pymodbus

## Documentation

| Document | Description |
|---|---|
| [Docs index](docs/README.md) | Reading paths and documentation map |
| [Start Here: FFM Introduction](docs/ffm/intro.md) | What is FFM, why it replaces JNI, core concepts, and learning path |
| [Article: Foreign Memory Access with Java FFM](docs/ffm/article.md) | Article-style walkthrough of FFM concepts using this repo's code (simple-ffm-demo + mymodbus) |
| [Running simple-ffm-demo](simple-ffm-demo/docs/RUNNING.md) | How to build and run the simple demo |
| [FFM Guide](simple-ffm-demo/docs/FFM_GUIDE.md) | Step-by-step walkthrough of the demo architecture |
| [Design Notes](simple-ffm-demo/docs/NOTES.md) | Implementation notes for the simple demo |
| [Advanced demo examples](simple-ffm-demo/docs/ADVANCED.md) | Structs, callbacks (upcalls), and arena lifecycle patterns in simple-ffm-demo |
| [FFM Fundamentals](docs/ffm/fundamentals.md) | Deep-dive into FFM patterns (C API shape, bindings, wrapper rules) |
| [FFM Thread Safety](docs/ffm/thread-safety.md) | Thread-safety, confinement, and lifecycle rules for FFM wrappers/adapters, with examples from this repo |
| [JDK 25 Concurrency](docs/concurrency/jdk25-concurrency.md) | Background reference for Virtual Threads, Structured Concurrency, and FFM |
| [Hexagonal Architecture + FFM](docs/architecture/hexagonal-ffm.md) | How to model native libraries as ports/adapters, keeping FFM internals behind clean Java APIs |
| [FFM + Vector API](docs/ffm/vector-api.md) | How SIMD-style bulk processing complements FFM after data crosses into Java arrays |
| [mymodbus README](mymodbus/README.md) | Modbus TCP client overview, build instructions, tests |
| [Setup libmodbus](docs/modbus/setup-libmodbus.md) | Installing libmodbus on Linux, macOS, Windows |
| [Benchmark Assessment](docs/modbus/benchmark-assessment.md) | Analysis of FFM vs pure-Java Modbus performance |
| [Benchmarks README](benchmarks/README.md) | How to run JMH benchmarks and generate the report/charts |
| [Benchmark Report](report/BENCHMARK_REPORT.md) | Latest benchmark results and charts |
| [External References](docs/project/links.md) | Useful links about FFM and Modbus |

## Prerequisites

- **JDK 25** (with `--enable-preview`)
- **make** + C compiler (`gcc`, `clang`)
- **jextract** (optional — fallback bindings provided)
- **Docker** (optional — for mymodbus integration tests)

## Build

```bash
# Full build (all modules)
mvn clean compile

# Run simple-ffm-demo tests (requires libsvc.so)
make -C simple-ffm-demo/native-lib
mvn test -pl simple-ffm-demo/demo-app -am

# Run mymodbus unit tests (no native deps)
mvn test -pl mymodbus

# Run mymodbus with jextract backend (requires libmodbus-dev + jextract)
export JEXTRACT_BIN=/path/to/jextract
mvn -pl mymodbus compile

# Run integration tests (requires Docker)
ENABLE_MODBUS_IT=true mvn verify -pl mymodbus

# Run benchmarks (mymodbus-FFM vs j2mod vs modbus4j)
mvn -pl mymodbus install -DskipTests
mvn -pl benchmarks -Pbenchmark package
java -jar benchmarks/target/benchmarks.jar
```

## License

MIT License. See [LICENSE](LICENSE) for details.
