package es.omarall.mymodbus.api;

/** ModbusException: protocol/transport/timeout errors. */
public class ModbusException extends Exception {
  private final Kind kind;
  private final int exceptionCode;

  public ModbusException(Kind kind, String msg) {
    super(msg);
    this.kind = kind;
    this.exceptionCode = 0;
  }

  public ModbusException(Kind kind, String msg, Throwable cause) {
    super(msg, cause);
    this.kind = kind;
    this.exceptionCode = 0;
  }

  public ModbusException(int exceptionCode, String msg) {
    super(msg);
    this.kind = Kind.PROTOCOL_EXCEPTION;
    this.exceptionCode = exceptionCode;
  }

  public Kind kind() {
    return kind;
  }

  public int exceptionCode() {
    return exceptionCode;
  }

  public enum Kind {
    PROTOCOL_EXCEPTION,
    IO_TIMEOUT,
    IO_ERROR,
    DISCONNECTED,
    CANCELED,
    INTERNAL,
    CIRCUIT_OPEN
  }
}
