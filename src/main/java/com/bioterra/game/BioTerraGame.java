package com.bioterra.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.bioterra.game.screen.GameScreen;
import com.bioterra.game.screen.TitleScreen;

/**
 * Main game class for BioTerra.
 * Manages screen transitions and game-level state.
 */
public class BioTerraGame extends Game {
    public static final int GAME_WIDTH = 1280;
    public static final int GAME_HEIGHT = 720;
    public static final float TARGET_FPS = 60f;

    private TitleScreen titleScreen;
    private GameScreen gameScreen;

    @Override
    public void create() {
        Gdx.app.log("BioTerra", "Game started at " + GAME_WIDTH + "x" + GAME_HEIGHT + " @ " + TARGET_FPS + " FPS");
        titleScreen = new TitleScreen(this);
        setScreen(titleScreen);
    }

    public void startGame() {
        if (gameScreen == null) {
            gameScreen = new GameScreen(this);
        }
        setScreen(gameScreen);
    }

    public void returnToTitle() {
        setScreen(titleScreen);
    }

    @Override
    public void dispose() {
        if (titleScreen != null) titleScreen.dispose();
        if (gameScreen != null) gameScreen.dispose();
    }
}
