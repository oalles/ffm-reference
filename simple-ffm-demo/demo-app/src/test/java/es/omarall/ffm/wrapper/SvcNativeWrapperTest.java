package es.omarall.ffm.wrapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import es.omarall.ffm.api.SvcAdvancedApi;
import es.omarall.ffm.api.SvcApi;
import es.omarall.ffm.api.SvcPoint;
import java.util.function.IntUnaryOperator;
import org.junit.jupiter.api.Test;

class SvcNativeWrapperTest {
  @Test
  void testAdd() {
    try (SvcApi svc = new SvcNativeWrapper()) {
      assertEquals(7, svc.add(3, 4));
    }
  }

  @Test
  void testFormat() {
    try (SvcApi svc = new SvcNativeWrapper()) {
      assertEquals("result=7", svc.format(7));
    }
  }

  @Test
  void testVersion() {
    try (SvcApi svc = new SvcNativeWrapper()) {
      String version = svc.version();
      assertNotNull(version);
      assertTrue(version.startsWith("svc/"));
    }
  }

  @Test
  void testStructRoundtrip() {
    try (SvcAdvancedApi svc = new SvcNativeWrapper()) {
      SvcPoint p = svc.makePoint(10, 20);
      assertEquals(new SvcPoint(10, 20), p);
      assertEquals(30, svc.pointSum(p));
    }
  }

  @Test
  void testVec8() {
    try (SvcAdvancedApi svc = new SvcNativeWrapper()) {
      int[] v = svc.vec8(100);
      assertEquals(8, v.length);
      assertEquals(100, v[0]);
      assertEquals(107, v[7]);
    }
  }

  @Test
  void testCallbackUpcall() {
    try (SvcAdvancedApi svc = new SvcNativeWrapper()) {
      IntUnaryOperator twice = v -> v * 2;
      assertEquals(14, svc.applyInt(7, twice));
    }
  }
}
