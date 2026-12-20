package logic;

import javafx.application.Platform;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ChangeListener;
import logic.base.Item;
import logic.base.Unit;
import logic.player.Player;

import static application.Main.addSoundEffect;

/**
 * Represents a collectible Glitch item. It is a currency that can buy an item from shop.
 * When collected, it increases the player's glitch count.
 */
public class Glitch extends Item {

    /**
     * Creates a Glitch item at the specified coordinates.
     * also setup on collect this, remove this from node that contain glitch.
     *
     * @param x the x-coordinate of the item
     * @param y the y-coordinate of the item
     */
    public Glitch(double x, double y) {
        super("Glitch", "/items/Glitch.gif", x, y);
        isCollect = new SimpleBooleanProperty(false);

        ChangeListener<Boolean> GlitchListener = (obs, old, newVal) -> {
            Platform.runLater(() -> {
                addSoundEffect("/sound/pickup_glitch.wav");
                this.getGroup().getChildren().clear();
            });
        };

        isCollectProperty().addListener(GlitchListener);
    }

    /**
     * Checks collision between the item and a unit.
     *
     * @param unit the unit especially player to check for collision
     *
     */
    @Override
    public void checkCollision(Unit unit) {
        if (unit instanceof Player) {
            if (unit.intersect(hitbox) && group.isVisible()){
                isCollect.set(true);
                ((Player) unit).setGlitch(((Player) unit).getGlitch() + 1);
            }
        }
    }
}
