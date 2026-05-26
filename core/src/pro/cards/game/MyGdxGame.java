package pro.cards.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import pro.cards.game.screen.ScreenBattle;
import pro.cards.game.screen.ScreenCharacterSelect;
import pro.cards.game.screen.ScreenMenu;
import pro.cards.game.screen.ScreenSearch;
import pro.cards.game.network.GameClient;

public class MyGdxGame extends Game {
    public SpriteBatch batch;
    public static final int SCR_HEIGHT = 720;
    public static int SCR_WIDTH = 1280;
    public OrthographicCamera camera;
    public ScreenBattle screenBattle;
    public ScreenMenu screenMenu;
    public ScreenSearch screenSearch;
    public ScreenCharacterSelect screenCharacterSelect;
    public int selectedCharacter;

    @Override
    public void create() {
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, SCR_WIDTH, SCR_HEIGHT);

        selectedCharacter = 0;

        screenBattle = new ScreenBattle(this);
        screenMenu = new ScreenMenu(this);
        screenCharacterSelect = new ScreenCharacterSelect(this);

        screenBattle.setPlayerCharacter(selectedCharacter);

        GameClient.getInstance().sendHero(selectedCharacter);

        setScreen(screenMenu);
    }

    public void setSelectedCharacter(int index) {
        this.selectedCharacter = index;
        if (screenBattle != null) {
            screenBattle.setPlayerCharacter(index);
        }
        GameClient.getInstance().sendHero(index);
    }

    @Override
    public void dispose() {
        batch.dispose();
        if (screenBattle != null) screenBattle.dispose();
        if (screenMenu != null) screenMenu.dispose();
        if (screenCharacterSelect != null) screenCharacterSelect.dispose();
        if (screenSearch != null) screenSearch.dispose();
    }
}