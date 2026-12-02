# Choc Client (Fabric, Minecraft 1.21.11)

Features: chocolate-drip loading animation, themed title screen, draggable menu (Right Shift),
zoom (hold C), fullbright, HUD (FPS/coords), keystrokes. Every value has a slider or toggle.

## Build
1. Install JDK 21 and Gradle (or open the folder in IntelliJ IDEA).
2. Open https://fabricmc.net/develop , pick 1.21.11, and copy the exact yarn_mappings,
   loader_version and fabric_version into gradle.properties.
3. Run `gradle wrapper` once, then `./gradlew build`.
4. The jar is in build/libs/choc-client-1.0.0.jar. Put it in your mods folder with Fabric API.

NOTE: this code was written without being compiled. If a method name has shifted in 1.21.11
(e.g. getFov, KeyBinding.Category, HudRenderCallback), the compiler error will point at the line.

## Easiest way to get the .jar (no installs)
1. Create a free GitHub repo and upload everything in this folder (keep the .github folder).
2. Open the Actions tab, run "Build jar" (or it runs on upload).
3. Download the "choc-client-jar" artifact, unzip it, and use the file ending in .jar
   (not the -sources one). Put it in your mods folder with Fabric API.
