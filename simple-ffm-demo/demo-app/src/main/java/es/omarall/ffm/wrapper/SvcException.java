package es.omarall.ffm.wrapper;

public class SvcException extends RuntimeException {
  @java.io.Serial private static final long serialVersionUID = 1L;

  private final int errorCode;

  public SvcException(int errorCode, String message) {
    super(message);
    this.errorCode = errorCode;
  }

  public SvcException(int errorCode, String message, Throwable cause) {
    super(message, cause);
    this.errorCode = errorCode;
  }

  public int getErrorCode() {
    return errorCode;
  }
}
