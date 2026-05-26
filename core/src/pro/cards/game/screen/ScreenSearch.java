package pro.cards.game.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import pro.cards.game.MyGdxGame;
import pro.cards.game.components.ButtonText;
import pro.cards.game.network.GameClient;

public class ScreenSearch implements Screen {
    public MyGdxGame game;
    Texture background;
    Texture[] heroes = new Texture[4];
    ButtonText cancelButton;
    BitmapFont font;
    float timer;
    boolean searching;
    GameClient client;

    public ScreenSearch(MyGdxGame game) {
        this.game = game;
        background = new Texture("map/background.png");
        for (int i = 0; i < 4; i++) {
            try {
                heroes[i] = new Texture("hero/hero" + i + ".png");
            } catch (Exception e) {
                heroes[i] = new Texture("hero/hero0.png");
            }
        }
        cancelButton = new ButtonText(900, 50, 1.2f, "Cancel", "garbage/button_background.png");
        font = new BitmapFont();
        font.getData().setScale(2f);

        client = GameClient.getInstance();
        client.setSearchScreen(this);
        client.connect();
    }

    @Override
    public void show() {
        searching = true;
        timer = 0;
        new Thread(new Runnable() {
            @Override
            public void run() {
                try { Thread.sleep(1000); } catch(Exception e) {}
                com.badlogic.gdx.Gdx.app.postRunnable(new Runnable() {
                    @Override
                    public void run() {
                        if (searching) {
                            System.out.println("[Search] Sending FIND_MATCH");
                            client.findMatch();
                        }
                    }
                });
            }
        }).start();
    }

    @Override
    public void render(float delta) {
        if (searching) {
            timer += delta;
            if (timer >= 5) {
                searching = false;
                client.cancelSearch();
                System.out.println("[Search] Timeout - starting bot");
                game.screenBattle.setOpponent(true, null);
                game.setScreen(game.screenBattle);
            }
        }

        if (Gdx.input.justTouched()) {
            Vector3 touch = game.camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));
            if (cancelButton.isHit((int)touch.x, (int)touch.y)) {
                System.out.println("[Search] Cancel pressed");
                if (searching) client.cancelSearch();
                game.setScreen(game.screenMenu);
            }
        }

        int heroIndex = (int)(System.currentTimeMillis() / 500 % 4);

        ScreenUtils.clear(0.2f, 0.2f, 0.3f, 1);
        game.camera.update();
        game.batch.setProjectionMatrix(game.camera.combined);
        game.batch.begin();
        game.batch.draw(background, 0, 0);

        String text = searching ? "SEARCHING... " + (int)timer + "/5" : "CONNECTING...";
        font.draw(game.batch, text, game.SCR_WIDTH/2 - 150, game.SCR_HEIGHT - 80);
        game.batch.draw(heroes[heroIndex], game.SCR_WIDTH/2 - 150, game.SCR_HEIGHT/2 - 100, 300, 300);
        cancelButton.draw(game.batch);
        game.batch.end();
    }

    public void onMatchFound(String id, int opponentHero) {
        System.out.println("[Search] Match found! Opponent: " + id + ", Hero: " + opponentHero);
        searching = false;
        client.setOpponentId(id);
        game.screenBattle.setOpponent(false, id, opponentHero);
        game.setScreen(game.screenBattle);
    }

    public void onServerDown() {
        System.out.println("[Search] Server down - starting bot");
        searching = false;
        game.screenBattle.setOpponent(true, null);
        game.setScreen(game.screenBattle);
    }

    @Override public void resize(int w, int h) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        background.dispose();
        for (Texture t : heroes) if (t != null) t.dispose();
        cancelButton.dispose();
        font.dispose();
        client.disconnect();
    }
}