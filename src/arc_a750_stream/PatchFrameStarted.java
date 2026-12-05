package arc_a750_stream;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import me.zed_0xff.zombie_buddy.Patch;

@Patch(className = Main.STREAM, methodName = "frameStarted")
public final class PatchFrameStarted {
    private PatchFrameStarted() {}

    @Patch.OnEnter
    public static void enter() {
        rotateBeforeFrame();
    }

    // Advice is inlined by ZombieBuddy, so its entry point must be publicly accessible.
    public static void rotateBeforeFrame() {
        if (!Main.enabled()) return;
        try {
            if ((int) Layout.BUFFER.get() == 0) return;
            long size = (long) Layout.SIZE.get();
            long head = (long) Layout.HEAD.get();
            // A frame already triggers a grow when it would exceed one quarter of the stream.
            if (head >= size - (size >>> 2)) {
                Layout.GROW.invokeExact(size);
            }
        } catch (Throwable error) {
            Main.disableRotation(error);
        }
    }

    private static final class Layout {
        static final VarHandle BUFFER;
        static final VarHandle SIZE;
        static final VarHandle HEAD;
        static final MethodHandle GROW;

        static {
            try {
                var stream = Class.forName(Main.STREAM);
                var lookup = MethodHandles.privateLookupIn(stream, MethodHandles.lookup());
                BUFFER = lookup.findStaticVarHandle(stream, "buffer", int.class);
                SIZE = lookup.findStaticVarHandle(stream, "size", long.class);
                HEAD = lookup.findStaticVarHandle(stream, "head", long.class);
                GROW = lookup.findStatic(stream, "grow", MethodType.methodType(void.class, long.class));
            } catch (ReflectiveOperationException error) {
                throw new ExceptionInInitializerError(error);
            }
        }
    }
}

