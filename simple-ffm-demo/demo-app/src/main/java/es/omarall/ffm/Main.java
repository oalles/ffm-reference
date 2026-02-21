package es.omarall.ffm;

import es.omarall.ffm.api.SvcApi;
import es.omarall.ffm.wrapper.SvcNativeWrapper;

public final class Main {
  private Main() {}

  static void main(String[] args) {
    try (SvcApi svc = new SvcNativeWrapper()) {
      int sum = svc.add(3, 4);
      IO.println("sum=" + sum);
      IO.println("format=" + svc.format(sum));
      IO.println("version=" + svc.version());
    }
  }
}
