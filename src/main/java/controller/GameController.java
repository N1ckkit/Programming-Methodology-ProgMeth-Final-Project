package controller;


import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import logic.player.Player;
import logic.apps.OpenableApp;
import logic.base.*;
import logic.interfaces.Interactable;


import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;

import static controller.MapController.gameLoop;


/**
 * Controls the main game logic,
 * entity management, and game loop operations.
 */
public class GameController {

    /**
     * Singleton instance of the game controller.
     */
    private static GameController ourInstance = new GameController();

    /**
     * Stores entities waiting to be added.
     * Did not use in the game currently.
     */
    public ArrayList<Entity> toAdd = new ArrayList<>();

    /**
     * Stores entities waiting to be removed.
     * Did not use in the game currently.
     */
    public ArrayList<Entity> toRemove = new ArrayList<>();

    /**
     * Returns the singleton instance
     * of the game controller.
     *
     * @return the game controller instance
     */
    public static GameController getInstance() {
        return ourInstance;
    }

    /**
     * Check collision between entity array and unit.
     *
     * @param root pane that contain entities and unit
     * @param entities array that has all entities in the game.
     * @param unit unit to be check collision with.
     */
    public void checkCollision(StackPane root, ArrayList<Entity> entities, Unit unit){
        if (unit instanceof Player) {
            ((Player) unit).clearAction();
        }
        unit.setCanMoveUp(true);
        unit.setCanMoveDown(true);
        unit.setCanMoveLeft(true);
        unit.setCanMoveRight(true);
        for (Entity entity : entities){
            if (entity instanceof Player) continue;
            entity.checkCollision(unit);
        }
        checkBounds(root.getWidth(), root.getHeight(), unit);
    }

    /**
     * Check collision between node(isn't entity) and unit.
     *
     * @param node node to be check collision with.
     * @param unit unit to be check collision with.
     */
    public void checkCollision(Node node, Unit unit){
        Bounds u = unit.getHitbox().localToScene(unit.getHitbox().getBoundsInLocal());

        //create future bound
        Bounds swept = createSweptBounds(u, unit.getSpeed(), unit.getDy());
        Bounds b = node.localToScene(node.getBoundsInLocal());

        if (!swept.intersects(b)) return;

        double overlapLeft = b.getMaxX() - u.getMinX();
        double overlapRight = u.getMaxX() - b.getMinX();
        double overlapTop = b.getMaxY() - u.getMinY();
        double overlapBottom = u.getMaxY() - b.getMinY();

        double minOverlap = Math.min(Math.min(overlapLeft, overlapRight), Math.min(overlapTop, overlapBottom));

        unit.andCanMoveUp((minOverlap != overlapTop));
        unit.andCanMoveDown(minOverlap != overlapBottom);
        unit.andCanMoveLeft(minOverlap != overlapLeft);
        unit.andCanMoveRight(minOverlap != overlapRight);

    }

    /**
     * Creates future bound based on unit's movement direction.
     *
     * @param p the original unit bounds
     * @param dx movement on the x-axis
     * @param dy movement on the y-axis
     * @return the swept bounds
     */
    private Bounds createSweptBounds(Bounds p, double dx, double dy) {
        double minX = dx < 0 ? p.getMinX() + dx : p.getMinX();
        double minY = dy < 0 ? p.getMinY() + dy : p.getMinY();
        double maxX = dx > 0 ? p.getMaxX() + dx : p.getMaxX();
        double maxY = dy > 0 ? p.getMaxY() + dy : p.getMaxY();
        return new BoundingBox(minX, minY, maxX - minX, maxY - minY);
    }

    /**
     * Checks whether the unit is outside
     * the scene boundaries and restricts movement
     * in the corresponding direction.
     *
     * @param sceneWidth the width of the scene
     * @param sceneHeight the height of the scene
     * @param unit the unit to check boundaries for
     */
    public void checkBounds(double sceneWidth, double sceneHeight, Unit unit) {
        if (unit.getX() - unit.getHitbox().getWidth()/2 < -sceneWidth/2) {
            unit.andCanMoveLeft(false);
        } else if (unit.getX() + unit.getHitbox().getWidth()/2 > sceneWidth/2) {
            unit.andCanMoveRight(false);
        }


        if (unit.getY() - unit.getHitbox().getHeight()/2 < -sceneHeight/2) {
            unit.andCanMoveUp(false);
        } else if (unit.getY() + unit.getHitbox().getHeight()/2 > sceneHeight/2) {
            unit.andCanMoveDown(false);
        }


    }

    /**
     * Check interaction between Interactable array and player.
     *
     * @param root pane that contain interactable and player.
     * @param player player to be check collision with.
     */
    public void checkInteractable(Pane root, Player player){

        for (Interactable i : Interactable.interactable) {
            if (i.intersect(player.getHitbox())) {
                i.interact(root, player);
            }
        }


    }

    /**
     * Adding entity in array and other array.
     * Did not use in the game currently.
     *
     * @param entity
     */
    public void addEntity(Entity entity) {
        Entity.entities.add(entity);
        if (entity instanceof Interactable) {
            Interactable.interactable.add((Interactable) entity);
        }
        if (entity instanceof App) {
            App.apps[((App) entity).getRow()][((App) entity).getCol()] = (App) entity;
        }

    }

    /**
     * Adding more that two entity in array and other array.
     * Did not use in the game currently.
     *
     */
    public void addEntity(Entity... entities) {
        for (Entity entity : entities) {
            Entity.entities.add(entity);
            if (entity instanceof Interactable) {
                Interactable.interactable.add((Interactable) entity);
            }
            if (entity instanceof App) {
                App.apps[ ((App) entity).getRow() ][ ((App) entity).getCol() ] = (App) entity;
            }

        }
    }

    /**
     * Use to remove from all array that contain entity.
     *
     * @param pane pane that contain this entity (app will use different pane)
     * @param entity entity want to be removed.
     */
    public void removeEntity(Pane pane, Entity entity) {
        pane.getChildren().remove(entity.getGroup());

        Entity.entities.remove(entity);

        if (entity instanceof Interactable) {
            Interactable.interactable.remove(entity);
        }
    }


    /**
     * Returns an openable app from the apps array.
     * The app will be cast to OpenableApp.
     *
     * @param row the row index of the app
     * @param col the column index of the app
     * @return the OpenableApp at the specified position,
     *         or null if the app is not openable
     */
    public OpenableApp getOpenable(int row, int col) {
        App app = App.apps[row][col];
        if (app instanceof OpenableApp) {
            return (OpenableApp) app;
        }
        return null;
    }

    /**
     * Changes the panel of an openable app
     * and remove old panel from entity array.
     *
     * @param root the main root container
     * @param app the target openable app
     * @param panel the new panel to replace with
     */
    public void changePanel(StackPane root, OpenableApp app, Panel panel ){
        removeEntity(root, app.getPanel());
        app.changePanel(root, panel);
    }

    /**
     * Finds an item by its name.
     *
     * @param name the name of the item
     * @return the matching item, or null if not found
     */
    public Item findItem(String name) {
        for (Item item : Item.items) {
            if (item.getName() == name) {
                return item;
            }
        }
        return null;
    }

    /**
     * Clears all game entities and resets
     * the player's status and inventory.
     *
     * @param player the player to reset
     */
    public void clearEntity(Player player) {

        Entity.entities.clear();
        Interactable.interactable.clear();
        Item.items.clear();

        player.getItemsList().clear();
        player.setGlitch(0);
        player.setHp(100);


    }

    /**
     * Starts the main game loop
     * and the player's update timer.
     *
     * @param player the player instance
     */
    public void startLoop(Player player){
        gameLoop.start();
        player.getTimer().start();
    }

    /**
     * Stops the main game loop
     * and the player's update timer.
     *
     * @param player the player instance
     */
    public void stopLoop(Player player){
        gameLoop.stop();
        player.getTimer().stop();
    }
}
