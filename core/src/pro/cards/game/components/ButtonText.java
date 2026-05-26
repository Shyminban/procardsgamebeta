package pro.cards.game.components;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;

public class ButtonText {

    BitmapFont font;

    String text;
    Texture texture;

    public int x;
    public int y;
    int textX, textY;
    int buttonWidth, buttonHeight;
    int textWidth, textHeight;

    public ButtonText(int x, int y, Float size, String text, String texturebutton) {
        this.text = text;
        this.x = x;
        this.y = y;
        texture = new Texture(texturebutton);

        font = new BitmapFont();
        font.getData().scale(5f + size);
        font.setColor(Color.WHITE);

        GlyphLayout gl = new GlyphLayout(font, text);
        textWidth = (int) gl.width;
        textHeight = (int) gl.height;

        buttonWidth = (int) (texture.getWidth() * size);
        buttonHeight = (int) (texture.getHeight()* size);

        textX = x + (buttonWidth - textWidth) / 2;
        textY = y + (buttonHeight + textHeight) / 2;
    }

    public boolean isHit(int tx, int ty) {
        return tx >= x && tx <= x + buttonWidth
                && ty >= y && ty <= y + buttonHeight;
    }

    public void draw(Batch batch) {
        batch.draw(texture, x, y, buttonWidth, buttonHeight);
        font.draw(batch, text, textX, textY);
    }

    public void dispose() {
        texture.dispose();
        font.dispose();
    }
}