package logic.player;


import javafx.animation.*;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.util.Duration;
import logic.base.Unit;
import logic.base.Item;

import java.util.ArrayList;

import static application.Main.addSoundEffect;

/**
 * Represents the controllable player character.
 * Handles movement, interaction, animations,
 * inventory.
 */
public class Player extends Unit {
    /**
     * Stores the player's collected items.
     */
    private ArrayList<Item> itemsList = new ArrayList<>();

    /**
     * Represents the player's glitch currency.
     */
    private IntegerProperty glitch;

    /**
     * The current action or animation state of the player.
     */
    private PlayerAction action;

    /**
     * Indicates whether the player is interacting.
     */
    private boolean interact;

    /**
     * Popup image displayed above the player.
     */
    private ImageView popup = new ImageView();

    /**
     * Main animation timer for player updates.
     * Marked transient to avoid serialization.
     */
    private transient AnimationTimer timer;

     /** Floating animation for popup effects.
      * Marked transient to avoid serialization.
      */
     private transient Timeline floatAnimation;

    private final Image RUN_LEFT = new Image("player/Player_run_left.gif",80,80,true,false);
    private final Image RUN_RIGHT = new Image("player/Player_run_right.gif",80,80,true,false);
    private final Image IDLE_LEFT = new Image("player/Player_idle_left.gif",80,80,true,false);
    private final Image IDLE_RIGHT = new Image("player/Player_idle_right.gif",80,80,true,false);
    private final Image IDLE_FRONT = new Image("player/Player_idle_front.gif",80,80,true,false);
    private final Image FALL_LEFT = new Image("player/Player_fall_left.png",80,80,true,false);
    private final Image FALL_RIGHT = new Image("player/Player_fall_right.png",80,80,true,false);

    private final Image ARROW_UP = new Image("player/Arrow_Up.png",40,40,true,false);
    private final Image ARROW_DOWN = new Image("player/Arrow_Down.png",40,40,true,false);
    private final Image ARROW_LEFT = new Image("player/Arrow_Left.png",40,40,true,false);
    private final Image ARROW_RIGHT = new Image("player/Arrow_Right.png",40,40,true,false);
    private final Image POPUP_INTERSECT = new Image("player/Popup_E.png",40,40,true,false);
    private final Image POPUP_SURPRISED = new Image("player/Popup_!.png",40,40,true,false);
    private final Image POPUP_SUCCESS = new Image("player/Popup_Success.png",40,40,true,false);
    private final Image POPUP_FAIL = new Image("player/Popup_Fail.png",40,40,true,false);
    private final Image POPUP_LOCK = new Image("player/Popup_Lock.png",40,40,true,false);

    /**
     * Represent arrow action for player used for interact with puzzle.
     */
    private final ArrayList<PlayerAction> arrow = new ArrayList<>();

    public Player(Pane root, double x, double y) {

        super("Player", x, y, 100, "/player/Player_idle_front.gif");
        glitch = new SimpleIntegerProperty(0);
        action = PlayerAction.NULL;
        popup.setTranslateY(-100);
        group.getChildren().add(popup);
        group.setAlignment(popup, Pos.TOP_CENTER);

        arrow.add(PlayerAction.ARROW_UP);
        arrow.add(PlayerAction.ARROW_DOWN);
        arrow.add(PlayerAction.ARROW_LEFT);
        arrow.add(PlayerAction.ARROW_RIGHT);

        makeImage(root);
        group.setViewOrder(-3);
    }

    /**
     * Creates image, movement, animation and hitbox of this app.
     *  and setup all values.
     * @param pane node that contains the entity.
     */
    @Override
    public void makeImage(Pane pane) {
        super.makeImage(pane);
        setupMovement(pane);
        setUpFloating(pane);
        movePlayer();

    }


    /**
     * Receive value from keyboard then setup player appearance, interaction and movement.
     */
    public void setupMovement(Node root) {

        root.addEventHandler(KeyEvent.KEY_PRESSED, e -> {

            switch (e.getCode()) {
                case W -> moveUp = true;
                case S -> moveDown = true;
                case A -> moveLeft = true;
                case D -> moveRight = true;

                case SPACE -> {
                    jump = true;
                    if (getAppearance() == "player/Player_idle_right.gif"){
                        unitView.setImage(FALL_RIGHT);
                        setAppearance("player/Player_fall_right.png");
                    } else if (getAppearance() == "player/Player_idle_left.gif") {
                        unitView.setImage(FALL_LEFT);
                        setAppearance("player/Player_fall_left.png");
                    }
                }
                case E -> {
                    if (action == PlayerAction.INTERACTABLE) setInteract(true);
                }

            }
        });

        root.addEventHandler(KeyEvent.KEY_RELEASED,e -> {
            switch (e.getCode()) {
                case W -> moveUp = false;
                case S -> moveDown = false;
                case A -> {
                    moveLeft = false;
                    if (!moveRight) {
                        if (canMoveDown) {
                            unitView.setImage(FALL_LEFT);
                            setAppearance("player/Player_fall_left.png");
                        } else {
                            unitView.setImage(IDLE_LEFT);
                            setAppearance("player/Player_idle_left.gif");
                        }
                    }
                }
                case D -> {
                    moveRight = false;
                    if (!moveLeft) {
                        if (canMoveDown) {
                            unitView.setImage(FALL_RIGHT);
                            setAppearance("player/Player_fall_right.png");
                        } else {
                            unitView.setImage(IDLE_RIGHT);
                            setAppearance("player/Player_idle_right.gif");
                        }
                    }
                }
                case SPACE ->
                        jump = false;
                case E ->
                        setInteract(false);
            }
        });
        root.setFocusTraversable(true);
    }

    /**
     * setup player popup animation to be floating above player when show up.
     */
    public void setUpFloating(Node root){
        floatAnimation = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(popup.translateYProperty(), -30)
                ),
                new KeyFrame(Duration.seconds(1),
                        new KeyValue(popup.translateYProperty(), -40,
                                Interpolator.EASE_BOTH)
                )
        );

        floatAnimation.setAutoReverse(true);
        floatAnimation.setCycleCount(Timeline.INDEFINITE);
        floatAnimation.play();
    }

    /**
     * Handles player movement, jump, hover behavior in the map.
     * Update coordinate of player.
     */
    public void movePlayer() {

        timer = new AnimationTimer() {
            double prepDy = 0;
            @Override
            public void handle(long now) {

                // Jump handle
                // Check on ground
                if (!jump && !canMoveDown){
                    setDy(0);
                    if (getAppearance() == "player/Player_fall_right.png"){

                        unitView.setImage(IDLE_RIGHT);
                        setAppearance("player/Player_idle_right.gif");
                    } else if (getAppearance() == "player/Player_fall_left.png") {

                        unitView.setImage(IDLE_LEFT);
                        setAppearance("player/Player_idle_left.gif");
                    }
                }
                // Check top obs & Cancel sliding top obs except hover
                if (!canMoveUp){
                    setDy(Math.max(0, dy));
                    setY(y + dy);
                }
                // Check jumpable
                if (jump && !canMoveDown && canMoveUp) {
                    setDy(-jumpPower);
                }
                // Gravity activate
                if (canMoveDown) {
                    setDy(dy + gravity);
                }

                //Check fall sound
                if (Math.abs(prepDy - dy) >= 3 && dy == 0 ) {
                    addSoundEffect("/sound/fall.wav");
                }
                prepDy = dy;


                setY(y + dy);
                setDx(0);
                // Walk left /right handle

                if (moveRight && !moveLeft && canMoveRight) {
                    if (canMoveDown) {
                        unitView.setImage(FALL_RIGHT);
                        setAppearance("player/Player_fall_right.png");
                    } else {
                        unitView.setImage(RUN_RIGHT);
                        setAppearance("player/Player_run_right.gif");

                    }

                    setDx(speed);
                }
                if (moveLeft && !moveRight && canMoveLeft){
                    if (canMoveDown) {
                        unitView.setImage(FALL_LEFT);
                        setAppearance("player/Player_fall_left.png");
                    } else {
                        unitView.setImage(RUN_LEFT);
                        setAppearance("player/Player_run_left.gif");
                    }


                    setDx(-speed);
                }
                setX(x + dx);
                // Hover handle
                if (moveUp && canMoveDown && canMoveUp) setY(y - jumpPower * 0.5);
                if (moveDown && canMoveDown) setY(y + jumpPower * 0.5);



            }
        };
        timer.start();
    }

    /**
     * Updates the popup image based on
     * the player's current action.
     */
    public void showAction() {
        switch (action) {
            case PlayerAction.ARROW_DOWN -> popup.setImage(ARROW_DOWN);
            case PlayerAction.ARROW_UP -> popup.setImage(ARROW_UP);
            case PlayerAction.ARROW_LEFT -> popup.setImage(ARROW_LEFT);
            case PlayerAction.ARROW_RIGHT -> popup.setImage(ARROW_RIGHT);
            case PlayerAction.INTERACTABLE -> popup.setImage(POPUP_INTERSECT);
            case PlayerAction.SURPRISED -> popup.setImage(POPUP_SURPRISED);
            case PlayerAction.SUCCESS -> popup.setImage(POPUP_SUCCESS);
            case PlayerAction.FAIL -> popup.setImage(POPUP_FAIL);
            case PlayerAction.LOCK -> popup.setImage(POPUP_LOCK);
            default -> popup.setImage(null);

        }

    }

    /**
     * clear player's action to null value.
     */
    public void clearAction() {

        this.action = PlayerAction.NULL;

    }


    //Getters
    public ArrayList<Item> getItemsList() {
        return itemsList;
    }

    public int getGlitch() {
        return glitch.get();
    }

    public PlayerAction getAction() {
        return action;
    }

    public boolean isInteract() {
        return interact;
    }

    public AnimationTimer getTimer() {
        return timer;
    }

    //Setters
    public void setItemsList(ArrayList<Item> itemsList){
        this.itemsList = itemsList;
    }

    public void setGlitch(int glitch) {
        this.glitch.set(Math.max(0, glitch));
    }

    public void setAction(PlayerAction newAction) {
        if (newAction.priority >= action.priority) {
            this.action = newAction;
        }
    }

    public void setInteract(boolean interact) {
        this.interact = interact;
    }

    public void setTimer(AnimationTimer timer) {
        this.timer = timer;
    }

    //Property
    public IntegerProperty glitchProperty(){
        return glitch;
    }
}
