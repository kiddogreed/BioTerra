package com.bioterra.game.screen;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Color;
import com.bioterra.game.BioTerraGame;

/**
 * Main game screen for BioTerra.
 * This is where the core gameplay loop runs.
 */
public class GameScreen implements Screen {
    private final BioTerraGame game;
    private float deltaTime;

    public GameScreen(BioTerraGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        Gdx.app.log("GameScreen", "Game screen shown");
    }

    @Override
    public void render(float delta) {
        deltaTime = Math.min(delta, 0.05f); // Clamp delta time to avoid physics jumps

        // Clear to dark slate color (slightly different from title)
        Color darkSlate = new Color(0.10f, 0.12f, 0.15f, 1.0f);
        Gdx.gl.glClearColor(darkSlate.r, darkSlate.g, darkSlate.b, darkSlate.a);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Log frame info
        Gdx.app.log("GameScreen", "FPS: " + Gdx.graphics.getFramesPerSecond() + ", Delta: " + String.format("%.4f", deltaTime));

        // Return to title on Escape
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.returnToTitle();
        }
    }

    @Override
    public void resize(int width, int height) {
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void hide() {
    }

    @Override
    public void dispose() {
    }
}
