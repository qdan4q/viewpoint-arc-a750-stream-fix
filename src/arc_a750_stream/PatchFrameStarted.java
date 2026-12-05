package arc_a750_stream;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import me.zed_0xff.zombie_buddy.Patch;

// Inserting the code into the Stream of zombiebuddy
@Patch(className = Main.STREAM, methodName = "frameStarted")
public final class PatchFrameStarted {
    @Patch.OnEnter
    public static void enter() {
        rotateBeforeFrame();
    }

    public static void rotateBeforeFrame() {
        if (!Main.enabled()) return;
        try {
            if ((int) Layout.BUFFER.get() == 0) return;
            
            long size = (long) Layout.SIZE.get();
            long head = (long) Layout.HEAD.get();

            // Leave room for the next frame. Viewpoint grows the buffer before writing if a frame needs more than a quarter of its capacity.
            if (head >= size - size / 4) {
                // Replace it at the same size before writes wrap back to the start.
                Layout.GROW.invokeExact(size);
            }

        } catch (Throwable error) {
            Main.disableRotation(error);
        }
    }

// Look up Viewpoint's private FrameStream fields and grow(long) method once.
// Reuse these handles to read the current buffer state and call grow when needed.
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

