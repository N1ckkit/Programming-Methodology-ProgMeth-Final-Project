package logic.base;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.Node;
import javafx.util.Duration;
import logic.Glitch;
import logic.player.PlayerAction;
import javafx.geometry.Pos;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import logic.player.Player;
import logic.interfaces.Interactable;

import java.util.ArrayList;

import static application.Main.addSoundEffect;

/**
 * Represents a collectible or interactable item in the game.
 */
public class Item extends Entity implements Interactable {

    /**
     * The x-coordinate of the item.
     */
    protected double x;

    /**
     * The y-coordinate of the item.
     */
    protected double y;

    /**
     * Indicates if the item has been collected.
     */
    protected BooleanProperty isCollect = new SimpleBooleanProperty(false);

    /**
     * Stores all items in the game.
     */
    public static ArrayList<Item> items = new ArrayList<>();

    /**
     * Creates an item at the specified position.
     *
     * @param name the name of the item
     * @param appearance the appearance path of the item
     * @param x the x-coordinate of the item
     * @param y the y-coordinate of the item
     */
    public Item(String name, String appearance, double x, double y) {
        super(name, appearance, 40, 40);

        setX(x);
        setY(y);

        if (!(this instanceof Glitch)){
            Interactable.interactable.add(this);
        }
    }

    /**
      * Creates image, animation and hitbox of this app.
      *  and setup all values then store in entity and item array
      * @param root the pane that contains the entity.
      */
    @Override
    public void makeImage(Pane root) {

        //Initialize value
        ImageView itemView = new ImageView();
        Image appearance = new Image(super.getAppearance(),50,50,true,false);


        itemView.setImage(appearance);

        hitbox.setFill(Color.TRANSPARENT);
        //hitbox.setStroke(Color.GREEN);

        group.setMaxWidth(60);
        group.setMaxHeight(60);


        group.getChildren().addAll(itemView, hitbox);
        StackPane.setAlignment(hitbox, Pos.CENTER);
        StackPane.setAlignment(itemView, Pos.CENTER);

        root.getChildren().add(group);
        setUpFloating(group);

        entities.add(this);
        if (!(this instanceof Glitch)) {
            items.add(this);
        }
    }

    @Override
    public void checkCollision(Unit unit) {
        if (!isCollect() && unit instanceof Player && intersect(unit.getHitbox())){
            ((Player) unit).setAction(PlayerAction.INTERACTABLE);
        }
    }

    /**
     * Handles interaction between the player and the item.
     * The item will be collected if the player interacts with it.
     *
     * @param root the main container of the scene
     * @param player the player interacting with the item
     */
    @Override
    public void interact(Pane root, Player player) {
        if (!isCollect() && player.isInteract()){
            if (getGroup().isVisible()){
                addSoundEffect("/sound/pickup_item.wav");

                player.getItemsList().add(this);
                group.setVisible(false);
                setCollect(true);
            }
        }
    }

    /**
     * Creates a floating animation effect for item.
     *
     * @param group the node to animate
     */
    public void setUpFloating(Node group){
        Timeline floatAnimation = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(group.translateYProperty(), getY() -10)
                ),
                new KeyFrame(Duration.seconds(1),
                        new KeyValue(group.translateYProperty(), getY() +10 ,
                                Interpolator.EASE_BOTH)
                )
        );

        floatAnimation.setAutoReverse(true);
        floatAnimation.setCycleCount(Timeline.INDEFINITE);
        floatAnimation.play();
    }

    //Getters
    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public boolean isCollect() {
        return isCollect.get();
    }

    //Setters
    public void setX(double x) {
        this.x = x;
        if (group != null){
            group.setTranslateX(x);
        }
    }

    public void setY(double y) {
        this.y = y;
        if (group != null){
            group.setTranslateY(y);
        }
    }

    public void setCollect(boolean collect) {
        isCollect.set(collect);
    }

    //Properties
    public BooleanProperty isCollectProperty(){
        return isCollect;
    }
}
