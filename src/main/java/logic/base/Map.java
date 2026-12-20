package logic.base;

import controller.GameController;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import logic.Shop;
import logic.interfaces.Interactable;
import logic.player.Player;

import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Represents a base game map.
 * Handles map initialization, entities,
 * shop setup, and game loop control.
 */
abstract public class Map {

    /**
     * Stores all entities in the map.
     */
    public ArrayList<Entity> entities = Entity.entities;

    /**
     * Stores all applications in the map.
     */
    public App[][] apps = App.apps;

    /**
     * Stores all interactable objects in the map.
     */
    public CopyOnWriteArrayList<Interactable> interactable =
            Interactable.interactable;

    /**
     * The player in the map.
     */
    public Player player;

    /**
     * The shop system of the map.
     */
    public Shop shop;

    /**
     * Controls the game logic and events.
     */
    public GameController controller;

    /**
     * Creates a map and initializes its systems.
     *
     * @param root the main root container
     * @param screen the game screen layout
     * @param player the player instance
     * @param controller the game controller
     */
    public Map(StackPane root, GridPane screen, Player player, GameController controller) {

        this.controller = controller;
        this.player = player;

        controller.clearEntity(player);


    }

    /**
     * Initializes the map objects and layout.
     *
     * @param root the main root container
     * @param screen the game screen layout
     */
    abstract public void initializeMap(StackPane root, GridPane screen);

    /**
     * Initializes the shop system of the map.
     *
     * @param root the main root container
     * @param screen the game screen layout
     */
    abstract public void initializeShop(StackPane root, GridPane screen);

}
