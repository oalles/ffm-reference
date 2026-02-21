package es.omarall.mymodbus.concurrency;

import java.time.Duration;

/** Deadline ScopedValue for per-operation/batch time budgets. */
public final class Deadlines {

  public static final ScopedValue<Deadline> DEADLINE = ScopedValue.newInstance();

  private Deadlines() {}

  /** Monotonic-clock deadline based on {@link System#nanoTime()}. */
  public record Deadline(long deadlineNanos) {
    public Deadline(Duration duration) {
      this(System.nanoTime() + duration.toNanos());
    }

    public boolean expired() {
      return System.nanoTime() - deadlineNanos >= 0;
    }

    public Duration remaining() {
      long left = deadlineNanos - System.nanoTime();
      return left <= 0 ? Duration.ZERO : Duration.ofNanos(left);
    }
  }
}
