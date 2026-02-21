# Build and run

This demo targets **JDK 25** and the FFM API.

All commands below assume your current directory is `simple-ffm-demo/`:

```bash
cd simple-ffm-demo
```

## Prerequisites

- JDK 25
- `make` + a C compiler (`cc`, `clang`, or `gcc`)
- `jextract` binary (**optional**) — set `JEXTRACT_BIN` or pass `-Djextract.bin=...`

## 1) Build the native library

```bash
make -C native-lib
```

Artifacts (by OS):
- Linux: `native-lib/libsvc.so`
- macOS: `native-lib/libsvc.dylib`
- Windows: `native-lib/svc.dll`

## 2) (Optional) Generate bindings with jextract

```bash
mvn -pl bindings -am -Pjextract -Djextract.bin=/path/to/jextract generate-sources
```

If you set `JEXTRACT_BIN`, you can omit the `-Djextract.bin` flag. The profile fails fast with a clear message if
neither is provided.

Generated sources are written to:

```
bindings/target/generated-sources/jextract
```

These sources are added automatically to the Maven source roots via `build-helper-maven-plugin`.

### Fallback binding

If you skip this step, the project compiles using the fallback binding at:

```
bindings/src/main/java/es/omarall/ffm/nativeapi/svc_h.java
```

When the `jextract` profile runs, the fallback is excluded from compilation to avoid duplicate classes.

## 3) Build and run the demo

```bash
mvn -pl demo-app -am compile

java --enable-native-access=ALL-UNNAMED --enable-preview \
  -cp demo-app/target/classes:bindings/target/classes \
  es.omarall.ffm.Main
```

On Windows, replace `:` with `;` in the `-cp` argument.

### Library resolution

The wrapper loads the native library from:

1. `-Dsvc.library.path=/absolute/path/to/libsvc.so` (or `.dylib` / `.dll`), or
2. `SVC_LIBRARY_PATH` environment variable, or
3. `native-lib/<libfilename>` relative to the current working directory (`libsvc.so` / `libsvc.dylib` / `svc.dll`).

If you run the commands above from `simple-ffm-demo/` and have built the native library, you should not need any extra
configuration. If you run from elsewhere (e.g. the repo root), pass `-Dsvc.library.path=...`.

## 4) Run tests

```bash
mvn -pl demo-app -am test
```

Tests require the native library to be built and accessible. Use `-Dsvc.library.path=...` if you run tests from a
different working directory.
