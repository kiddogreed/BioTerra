package com.bioterra.game;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

/**
 * Desktop launcher for BioTerra game.
 * Entry point for the game when running on desktop platforms.
 */
public class DesktopLauncher {
    public static void main(String[] args) {
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("BioTerra");
        config.setWindowedMode(BioTerraGame.GAME_WIDTH, BioTerraGame.GAME_HEIGHT);
        config.setForegroundFPS(60);
        config.setIdleFPS(60);
        config.useVsync(true);
        config.setResizable(false);

        new Lwjgl3Application(new BioTerraGame(), config);
    }
}
