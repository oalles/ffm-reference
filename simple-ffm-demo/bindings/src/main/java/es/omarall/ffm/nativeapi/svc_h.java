package es.omarall.ffm.nativeapi;

import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;
import static java.lang.foreign.ValueLayout.JAVA_LONG;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;

/**
 * Fallback binding used when jextract is not available.
 *
 * <p>When running the Maven profile "jextract", this source is excluded and replaced by the real
 * jextract output under target/generated-sources/jextract.
 */
public final class svc_h {
  private static final Linker LINKER = Linker.nativeLinker();
  private static final SymbolLookup LOOKUP = SymbolLookup.loaderLookup();

  public static final int SVC_OK = 0;
  public static final int SVC_E_NULL = -1;
  public static final int SVC_E_RANGE = -2;
  public static final int SVC_E_BUFFER_TOO_SMALL = -3;

  private static final MethodHandle svc_create$MH =
      downcall("svc_create", FunctionDescriptor.of(ADDRESS));
  private static final MethodHandle svc_destroy$MH =
      downcall("svc_destroy", FunctionDescriptor.ofVoid(ADDRESS));
  private static final MethodHandle svc_add$MH =
      downcall("svc_add", FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT, JAVA_INT, ADDRESS));
  private static final MethodHandle svc_format_result$MH =
      downcall(
          "svc_format_result",
          FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT, ADDRESS, JAVA_LONG));
  private static final MethodHandle svc_make_point$MH =
      downcall(
          "svc_make_point", FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT, JAVA_INT, ADDRESS));
  private static final MethodHandle svc_point_sum$MH =
      downcall("svc_point_sum", FunctionDescriptor.of(JAVA_INT, ADDRESS, ADDRESS, ADDRESS));
  private static final MethodHandle svc_fill_vec8$MH =
      downcall("svc_fill_vec8", FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT, ADDRESS));
  private static final MethodHandle svc_apply_int$MH =
      downcall(
          "svc_apply_int",
          FunctionDescriptor.of(JAVA_INT, ADDRESS, JAVA_INT, ADDRESS, ADDRESS, ADDRESS));
  private static final MethodHandle svc_version$MH =
      downcall("svc_version", FunctionDescriptor.of(ADDRESS));

  private svc_h() {}

  public static MemorySegment svc_create() {
    try {
      return (MemorySegment) svc_create$MH.invokeExact();
    } catch (Throwable t) {
      throw new RuntimeException("svc_create downcall failed", t);
    }
  }

  public static void svc_destroy(MemorySegment ctx) {
    try {
      svc_destroy$MH.invokeExact(ctx);
    } catch (Throwable t) {
      throw new RuntimeException("svc_destroy downcall failed", t);
    }
  }

  public static int svc_add(MemorySegment ctx, int a, int b, MemorySegment out_sum) {
    try {
      return (int) svc_add$MH.invokeExact(ctx, a, b, out_sum);
    } catch (Throwable t) {
      throw new RuntimeException("svc_add downcall failed", t);
    }
  }

  public static int svc_format_result(
      MemorySegment ctx, int value, MemorySegment out_buffer, long out_buffer_len) {
    try {
      return (int) svc_format_result$MH.invokeExact(ctx, value, out_buffer, out_buffer_len);
    } catch (Throwable t) {
      throw new RuntimeException("svc_format_result downcall failed", t);
    }
  }

  public static int svc_make_point(MemorySegment ctx, int x, int y, MemorySegment out_point) {
    try {
      return (int) svc_make_point$MH.invokeExact(ctx, x, y, out_point);
    } catch (Throwable t) {
      throw new RuntimeException("svc_make_point downcall failed", t);
    }
  }

  public static int svc_point_sum(MemorySegment ctx, MemorySegment point, MemorySegment out_sum) {
    try {
      return (int) svc_point_sum$MH.invokeExact(ctx, point, out_sum);
    } catch (Throwable t) {
      throw new RuntimeException("svc_point_sum downcall failed", t);
    }
  }

  public static int svc_fill_vec8(MemorySegment ctx, int start, MemorySegment out_vec) {
    try {
      return (int) svc_fill_vec8$MH.invokeExact(ctx, start, out_vec);
    } catch (Throwable t) {
      throw new RuntimeException("svc_fill_vec8 downcall failed", t);
    }
  }

  public static int svc_apply_int(
      MemorySegment ctx,
      int value,
      MemorySegment cb,
      MemorySegment user_data,
      MemorySegment out_value) {
    try {
      return (int) svc_apply_int$MH.invokeExact(ctx, value, cb, user_data, out_value);
    } catch (Throwable t) {
      throw new RuntimeException("svc_apply_int downcall failed", t);
    }
  }

  public static MemorySegment svc_version() {
    try {
      return (MemorySegment) svc_version$MH.invokeExact();
    } catch (Throwable t) {
      throw new RuntimeException("svc_version downcall failed", t);
    }
  }

  private static MethodHandle downcall(String name, FunctionDescriptor descriptor) {
    MemorySegment symbol =
        LOOKUP.find(name).orElseThrow(() -> new UnsatisfiedLinkError("Symbol not found: " + name));
    return LINKER.downcallHandle(symbol, descriptor);
  }
}
