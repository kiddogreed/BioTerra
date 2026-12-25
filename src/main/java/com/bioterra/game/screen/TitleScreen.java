package com.bioterra.game.screen;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Color;
import com.bioterra.game.BioTerraGame;

/**
 * Title screen for BioTerra.
 * Shows a simple title and waits for the player to press Enter to start the game.
 */
public class TitleScreen implements Screen {
    private final BioTerraGame game;
    private float deltaTime;

    public TitleScreen(BioTerraGame game) {
        this.game = game;
    }

    @Override
    public void show() {
        Gdx.app.log("TitleScreen", "Title screen shown");
    }

    @Override
    public void render(float delta) {
        deltaTime = Math.min(delta, 0.05f); // Clamp delta time to avoid physics jumps

        // Clear to dark slate color
        Color darkSlate = new Color(0.15f, 0.17f, 0.20f, 1.0f);
        Gdx.gl.glClearColor(darkSlate.r, darkSlate.g, darkSlate.b, darkSlate.a);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        // Log frame info
        Gdx.app.log("TitleScreen", "FPS: " + Gdx.graphics.getFramesPerSecond() + ", Delta: " + String.format("%.4f", deltaTime));

        // Check for Enter key to start game
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            game.startGame();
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
