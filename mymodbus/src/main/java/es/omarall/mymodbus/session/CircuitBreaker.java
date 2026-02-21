package es.omarall.mymodbus.session;

import es.omarall.mymodbus.api.ModbusException;
import es.omarall.mymodbus.observability.ModbusMetrics;
import java.time.Duration;

/**
 * Per-session circuit breaker with three states: CLOSED, OPEN, HALF_OPEN.
 *
 * <p>When disabled (failureThreshold == 0), all methods are no-ops.
 */
final class CircuitBreaker {

  enum State {
    CLOSED,
    OPEN,
    HALF_OPEN
  }

  private final int failureThreshold;
  private final long resetTimeoutNanos;
  private final Object lock = new Object();

  private State state = State.CLOSED;
  private int consecutiveFailures;
  private long openedAtNanos;

  CircuitBreaker(int failureThreshold, Duration resetTimeout) {
    this.failureThreshold = failureThreshold;
    this.resetTimeoutNanos = resetTimeout.toNanos();
  }

  boolean isDisabled() {
    return failureThreshold == 0;
  }

  void acquirePermission() throws ModbusException {
    if (isDisabled()) return;
    synchronized (lock) {
      if (state == State.OPEN) {
        if (System.nanoTime() - openedAtNanos >= resetTimeoutNanos) {
          state = State.HALF_OPEN;
        } else {
          throw new ModbusException(ModbusException.Kind.CIRCUIT_OPEN, "circuit breaker is open");
        }
      }
    }
  }

  void recordResult(boolean retryableFailure) {
    if (isDisabled()) return;
    synchronized (lock) {
      if (retryableFailure) {
        consecutiveFailures++;
        if (state == State.HALF_OPEN || consecutiveFailures >= failureThreshold) {
          tripOpen();
        }
      } else {
        consecutiveFailures = 0;
        state = State.CLOSED;
      }
    }
  }

  private void tripOpen() {
    state = State.OPEN;
    openedAtNanos = System.nanoTime();
    ModbusMetrics.recordCircuitBreakerTrip();
  }

  State state() {
    synchronized (lock) {
      return state;
    }
  }
}
