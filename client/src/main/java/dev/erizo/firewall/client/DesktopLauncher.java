package dev.erizo.firewall.client;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

/** Starts Tubérculos vs Plagas in a desktop window. */
public final class DesktopLauncher {

    private static final int WIDTH = 1280;
    private static final int HEIGHT = 720;
    private static final int GL_MAJOR = 3;
    private static final int GL_MINOR = 2;

    private DesktopLauncher() {
    }

    /** Opens the game window. */
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Tubérculos vs Plagas");
        config.setWindowIcon("ui/brand/criolla-16.png", "ui/brand/criolla-32.png", "ui/brand/criolla-48.png",
                "ui/brand/criolla-64.png", "ui/brand/criolla-128.png", "ui/brand/criolla-256.png");
        config.setWindowedMode(WIDTH, HEIGHT);
        config.useVsync(true);
        config.setForegroundFPS(60);
        config.setBackBufferConfig(8, 8, 8, 0, 16, 0, 4);
        config.setOpenGLEmulation(Lwjgl3ApplicationConfiguration.GLEmulation.GL30, GL_MAJOR, GL_MINOR);
        new Lwjgl3Application(new HedgehogFirewallGame(), config);
    }
}
