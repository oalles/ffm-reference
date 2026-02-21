# mymodbus — Modbus TCP client over FFM/libmodbus

A production-oriented **Modbus TCP client** for Java, built on the **Foreign Function & Memory (FFM) API** (JDK 25) and **libmodbus**. Designed for safe native interop, modern concurrency, and observability.

## Architecture

```
es.omarall.mymodbus
├─ api/                  High-level public API and DTOs
│   ├─ ModbusClient      Read/write coils, registers (sync interface)
│   ├─ ModbusClients     Factory: creates configured client instances
│   ├─ ModbusOptions     Connection and behavior configuration
│   └─ ModbusException   Typed error hierarchy (IO_TIMEOUT, IO_ERROR, PROTOCOL_EXCEPTION)
├─ nativeport/           FFM layer (jextract bindings + native port abstraction)
│   ├─ ModbusNative      SPI: contract for native Modbus operations
│   └─ LibModbusJextract Implementation using jextract-generated bindings
├─ session/              Session management and execution strategies
│   └─ ModbusSession     1 connection = 1 in-flight request; auto-partitioning, echo readback
├─ concurrency/          Deadline propagation and batch orchestration
│   └─ Deadlines         ScopedValue<Deadline> for timeout propagation
├─ observability/        Metrics hooks (latency, errors, in-flight)
│   └─ ModbusMetrics     No-op hooks; concrete integration deferred to a starter
└─ support/              Testing utilities
    └─ FakeModbusNative  In-memory test double for unit testing
```

## Key features

- **Native FFM backend**: jextract-generated bindings to libmodbus — zero JNI, type-safe downcalls.
- **Auto-partitioning**: large register/coil reads are split automatically (<=125 registers, <=2000 coils per PDU).
- **Session modes**: `VIRTUAL_THREAD` (default) and `PLATFORM_THREAD` (for pinning isolation).
- **ScopedValue deadlines**: timeout propagation via `ScopedValue<Deadline>`, expired deadlines map to `IO_TIMEOUT`.
- **Echo readback**: optional verification after writes (registers and coils).
- **Error mapping**: libmodbus errno mapped to typed `ModbusException.Kind` (IO_TIMEOUT, DISCONNECTED, PROTOCOL_EXCEPTION, IO_ERROR).
- **FakeModbusNative**: in-memory test double for unit testing without libmodbus.

**Architecture lens:** `ModbusNative` acts as an outbound port; `LibModbusJextract` (FFM) and `FakeModbusNative` (tests) are adapters.
See [Hexagonal Architecture + FFM](../docs/architecture/hexagonal-ffm.md) for a ports/adapters walkthrough using this module.

## Prerequisites

- **JDK 25** with `--enable-preview`
- **libmodbus** development headers (see [Setup libmodbus](../docs/modbus/setup-libmodbus.md))
- **jextract 25** (set `JEXTRACT_BIN` env var or `-Djextract.bin=...`)
- **Docker** (for integration tests with pymodbus)

## Building

### Compile

```bash
export JEXTRACT_BIN=/path/to/jextract
mvn -pl mymodbus compile
```

This will:
1. Validate that `JEXTRACT_BIN` is set
2. Run jextract against libmodbus headers to generate bindings (defaults to `/usr/include/modbus/modbus.h`)
3. Compile both the generated bindings and `LibModbusJextract`

If your headers are not in the default location (e.g. Homebrew on macOS or MSYS2 on Windows), override:

```bash
mvn -pl mymodbus compile \
  -Dlibmodbus.include.dir=/path/to/include/modbus \
  -Dlibmodbus.header=/path/to/include/modbus/modbus.h
```

### Unit tests

```bash
mvn test -pl mymodbus
```

Unit tests use `FakeModbusNative` and do not require libmodbus at runtime.

### Integration tests (requires Docker)

```bash
export JEXTRACT_BIN=/path/to/jextract
ENABLE_MODBUS_IT=true mvn verify -pl mymodbus
```

This launches a pymodbus server via Testcontainers and runs the full integration test suite:
- Read/write roundtrips (registers, coils, discrete inputs)
- Auto-partitioning of large reads (>125 registers)
- Echo readback verification
- Connection refused handling
- Expired deadline timeout mapping

### Benchmarks (cross-library comparison)

```bash
export JEXTRACT_BIN=/path/to/jextract
mvn -pl mymodbus install -DskipTests
mvn -pl benchmarks -Pbenchmark package
java -jar benchmarks/target/benchmarks.jar
```

Compares mymodbus-FFM vs j2mod vs modbus4j for read/write latency.

See [Setup libmodbus](../docs/modbus/setup-libmodbus.md) for per-OS installation instructions.
