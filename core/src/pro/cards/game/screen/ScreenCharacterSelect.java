package pro.cards.game.screen;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import pro.cards.game.MyGdxGame;
import pro.cards.game.components.ButtonText;
import pro.cards.game.network.GameClient;

public class ScreenCharacterSelect implements Screen {
    MyGdxGame game;
    Texture background;
    Texture[] characters;
    ButtonText[] selectButtons;
    ButtonText confirmBtn;
    ButtonText backBtn;
    BitmapFont titleFont;
    BitmapFont statsFont;

    Texture cardDamageTexture;
    Texture cardDefenseTexture;
    Texture cardHealTexture;

    Texture textBackground;

    int cardX = 800;
    int cardYDamage = 500;
    int cardYDefense = 370;
    int cardYHeal = 240;
    int cardWidth = 200;
    int cardHeight = 150;

    int textX = cardX + cardWidth + 75;
    int textWidth = 200;
    int textHeight = 70;

    int textYDamage = cardYDamage + 30;
    int textYDefense = cardYDefense + 30;
    int textYHeal = cardYHeal + 30;

    GameClient gameClient;

    int selectedIndex;
    int previewIndex;
    boolean showPreview;
    int charsPerPage = 3;
    int scrollOffset;
    float touchStartX;
    boolean isDragging;

    String[] statsTexts;
    int currentHeroIndex;

    public ScreenCharacterSelect(MyGdxGame game) {
        this.game = game;
        gameClient = GameClient.getInstance();
        background = new Texture("map/background.png");

        titleFont = new BitmapFont();
        titleFont.getData().setScale(2f);

        statsFont = new BitmapFont();
        statsFont.getData().setScale(0.9f);

        cardDamageTexture = new Texture("cards/0.png");
        cardDefenseTexture = new Texture("cards/1.png");
        cardHealTexture = new Texture("cards/2.png");

        textBackground = new Texture("garbage/button_background.png");

        int count = 0;
        for (int i = 0; i < 10; i++) {
            try {
                new Texture("hero/hero" + i + ".png").dispose();
                count++;
            } catch (Exception e) { break; }
        }
        if (count == 0) count = 4;

        characters = new Texture[count];
        for (int i = 0; i < count; i++) {
            try {
                characters[i] = new Texture("hero/hero" + i + ".png");
            } catch (Exception e) {
                characters[i] = new Texture("hero/hero0.png");
            }
        }

        selectButtons = new ButtonText[characters.length];
        updateSelectButtons();

        confirmBtn = new ButtonText(game.SCR_WIDTH/2 - 120, 80, 1f, "OK", "garbage/button_background.png");
        backBtn = new ButtonText(30, 30, 1.1f, "BACK", "garbage/button_background.png");

        selectedIndex = 0;
        previewIndex = -1;
        showPreview = false;
        scrollOffset = 0;
        currentHeroIndex = 0;

        statsTexts = new String[3];
        updateStatsForHero(0);
    }

    private void updateSelectButtons() {
        int startX = 100;
        int y = 200;
        int spacing = (game.SCR_WIDTH - 200) / charsPerPage;

        for (int i = 0; i < characters.length; i++) {
            int col = i % charsPerPage;
            int x = startX + col * spacing;
            selectButtons[i] = new ButtonText(x, y, 1f, "PICK", "garbage/button_background.png");
        }
    }

    private void updateStatsForHero(int heroIndex) {
        currentHeroIndex = heroIndex;

        int baseDamage = 20;
        int baseHeal = 25;
        float baseDefense = 0.5f;
        float baseReflect = 0.6f;

        int damageBonus = 0;
        int healBonus = 0;
        float defenseBonus = 0f;
        float reflectBonus = 0f;

        switch(heroIndex % 4) {
            case 0:
                damageBonus = 0;
                healBonus = 0;
                defenseBonus = 0f;
                reflectBonus = 0f;
                break;
            case 1:
                damageBonus = 5;
                healBonus = -5;
                defenseBonus = -0.05f;
                reflectBonus = -0.05f;
                break;
            case 2:
                damageBonus = -5;
                healBonus = 8;
                defenseBonus = -0.05f;
                reflectBonus = -0.05f;
                break;
            case 3:
                damageBonus = -3;
                healBonus = -3;
                defenseBonus = 0.1f;
                reflectBonus = 0.1f;
                break;
        }

        int currentDamage = baseDamage + damageBonus;
        int currentHeal = baseHeal + healBonus;
        float currentDefense = baseDefense + defenseBonus;
        float currentReflect = baseReflect + reflectBonus;

        currentDamage = Math.max(10, Math.min(35, currentDamage));
        currentHeal = Math.max(10, Math.min(40, currentHeal));
        currentDefense = Math.min(0.8f, Math.max(0.3f, currentDefense));
        currentReflect = Math.min(0.9f, Math.max(0.4f, currentReflect));

        int defensePercent = (int)(currentDefense * 100);
        int reflectPercent = (int)(currentReflect * 100);

        statsTexts[0] = "DAMAGE: " + currentDamage;
        statsTexts[1] = "DEFENSE: " + defensePercent + "%/" + reflectPercent + "%";
        statsTexts[2] = "HEAL: " + currentHeal;
    }

    @Override
    public void render(float delta) {
        handleInput();
        draw();
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            Vector3 touch = game.camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));
            int touchX = (int) touch.x;
            int touchY = (int) touch.y;

            if (!showPreview) {
                for (int i = 0; i < characters.length; i++) {
                    if (selectButtons[i] != null && selectButtons[i].isHit(touchX, touchY)) {
                        previewIndex = i;
                        updateStatsForHero(previewIndex);
                        showPreview = true;
                        return;
                    }
                }
            }

            if (showPreview) {
                if (confirmBtn.isHit(touchX, touchY)) {
                    selectedIndex = previewIndex;
                    game.setSelectedCharacter(selectedIndex);
                    game.setScreen(game.screenMenu);
                    return;
                }
            }

            if (backBtn.isHit(touchX, touchY)) {
                if (showPreview) {
                    showPreview = false;
                    previewIndex = -1;
                } else {
                    game.setScreen(game.screenMenu);
                }
                return;
            }

            if (!showPreview) {
                touchStartX = touchX;
                isDragging = true;
            }
        }

        if (Gdx.input.isTouched() && isDragging && !showPreview) {
            Vector3 touch = game.camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));
            float deltaX = touch.x - touchStartX;
            if (Math.abs(deltaX) > 50) {
                if (deltaX > 0 && scrollOffset > 0) {
                    scrollOffset--;
                } else if (deltaX < 0 && scrollOffset + charsPerPage < characters.length) {
                    scrollOffset++;
                }
                updateSelectButtons();
                touchStartX = touch.x;
            }
        } else {
            isDragging = false;
        }
    }

    private void drawStatCard(Texture cardTexture, int x, int y, String text, int textYPos, int textColorType) {
        game.batch.draw(cardTexture, x, y, cardWidth, cardHeight);

        game.batch.draw(textBackground, textX, textYPos, textWidth, textHeight);

        if (textColorType == 0) statsFont.setColor(1f, 0.5f, 0.2f, 1f);
        else if (textColorType == 1) statsFont.setColor(0.3f, 0.7f, 1f, 1f);
        else statsFont.setColor(0.3f, 1f, 0.3f, 1f);

        GlyphLayout layout = new GlyphLayout(statsFont, text);
        float textDrawX = textX + (textWidth - layout.width) / 2;
        float textDrawY = textYPos + (textHeight + layout.height) / 2;
        statsFont.draw(game.batch, text, textDrawX, textDrawY);

        statsFont.setColor(1f, 1f, 1f, 1f);
    }

    private void draw() {
        ScreenUtils.clear(0.1f, 0.1f, 0.2f, 1);
        game.camera.update();
        game.batch.setProjectionMatrix(game.camera.combined);
        game.batch.begin();

        game.batch.draw(background, 0, 0);

        if (showPreview && previewIndex >= 0) {
            titleFont.getData().setScale(2f);
            titleFont.draw(game.batch, "SELECT HERO", game.SCR_WIDTH/2 - 100, game.SCR_HEIGHT - 50);
            game.batch.draw(characters[previewIndex],
                    game.SCR_WIDTH/2 - 180, game.SCR_HEIGHT/2 - 180, 360, 360);

            drawStatCard(cardDamageTexture, cardX, cardYDamage, statsTexts[0], textYDamage, 0);
            drawStatCard(cardDefenseTexture, cardX, cardYDefense, statsTexts[1], textYDefense, 1);
            drawStatCard(cardHealTexture, cardX, cardYHeal, statsTexts[2], textYHeal, 2);

            confirmBtn.draw(game.batch);
        } else {
            titleFont.getData().setScale(2f);
            titleFont.draw(game.batch, "CHOOSE HERO", game.SCR_WIDTH/2 - 120, game.SCR_HEIGHT - 50);

            int startX = 120;
            int y = 350;
            int spacing = (game.SCR_WIDTH - 160) / charsPerPage;
            int imgSize = 240;

            for (int i = scrollOffset; i < scrollOffset + charsPerPage && i < characters.length; i++) {
                int col = i - scrollOffset;
                int x = startX + col * spacing;

                game.batch.draw(characters[i], x, y + 20, imgSize, imgSize);
                if (selectButtons[i] != null) {
                    selectButtons[i].draw(game.batch);
                }
            }

            if (scrollOffset > 0) {
                titleFont.getData().setScale(2f);
                titleFont.draw(game.batch, "<", 40, game.SCR_HEIGHT/2);
            }
            if (scrollOffset + charsPerPage < characters.length) {
                titleFont.getData().setScale(2f);
                titleFont.draw(game.batch, ">", game.SCR_WIDTH - 60, game.SCR_HEIGHT/2);
            }
        }

        backBtn.draw(game.batch);
        game.batch.end();
    }

    @Override public void show() {}
    @Override public void resize(int w, int h) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}

    @Override
    public void dispose() {
        background.dispose();
        for (Texture t : characters) if (t != null) t.dispose();
        confirmBtn.dispose();
        backBtn.dispose();
        titleFont.dispose();
        statsFont.dispose();
        if (cardDamageTexture != null) cardDamageTexture.dispose();
        if (cardDefenseTexture != null) cardDefenseTexture.dispose();
        if (cardHealTexture != null) cardHealTexture.dispose();
        if (textBackground != null) textBackground.dispose();
    }
}