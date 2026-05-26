
package pro.cards.game.components;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class Card {
    public ButtonText button;
    int originalY;
    int currentY;
    int targetY;
    boolean isRaised;
    int x;
    float scale;
    String texturePath;

    public Card(int x, int y, float scale, String texturePath) {
        this.x = x;
        this.originalY = y;
        this.currentY = y;
        this.targetY = y;
        this.isRaised = false;
        this.scale = scale;
        this.texturePath = texturePath;
        this.button = new ButtonText((int) x, y, scale, "", texturePath);
    }

    public void update() {
        if (currentY < targetY) {
            currentY += 5;
            if (currentY > targetY) currentY = targetY;
            updateButtonPosition();
        } else if (currentY > targetY) {
            currentY -= 5;
            if (currentY < targetY) currentY = targetY;
            updateButtonPosition();
        }
    }

    private void updateButtonPosition() {
        this.button = new ButtonText((int) x, currentY, scale, "", texturePath);
    }

    public void raise() {
        if (!isRaised) {
            targetY = originalY + 40;
            isRaised = true;
        }
    }

    public void lower() {
        if (isRaised) {
            targetY = originalY;
            isRaised = false;
        }
    }

    public void toggle() {
        if (isRaised) {
            lower();
        } else {
            raise();
        }
    }

    public boolean isHit(int touchX, int touchY) {
        return button.isHit(touchX, touchY);
    }

    public void draw(SpriteBatch batch) {
        button.draw(batch);
    }

    public void dispose() {
        button.dispose();
    }

    public boolean isRaised() {
        return isRaised;
    }
}