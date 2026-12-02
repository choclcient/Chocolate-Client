package dev.choc;

/** All tweakable values. Every one has a slider or toggle in the menu. */
public class Settings {
    public static boolean fullbright = false;
    public static boolean hud = true;
    public static boolean keystrokes = true;
    public static boolean showCoords = true;
    public static boolean showFps = true;

    public static float zoomFactor = 4f;      // 1.5 - 10
    public static float hudOpacity = 0.85f;   // 0.2 - 1
    public static float keystrokeOpacity = 0.6f;
    public static float splashSeconds = 3f;   // loading animation speed
}
