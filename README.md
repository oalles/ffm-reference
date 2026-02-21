# ffm-reference

Practical reference project for **Java's Foreign Function & Memory API (FFM)** on JDK 25. Demonstrates how to safely call native C libraries from Java without JNI, using `jextract` for binding generation and modern JDK features.

## Project structure

```
ffm-reference/
├── simple-ffm-demo/     Introductory FFM demo (C library + jextract + Java wrapper)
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

## Technologies

- **JDK 25** with preview features
- **FFM API** (`java.lang.foreign`) — Arena, MemorySegment, Linker, SymbolLookup
- **jextract** — automated native binding generation

## Documentation

| Document | Description |
|---|---|
| [Docs index](docs/README.md) | Reading paths and documentation map |
| [Start Here: FFM Introduction](docs/ffm/intro.md) | What is FFM, why it replaces JNI, core concepts, and learning path |
| [Running simple-ffm-demo](simple-ffm-demo/docs/RUNNING.md) | How to build and run the simple demo |
| [FFM Guide](simple-ffm-demo/docs/FFM_GUIDE.md) | Step-by-step walkthrough of the demo architecture |
| [Design Notes](simple-ffm-demo/docs/NOTES.md) | Implementation notes for the simple demo |
| [Advanced demo examples](simple-ffm-demo/docs/ADVANCED.md) | Structs, callbacks (upcalls), and arena lifecycle patterns |
| [FFM Fundamentals](docs/ffm/fundamentals.md) | Deep-dive into FFM patterns (C API shape, bindings, wrapper rules) |
| [FFM + Vector API](docs/ffm/vector-api.md) | How SIMD-style bulk processing complements FFM |
| [External References](docs/project/links.md) | Useful links about FFM |

## Prerequisites

- **JDK 25** (with `--enable-preview`)
- **make** + C compiler (`gcc`, `clang`)
- **jextract** (optional — fallback bindings provided)

## Build

```bash
# Build native library
make -C simple-ffm-demo/native-lib

# Compile
mvn clean compile

# Run simple-ffm-demo tests (requires libsvc.so)
mvn test -pl simple-ffm-demo/demo-app -am
```

## License

MIT License. See [LICENSE](LICENSE) for details.
