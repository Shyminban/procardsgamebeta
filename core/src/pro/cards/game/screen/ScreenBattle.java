package pro.cards.game.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import pro.cards.game.MyGdxGame;
import pro.cards.game.components.BattleLogic;
import pro.cards.game.components.Card;
import pro.cards.game.network.GameClient;

public class ScreenBattle implements Screen {
    MyGdxGame myGdxGame;
    Texture background;
    Texture playerTexture;
    Texture enemyTexture;
    Card card1, card2, card3;
    Card activeCard;

    Texture healthBarTexture;
    Texture healthBarBg;

    BitmapFont font;

    GameClient gameClient;
    BattleLogic battleLogic;

    public ScreenBattle(MyGdxGame myGdxGame) {
        this.myGdxGame = myGdxGame;
        this.background = new Texture("map/background.png");
        this.playerTexture = new Texture("hero/hero" + myGdxGame.selectedCharacter + ".png");

        this.card1 = new Card(50, 40, 0.75f, "cards/0.png");
        this.card2 = new Card(250, 40, 0.75f, "cards/1.png");
        this.card3 = new Card(450, 40, 0.75f, "cards/2.png");

        this.activeCard = null;

        Pixmap pixmap = new Pixmap(300, 30, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.GREEN);
        pixmap.fill();
        healthBarTexture = new Texture(pixmap);
        pixmap.setColor(Color.DARK_GRAY);
        pixmap.fill();
        healthBarBg = new Texture(pixmap);
        pixmap.dispose();

        font = new BitmapFont();
        font.getData().setScale(1.5f);
        font.setColor(Color.WHITE);

        gameClient = GameClient.getInstance();
        gameClient.setBattleScreen(this);

        battleLogic = new BattleLogic(myGdxGame);
    }

    public void setPlayerCharacter(int index) {
        try {
            if (playerTexture != null) playerTexture.dispose();
            playerTexture = new Texture("hero/hero" + index + ".png");
        } catch (Exception e) {
            playerTexture = new Texture("hero/hero0.png");
        }
    }

    private void setRandomEnemy() {
        int randomIndex = (int)(Math.random() * 10);
        try {
            if (enemyTexture != null) enemyTexture.dispose();
            enemyTexture = new Texture("hero/hero" + randomIndex + ".png");
        } catch (Exception e) {
            enemyTexture = new Texture("hero/hero1.png");
        }
    }

    public void resetBattle() {
        battleLogic.resetBattle();
        activeCard = null;

        if (card1 != null) card1.lower();
        if (card2 != null) card2.lower();
        if (card3 != null) card3.lower();
    }

    public void setOpponent(boolean isBot, String opponentId, int opponentHero) {
        battleLogic.isBot = isBot;
        battleLogic.opponentId = opponentId;

        if (isBot) {
            setRandomEnemy();
        } else {
            try {
                if (enemyTexture != null) enemyTexture.dispose();
                enemyTexture = new Texture("hero/hero" + opponentHero + ".png");
            } catch (Exception e) {
                enemyTexture = new Texture("hero/hero1.png");
            }
        }
        resetBattle();
    }

    public void setOpponent(boolean isBot, String opponentId) {
        setOpponent(isBot, opponentId, -1);
    }

    public void onWaitOpponent() {
        battleLogic.onWaitOpponent();
    }

    public void onOpponentDisconnected() {
        battleLogic.onOpponentDisconnected();
    }

    public void onBattleResult(String enemyActionStr, String myActionStr) {
        battleLogic.onBattleResult(enemyActionStr, myActionStr);
    }

    @Override
    public void show() {
        resetBattle();
    }

    @Override
    public void render(float delta) {
        if (!battleLogic.battleActive || battleLogic.gameEnded) {
            draw();
            return;
        }

        handleInput();
        updateCards();
        battleLogic.update(delta);

        draw();
    }

    private void drawHealthBar(float x, float y, int currentHealth, int maxHealth, boolean isPlayer) {
        float width = 300;
        float height = 30;
        float percent = (float)currentHealth / maxHealth;

        myGdxGame.batch.draw(healthBarBg, x, y, width, height);
        myGdxGame.batch.draw(healthBarTexture, x, y, width * percent, height);

        String hpText = currentHealth + " / " + maxHealth;
        font.draw(myGdxGame.batch, hpText, x + 110, y + 40);
        font.draw(myGdxGame.batch, isPlayer ? "YOU" : "", x + 130, y + 75);
    }

    private void handleInput() {
        if (!battleLogic.battleActive || battleLogic.gameEnded || battleLogic.waitingForOpponent) return;

        if (Gdx.input.justTouched()) {
            Vector3 touch = myGdxGame.camera.unproject(
                    new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0)
            );

            int touchX = (int) touch.x;
            int touchY = (int) touch.y;

            Card clickedCard = null;

            if (card1.isHit(touchX, touchY)) clickedCard = card1;
            else if (card2.isHit(touchX, touchY)) clickedCard = card2;
            else if (card3.isHit(touchX, touchY)) clickedCard = card3;

            if (clickedCard != null) {
                if (activeCard == clickedCard) {
                    clickedCard.toggle();
                    if (!clickedCard.isRaised()) {
                        String action = "";
                        if (clickedCard == card1) action = "ATTACK";
                        else if (clickedCard == card2) action = "DEFEND";
                        else if (clickedCard == card3) action = "HEAL";

                        battleLogic.performAction(action);
                        activeCard = null;
                    }
                } else {
                    if (activeCard != null) activeCard.lower();
                    clickedCard.raise();
                    activeCard = clickedCard;
                }
            }
        }
    }

    private void updateCards() {
        if (card1 != null) card1.update();
        if (card2 != null) card2.update();
        if (card3 != null) card3.update();
    }

    private void draw() {
        ScreenUtils.clear(0, 0, 0.2f, 1);
        myGdxGame.camera.update();
        myGdxGame.batch.setProjectionMatrix(myGdxGame.camera.combined);
        myGdxGame.batch.begin();

        myGdxGame.batch.draw(background, 0, 0);

        font.draw(myGdxGame.batch, "ENEMY", 795, 535);
        myGdxGame.batch.draw(enemyTexture, 755, 275, 250, 250);
        drawHealthBar(900, 500, battleLogic.enemyHealth, battleLogic.maxHealth, false);

        drawHealthBar(750, 20, battleLogic.playerHealth, battleLogic.maxHealth, true);

        card1.draw(myGdxGame.batch);
        card2.draw(myGdxGame.batch);
        card3.draw(myGdxGame.batch);

        if (battleLogic.messageTimer > 0 && battleLogic.battleMessage != null && !battleLogic.battleMessage.isEmpty()) {
            font.draw(myGdxGame.batch, battleLogic.battleMessage, 50, 650);
        }

        if (battleLogic.waitingForOpponent && !battleLogic.gameEnded) {
            font.draw(myGdxGame.batch, "WAITING...", 50, 600);
            int afkLeft = 15 - (int)battleLogic.afkTimer;
            if (afkLeft > 0) {
                font.draw(myGdxGame.batch, "AUTO IN: " + afkLeft, 50, 550);
            }
        } else if (battleLogic.gameEnded) {
            font.draw(myGdxGame.batch, battleLogic.battleMessage, 50, 650);
        } else {
            font.draw(myGdxGame.batch, "YOUR TURN! (15s)", 50, 600);
        }

        myGdxGame.batch.end();
    }

    @Override public void resize(int w, int h) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        background.dispose();
        if (playerTexture != null) playerTexture.dispose();
        if (enemyTexture != null) enemyTexture.dispose();
        if (card1 != null) card1.dispose();
        if (card2 != null) card2.dispose();
        if (card3 != null) card3.dispose();
        healthBarTexture.dispose();
        healthBarBg.dispose();
        font.dispose();
    }
}