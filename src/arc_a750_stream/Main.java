package arc_a750_stream;

import java.security.MessageDigest;
import java.util.HexFormat;

public final class Main {
    static final String STREAM = "viewpoint.render.FrameStream";
    private static final String FRAMES = "viewpoint.FrameBetween";
    private static final String PREFIX = "[Viewpoint Arc A750 Stream Fix] ";
    private static volatile boolean enabled;

    private Main() {}

    public static void main(String[] args) {
        if (enabled) return;
        try {
            if (!matches(STREAM, "786B71D599689C083EECD8453648693C1F4DD3C81A2A0A3A931E7BC6575ED1F5")
                || !matches(FRAMES, "2DAD57FBE53ABD052A3F9450A1C35EC06150C832C336CB6DE4048360D51F31F5")) {
                System.out.println(PREFIX + "Unsupported Viewpoint build. Fix inactive.");
                return;
            }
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

    private static boolean matches(String name, String expected) throws Exception {
        var resource = "/" + name.replace('.', '/') + ".class";
        try (var bytes = Main.class.getResourceAsStream(resource)) {
            if (bytes == null) return false;
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(bytes.readAllBytes())).equalsIgnoreCase(expected);
        }
    }
}

