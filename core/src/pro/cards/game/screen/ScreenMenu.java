package pro.cards.game.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import pro.cards.game.MyGdxGame;
import pro.cards.game.components.ButtonText;
import pro.cards.game.network.GameClient;

public class ScreenMenu implements Screen {
    MyGdxGame myGdxGame;
    Texture background;
    ButtonText btnBattle;
    ButtonText btnHero;
    Texture previewHero;
    int currentHero;

    public ScreenMenu(MyGdxGame myGdxGame){
        this.myGdxGame = myGdxGame;
        this.background = new Texture("map/background.png");
        this.btnBattle = new ButtonText(100, 300, 1.2f, "BATTLE", "garbage/button_background.png");
        this.btnHero = new ButtonText(100, 150, 0.9f, "HERO", "garbage/button_background.png");
        this.currentHero = myGdxGame.selectedCharacter;
        updatePreviewHero();
    }

    private void updatePreviewHero() {
        try {
            if (previewHero != null) previewHero.dispose();
            previewHero = new Texture("hero/hero" + currentHero + ".png");
        } catch (Exception e) {
            previewHero = new Texture("hero/hero0.png");
        }
    }

    @Override
    public void show() {
        currentHero = myGdxGame.selectedCharacter;
        updatePreviewHero();
    }

    @Override
    public void render(float v) {
        if (Gdx.input.justTouched()) {
            Vector3 touch = myGdxGame.camera.unproject(
                    new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0)
            );

            if (btnBattle.isHit((int) touch.x, (int) touch.y)) {
                System.out.println("[Battle]: Player started battle search...");
                myGdxGame.screenSearch = new ScreenSearch(myGdxGame);
                myGdxGame.setScreen(myGdxGame.screenSearch);
            }

            if (btnHero.isHit((int) touch.x, (int) touch.y)) {
                myGdxGame.setScreen(myGdxGame.screenCharacterSelect);
            }
        }

        ScreenUtils.clear(1, 0, 0, 1);
        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
        myGdxGame.batch.begin();

        myGdxGame.batch.draw(background, 0, 0);

        myGdxGame.batch.draw(previewHero, 900, 150, 250, 250);

        btnBattle.draw(myGdxGame.batch);
        btnHero.draw(myGdxGame.batch);

        myGdxGame.batch.end();
    }

    @Override public void resize(int i, int i1) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        background.dispose();
        btnBattle.dispose();
        btnHero.dispose();
        if (previewHero != null) previewHero.dispose();
    }
}