package logic.interfaces;

import javafx.scene.Node;
import javafx.scene.layout.Pane;
import logic.player.Player;

import java.util.concurrent.CopyOnWriteArrayList;


/**
 * Represents an object that can interact with the player.
 */
public interface Interactable {
    /**
     * Stores all interactable objects.
     */
    CopyOnWriteArrayList<Interactable> interactable = new CopyOnWriteArrayList<>();

    /**
     * Handles interaction between the player and the interactable.
     *
     * @param root the main container of the scene
     * @param player the player interacting with the item
     */
    void interact(Pane root, Player player);

    /**
     * Checks if the object intersects with the given node (hitbox).
     * @param node the node to check intersection with
     * @return true if the object intersects with the node, otherwise false
     */
    boolean intersect(Node node);

}
