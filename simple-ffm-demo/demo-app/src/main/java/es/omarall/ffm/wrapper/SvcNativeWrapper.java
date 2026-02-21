package es.omarall.ffm.wrapper;

import static java.lang.foreign.MemoryLayout.PathElement.groupElement;
import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_INT;

import es.omarall.ffm.api.SvcAdvancedApi;
import es.omarall.ffm.api.SvcPoint;
import es.omarall.ffm.nativeapi.svc_h;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemoryLayout;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.StructLayout;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.nio.BufferOverflowException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.IntUnaryOperator;

/**
 * FFM-based implementation of {@link SvcAdvancedApi} wrapping the native {@code svc} C library.
 *
 * <p><strong>Arena strategy:</strong> Each public method allocates a short-lived {@link
 * Arena#ofConfined()} for the duration of the native call. The arena is closed automatically via
 * try-with-resources, ensuring deterministic native memory release.
 *
 * <p><strong>Thread safety:</strong> All public methods are guarded by a fair {@link
 * ReentrantLock}. The native library is loaded once via a {@code synchronized} class method.
 */
public final class SvcNativeWrapper implements SvcAdvancedApi {
  private static Path loadedPath; // guarded by class lock (loadLibrary is synchronized)
  private static final int DEFAULT_BUFFER = 64;
  private static final int MAX_BUFFER = 4096;
  private static final long VERSION_MAX_LEN = 64;

  private static final StructLayout POINT_LAYOUT =
      MemoryLayout.structLayout(JAVA_INT.withName("x"), JAVA_INT.withName("y"));
  private static final long POINT_X_OFFSET = POINT_LAYOUT.byteOffset(groupElement("x"));
  private static final long POINT_Y_OFFSET = POINT_LAYOUT.byteOffset(groupElement("y"));

  private static final int VEC8_LEN = 8;
  private static final StructLayout VEC8_LAYOUT =
      MemoryLayout.structLayout(
          JAVA_INT.withName("count"),
          MemoryLayout.sequenceLayout(VEC8_LEN, JAVA_INT).withName("values"));
  private static final long VEC8_COUNT_OFFSET = VEC8_LAYOUT.byteOffset(groupElement("count"));
  private static final long VEC8_VALUES_OFFSET = VEC8_LAYOUT.byteOffset(groupElement("values"));

  private static final FunctionDescriptor INT_CALLBACK_DESC =
      FunctionDescriptor.of(JAVA_INT, JAVA_INT, ADDRESS);
  private static final MethodHandle INT_UNARY_APPLY_MH;

  static {
    try {
      INT_UNARY_APPLY_MH =
          MethodHandles.publicLookup()
              .findVirtual(
                  IntUnaryOperator.class,
                  "applyAsInt",
                  MethodType.methodType(int.class, int.class));
    } catch (NoSuchMethodException | IllegalAccessException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  private final MemorySegment ctx;
  private final ReentrantLock lock = new ReentrantLock(true);
  private boolean closed;

  public SvcNativeWrapper() {
    this(resolveLibraryPath());
  }

  public SvcNativeWrapper(Path libraryPath) {
    Objects.requireNonNull(libraryPath, "libraryPath");
    loadLibrary(libraryPath);
    this.ctx = svc_h.svc_create();
    if (ctx.equals(MemorySegment.NULL)) {
      throw new IllegalStateException("svc_create returned NULL");
    }
  }

  @Override
  public int add(int a, int b) {
    lock.lock();
    try {
      ensureOpenLocked();
      try (Arena arena = Arena.ofConfined()) {
        MemorySegment out = arena.allocate(JAVA_INT);
        int rc = svc_h.svc_add(ctx, a, b, out);
        if (rc != svc_h.SVC_OK) {
          throw mapError("svc_add", rc);
        }
        return out.get(JAVA_INT, 0);
      }
    } finally {
      lock.unlock();
    }
  }

  @Override
  public String format(int value) {
    lock.lock();
    try {
      ensureOpenLocked();
      int cap = DEFAULT_BUFFER;
      while (cap <= MAX_BUFFER) {
        try (Arena arena = Arena.ofConfined()) {
          MemorySegment buffer = arena.allocate(cap);
          int rc = svc_h.svc_format_result(ctx, value, buffer, cap);
          if (rc == svc_h.SVC_OK) {
            return buffer.getString(0);
          }
          if (rc == svc_h.SVC_E_BUFFER_TOO_SMALL) {
            cap = cap * 2;
            continue;
          }
          throw mapError("svc_format_result", rc);
        }
      }
      throw new BufferOverflowException();
    } finally {
      lock.unlock();
    }
  }

  @Override
  public String version() {
    lock.lock();
    try {
      ensureOpenLocked();
      MemorySegment versionPtr = svc_h.svc_version();
      if (versionPtr.equals(MemorySegment.NULL)) {
        throw new SvcException(svc_h.SVC_E_NULL, "svc_version returned NULL");
      }
      MemorySegment view = versionPtr.reinterpret(VERSION_MAX_LEN);
      return view.getString(0);
    } finally {
      lock.unlock();
    }
  }

  @Override
  public SvcPoint makePoint(int x, int y) {
    lock.lock();
    try {
      ensureOpenLocked();
      try (Arena arena = Arena.ofConfined()) {
        MemorySegment out = arena.allocate(POINT_LAYOUT);
        int rc = svc_h.svc_make_point(ctx, x, y, out);
        if (rc != svc_h.SVC_OK) {
          throw mapError("svc_make_point", rc);
        }
        int px = out.get(JAVA_INT, POINT_X_OFFSET);
        int py = out.get(JAVA_INT, POINT_Y_OFFSET);
        return new SvcPoint(px, py);
      }
    } finally {
      lock.unlock();
    }
  }

  @Override
  public int pointSum(SvcPoint p) {
    Objects.requireNonNull(p, "p");
    lock.lock();
    try {
      ensureOpenLocked();
      try (Arena arena = Arena.ofConfined()) {
        MemorySegment point = arena.allocate(POINT_LAYOUT);
        point.set(JAVA_INT, POINT_X_OFFSET, p.x());
        point.set(JAVA_INT, POINT_Y_OFFSET, p.y());
        MemorySegment out = arena.allocate(JAVA_INT);
        int rc = svc_h.svc_point_sum(ctx, point, out);
        if (rc != svc_h.SVC_OK) {
          throw mapError("svc_point_sum", rc);
        }
        return out.get(JAVA_INT, 0);
      }
    } finally {
      lock.unlock();
    }
  }

  @Override
  public int[] vec8(int start) {
    lock.lock();
    try {
      ensureOpenLocked();
      try (Arena arena = Arena.ofConfined()) {
        MemorySegment vec = arena.allocate(VEC8_LAYOUT);
        int rc = svc_h.svc_fill_vec8(ctx, start, vec);
        if (rc != svc_h.SVC_OK) {
          throw mapError("svc_fill_vec8", rc);
        }
        int count = vec.get(JAVA_INT, VEC8_COUNT_OFFSET);
        if (count < 0 || count > VEC8_LEN) {
          throw new SvcException(
              svc_h.SVC_E_RANGE, "svc_fill_vec8 returned invalid count=" + count);
        }
        MemorySegment values =
            vec.asSlice(VEC8_VALUES_OFFSET, (long) VEC8_LEN * JAVA_INT.byteSize());
        int[] out = new int[count];
        for (int i = 0; i < count; i++) {
          out[i] = values.getAtIndex(JAVA_INT, i);
        }
        return out;
      }
    } finally {
      lock.unlock();
    }
  }

  @Override
  public int applyInt(int value, IntUnaryOperator op) {
    Objects.requireNonNull(op, "op");
    lock.lock();
    try {
      ensureOpenLocked();
      try (Arena arena = Arena.ofConfined()) {
        MethodHandle bound = INT_UNARY_APPLY_MH.bindTo(op);
        MethodHandle cb = MethodHandles.dropArguments(bound, 1, MemorySegment.class);
        MemorySegment cbPtr = Linker.nativeLinker().upcallStub(cb, INT_CALLBACK_DESC, arena);

        MemorySegment out = arena.allocate(JAVA_INT);
        int rc = svc_h.svc_apply_int(ctx, value, cbPtr, MemorySegment.NULL, out);
        if (rc != svc_h.SVC_OK) {
          throw mapError("svc_apply_int", rc);
        }
        return out.get(JAVA_INT, 0);
      }
    } finally {
      lock.unlock();
    }
  }

  @Override
  public void close() {
    lock.lock();
    try {
      if (closed) {
        return;
      }
      closed = true;
      svc_h.svc_destroy(ctx);
    } finally {
      lock.unlock();
    }
  }

  private void ensureOpenLocked() {
    if (closed) {
      throw new IllegalStateException("SvcNativeWrapper is closed");
    }
  }

  private RuntimeException mapError(String op, int rc) {
    return switch (rc) {
      case svc_h.SVC_E_NULL -> new IllegalArgumentException(op + " received a NULL pointer");
      case svc_h.SVC_E_RANGE -> new ArithmeticException(op + " value out of range");
      case svc_h.SVC_E_BUFFER_TOO_SMALL -> new SvcException(rc, op + " buffer too small");
      default -> new SvcException(rc, op + " failed with rc=" + rc);
    };
  }

  private static synchronized void loadLibrary(Path libraryPath) {
    Path absolute = libraryPath.toAbsolutePath();
    if (!Files.exists(absolute)) {
      throw new IllegalStateException(
          "Native library not found at "
              + absolute
              + ". Build it with: make -C simple-ffm-demo/native-lib (repo root) or make -C native-lib (from simple-ffm-demo/)");
    }
    if (loadedPath != null) {
      if (!loadedPath.equals(absolute)) {
        throw new IllegalStateException("Native library already loaded from " + loadedPath);
      }
      return;
    }
    System.load(absolute.toString());
    loadedPath = absolute;
  }

  public static Path resolveLibraryPath() {
    String configured = System.getProperty("svc.library.path");
    if (configured == null || configured.isBlank()) {
      configured = System.getenv("SVC_LIBRARY_PATH");
    }
    if (configured != null && !configured.isBlank()) {
      return Paths.get(configured);
    }
    String libName = defaultLibraryFileName();
    Path direct = Paths.get("native-lib", libName);
    if (Files.exists(direct)) {
      return direct;
    }
    Path repoRoot = Paths.get("simple-ffm-demo", "native-lib", libName);
    if (Files.exists(repoRoot)) {
      return repoRoot;
    }
    Path parent = Paths.get("..", "native-lib", libName);
    if (Files.exists(parent)) {
      return parent.normalize();
    }
    return direct;
  }

  public static String defaultLibraryFileName() {
    String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
    if (os.contains("win")) {
      return "svc.dll";
    }
    if (os.contains("mac") || os.contains("darwin")) {
      return "libsvc.dylib";
    }
    return "libsvc.so";
  }
}
