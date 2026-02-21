# FFM + jextract guide (JDK 25)

This repository is a compact reference for the **Foreign Function & Memory (FFM)** API and **jextract**. The intent is
simple: start from a C header (`svc.h`), generate low-level bindings, then layer a small Java wrapper that hides all FFM
internals from the public API.

## Architecture at a glance

- `native-lib/` — C source and Makefile (`svc.h`, `svc.c`). Produces `libsvc.so` / `libsvc.dylib` / `svc.dll`.
- `bindings/` — Maven module that **runs jextract** (profile `jextract`) and publishes the low-level binding class
  `es.omarall.ffm.nativeapi.svc_h`.
- `demo-app/` — Java wrapper (`SvcNativeWrapper`) + public API (`SvcApi`) + runnable demo (`Main`).

The generated binding (or fallback stub) exposes `MemorySegment` and low-level downcalls. The wrapper isolates that
complexity and returns only Java primitives and strings.

## FFM patterns used here

- **Resource lifetimes**: each operation uses `Arena.ofConfined()` for temporary allocations.
- **Opaque handles**: `svc_create()` returns a pointer stored as `MemorySegment` and freed via `svc_destroy()`.
- **Strings/buffers**: the wrapper allocates an output buffer and retries on `SVC_E_BUFFER_TOO_SMALL`.
- **Error mapping**: negative return codes are translated into Java exceptions (see `SvcNativeWrapper`).

## About the binding class (`svc_h`)

When the `jextract` profile runs, it generates `svc_h` under:

```
bindings/target/generated-sources/jextract/es/omarall/ffm/nativeapi/svc_h.java
```

Because jextract is not always available, the repo includes a **fallback stub** at:

```
bindings/src/main/java/es/omarall/ffm/nativeapi/svc_h.java
```

This fallback is excluded from compilation when the `jextract` profile is active, so the real generated class takes its
place. That keeps the project buildable out-of-the-box while still supporting the full jextract flow.

## Source references

- C API: `native-lib/src/main/native/svc.h` and `native-lib/src/main/native/svc.c`
- Binding API: `bindings/src/main/java/es/omarall/ffm/nativeapi/svc_h.java`
- Java wrapper: `demo-app/src/main/java/es/omarall/ffm/wrapper/SvcNativeWrapper.java`
- Public API: `demo-app/src/main/java/es/omarall/ffm/api/SvcApi.java`

For step-by-step commands, see `docs/RUNNING.md`.

For advanced examples (structs, callbacks, arena lifecycle), see `docs/ADVANCED.md`.
