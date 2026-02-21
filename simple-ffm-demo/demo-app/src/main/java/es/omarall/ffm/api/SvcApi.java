package es.omarall.ffm.api;

/**
 * Public API for the svc native library. No FFM types leak through this interface.
 *
 * <p>Demonstrates the core FFM pattern: native operations are exposed as plain Java methods while
 * {@link java.lang.foreign.MemorySegment}, {@link java.lang.foreign.Arena}, and other FFM internals
 * remain hidden in the implementation.
 */
public interface SvcApi extends AutoCloseable {
  /** Adds two integers via the native library, with overflow detection. */
  int add(int a, int b);

  /** Formats a value into a human-readable string using the native library's buffer protocol. */
  String format(int value);

  /** Returns the native library's version string. */
  String version();

  @Override
  void close();
}
