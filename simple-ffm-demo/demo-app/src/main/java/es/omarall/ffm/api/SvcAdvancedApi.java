package es.omarall.ffm.api;

import java.util.function.IntUnaryOperator;

/**
 * Extended API surface for the {@code svc} native demo library.
 *
 * <p>These methods exist as learning examples for more complex native shapes (structs, fixed-size
 * arrays, callbacks). No FFM types leak through this interface.
 */
public interface SvcAdvancedApi extends SvcApi {
  /** Creates a native point (struct output) and returns it as a Java record. */
  SvcPoint makePoint(int x, int y);

  /** Passes a point struct as input and returns a native-computed sum (struct input). */
  int pointSum(SvcPoint p);

  /** Returns a fixed-size vector filled in native code (struct with an embedded array). */
  int[] vec8(int start);

  /** Calls into native code which invokes a Java callback (upcall) and returns the result. */
  int applyInt(int value, IntUnaryOperator op);
}
