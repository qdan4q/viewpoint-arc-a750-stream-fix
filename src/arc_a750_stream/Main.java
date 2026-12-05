package arc_a750_stream;
public final class Main {
    static final String STREAM = "viewpoint.render.FrameStream";
    private static final String FRAMES = "viewpoint.FrameBetween";
    private static final String PREFIX = "[Viewpoint Arc A750 Stream Fix] ";
    private static volatile boolean enabled;

    private Main() {}

    public static void main(String[] args) {
        if (enabled) return;
        try {
            var failed = Class.forName(FRAMES).getDeclaredField("failed");
            failed.setAccessible(true);
            failed.setBoolean(null, true);
            enabled = true;
            System.out.println(PREFIX + "Extra frames disabled and stream rotation enabled.");
        } catch (Exception error) {
            System.err.println(PREFIX + "Initialization failed: " + error);
        }
    }

    static boolean enabled() {
        return enabled;
    }

    static void disableRotation(Throwable error) {
        enabled = false;
        System.err.println(PREFIX + "Stream rotation stopped: " + error);
    }
}

