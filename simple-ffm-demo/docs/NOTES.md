# Design notes

These notes capture the rationale behind the C API and the Java wrapper.

## C API shape

The native API intentionally uses:

- An **opaque handle** (`svc_ctx*`) created/destroyed by `svc_create()` / `svc_destroy()`
- **Return codes** for error handling (`SVC_OK`, `SVC_E_NULL`, `SVC_E_RANGE`, `SVC_E_BUFFER_TOO_SMALL`)
- **Out parameters** (`int* out_sum`) and **output buffers** (`char* out_buffer` + size)
- A **version function** returning a static C string

This mirrors the patterns you will find in real-world C libraries and makes the FFM wrapper more realistic.

## Java wrapper rules

- The public API never exposes `MemorySegment` or `Arena`.
- Each method uses `Arena.ofConfined()` for temporary allocations and copies native data into Java types.
- Errors are converted to Java exceptions with clear messages.

## Buffer strategy

`svc_format_result` may return `SVC_E_BUFFER_TOO_SMALL`. The wrapper retries with a larger buffer up to a fixed cap.
This is the recommended FFM pattern for C APIs that require caller-provided output buffers.
