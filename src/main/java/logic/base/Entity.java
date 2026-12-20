package logic.base;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;

import java.util.ArrayList;

/**
 * Represents a base entity in the game.
 * An entity can have a name, appearance, hitbox,
 * and collision behavior.
 */
abstract public class Entity {
    /**
     * The name of the entity.
     */
    protected String name;

    /**
     * The collision hitbox of the entity.
     */
    protected Rectangle hitbox;

    /**
     * The image or appearance path of the entity.
     */
    protected String appearance;

    /**
     * The visual container of the entity.
     */
    protected StackPane group = new StackPane();

    /**
     * Stores all entities in the game.
     */
    public static ArrayList<Entity> entities = new ArrayList<>();

    /**
     * Creates an entity without a hitbox (initialize later in makeImage() method).
     *
     * @param name the entity name
     * @param appearance the appearance path of the entity
     */
    public Entity(String name, String appearance){
        setName(name);
        setHitbox(null);
        setAppearance(appearance);
    }

    /**
     * Creates an entity with a specific width and height hitbox.
     *
     * @param name the entity's name
     * @param appearance the appearance path of the entity
     * @param hbWidth the width of the hitbox
     * @param hbHeight the height of the hitbox
     */
    public Entity(String name, String appearance, double hbWidth, double hbHeight){
        setName(name);
        setHitbox(new Rectangle(hbWidth,hbHeight));
        setAppearance(appearance);

    }

    /**
     * Checks if the entity's hitbox intersects with the given node.
     *
     * @param node the hitbox to check collision with
     * @return true if the entity intersects with the node
     */
    public boolean intersect(Node node) {
        return node.localToScene(node.getBoundsInLocal()).intersects(hitbox.localToScene(hitbox.getBoundsInLocal()));
    }

    /**
     * Creates the entity image and adds it to the pane.
     *
     * @param pane the pane that contains the entity
     */
    abstract public void makeImage(Pane pane);

    /**
     * Checks collision between the entity and a unit.
     *
     * @param unit the unit to check collision with
     */
    abstract public void checkCollision(Unit unit);

    /**
     * Creates future bound based on unit's movement direction.
     *
     * @param p the original unit bounds
     * @param dx movement on the x-axis
     * @param dy movement on the y-axis
     * @return the swept bounds
     */
    public Bounds createSweptBounds(Bounds p, double dx, double dy) {
        double minX = dx < 0 ? p.getMinX() + dx : p.getMinX();
        double minY = dy < 0 ? p.getMinY() + dy : p.getMinY();
        double maxX = dx > 0 ? p.getMaxX() + dx : p.getMaxX();
        double maxY = dy > 0 ? p.getMaxY() + dy : p.getMaxY();
        return new BoundingBox(minX, minY, maxX - minX, maxY - minY);
    }


    //Getters
    public String getName() {
        return name;
    }

    public Rectangle getHitbox() {
        return hitbox;
    }

    public String getAppearance() {
        return appearance;
    }

    public StackPane getGroup() {
        return group;
    }

    //Setters
    public void setName(String name) {
        this.name = name==null?"Entity":name;
    }

    public void setHitbox(Rectangle hitbox) {
        this.hitbox = hitbox;
    }

    public void setAppearance(String appearance) {
        this.appearance = appearance;
    }

    public void setGroup(StackPane group) {
        this.group = group;
    }
}
