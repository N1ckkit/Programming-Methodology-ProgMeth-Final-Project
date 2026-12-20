package logic.base;

import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import logic.player.Player;
import logic.interfaces.Interactable;

import java.util.ArrayList;

/**
 * Represents a panel in the game.
 * A panel can display puzzles, animations,
 * and interactive UI elements.
 */
public class Panel extends Entity implements Interactable {

    /**
     * The visual image of the panel.
     */
    protected ImageView panelView;

    /**
     * The x-coordinate of the panel.
     */
    protected double x;

    /**
     * The y-coordinate of the panel.
     */
    protected double y;

    /**
     * Indicates whether the panel can be dragged.
     */
    protected boolean canDrag;

    /**
     * Indicates whether the panel is visible.
     */
    protected boolean visible;

    /**
     * Indicates whether the mouse is hovering over the panel.
     */
    protected boolean hover;

    /**
     * Thread used for hover-related behavior.
     */
    protected Thread hoverThread = null;

    /**
     * Stores the puzzles contained in the panel.
     */
    protected ArrayList<Puzzle> puzzles;

    /**
     * Represents the current puzzle stage.
     */
    protected IntegerProperty stage = new SimpleIntegerProperty(0);


    /**
     * Creates a panel with a puzzle contain inside.
     *
     * @param name the panel name
     * @param appearance the appearance path of the panel
     */
    public Panel(String name, String appearance) {
        super(name, appearance);

        setPuzzles(new ArrayList<Puzzle>());
        setStage(0);
    }

    /**
      * Creates image and hitbox of this panel
      * And setup all values then store in entity and interactable array
      * @param root the pane that contains the entity.
      */
    @Override
    public void makeImage(Pane root) {
        visible = true;

        // Initialize bg
        panelView = new ImageView();
        panelView.setSmooth(false);
        Image appearance = new Image(getAppearance());
        panelView.setImage(appearance);
        panelView.setViewOrder(2);

        // Initialize button
        ImageView btn = new ImageView(new Image("buttons/Close_Button.png",30, 30,true,false));
        btn.setOnMouseClicked(e ->{
            setVisibleAll(group, false);
        });

        // Initialize tab bar
        Rectangle tab = new Rectangle(appearance.getWidth() , btn.getBoundsInLocal().getHeight());
        tab.setFill(Paint.valueOf("C6BAA7"));
        tab.setStroke(Paint.valueOf("#514940"));
        tab.setStrokeWidth(2.5);

        // Initialize hitbox
        setHitbox(new Rectangle(appearance.getWidth(),appearance.getHeight()));
        hitbox.setFill(Color.TRANSPARENT);
        hitbox.setStroke(Color.valueOf("#514940"));
        hitbox.setStrokeWidth(2.5);

        // Setup all values
        group.setSnapToPixel(false);
        group.setMaxWidth(hitbox.getWidth());
        group.setMaxHeight(hitbox.getHeight());
        group.getChildren().addAll(panelView, tab, hitbox, btn);
        group.setViewOrder(-1);
        group.setPickOnBounds(true);

        StackPane.setAlignment(btn, Pos.TOP_RIGHT);
        StackPane.setAlignment(hitbox, Pos.CENTER);
        StackPane.setAlignment(panelView, Pos.CENTER);
        StackPane.setAlignment(tab, Pos.TOP_CENTER);
        root.getChildren().add(group);
        setupPanelMovement(root);



        entities.add(this);
        Interactable.interactable.add(this);
    }



    /**
     * Checks collision between the entity and a unit.
     * Check inside and outside collision expect right and left side of this panel.
     *
     * @param unit the unit to check collision with
     */
    @Override
    public void checkCollision(Unit unit){
        Bounds p = unit.getHitbox().localToScene(unit.getHitbox().getBoundsInLocal());

        // Create future bound
        Bounds swept = createSweptBounds(p, unit.getDx(), unit.getDy());
        Bounds b = hitbox.localToScene(hitbox.getBoundsInLocal());

        if (!p.intersects(b) || !visible || hover) {
            return;
        }

        boolean isCorner;
        double overlapTop = b.getMaxY() - swept.getMinY();
        double overlapBottom = swept.getMaxY() - b.getMinY();
        double minOverlap;

        // Check Corner Collision
        isCorner = ((swept.getMinY() < b.getMinY() && b.getMinY() < swept.getMaxY())
                || (swept.getMinY() < b.getMaxY() && b.getMaxY() < swept.getMaxY()));

        if (isCorner){
            double overlapLeft = b.getMaxX() - swept.getMinX();
            double overlapRight = swept.getMaxX() - b.getMinX();
            double minCornerOverlap = Math.min(Math.min(overlapRight, overlapLeft), Math.min(overlapBottom, overlapTop));;
            unit.andCanMoveLeft(minCornerOverlap != overlapLeft);
            unit.andCanMoveRight(minCornerOverlap != overlapRight);

        }

        // Check Inner Collision
        if (b.getMinY() <= swept.getMinY() + 10 && swept.getMaxY() - 20 <= b.getMaxY()) {
            overlapTop = b.getMinY() - swept.getMinY();
            overlapBottom = swept.getMaxY() - b.getMaxY();
            minOverlap = Math.min(Math.abs(overlapBottom), Math.abs(overlapTop));
            unit.andCanMoveUp(minOverlap != overlapTop);
            unit.andCanMoveDown(minOverlap != overlapBottom);
        } else {
            minOverlap = Math.min(overlapBottom, overlapTop);
            unit.andCanMoveUp(minOverlap != overlapTop);
            unit.andCanMoveDown(minOverlap != overlapBottom);
        }

    }


    /**
     * Checks if the panel intersects with the given node(hitbox)'s center.
     * @param node the node to check intersection with
     * @return true if the object intersects with the node, otherwise false
     */
    @Override
    public boolean intersect(Node node){
        if (!isVisible()) return false;
        Bounds b = node.localToScene(node.getBoundsInLocal());
        double x = b.getCenterX();
        double y = b.getCenterY();

        return hitbox.localToScene(hitbox.getBoundsInLocal()).contains(x, y);
    }

    /**
     * Handles interaction between the player and the panel.
     * If player interact with panel that has puzzles, player can solve the puzzle.
     *
     * @param root the main container of the scene
     * @param player the player interacting with the item
     */
    @Override
    public void interact(Pane root, Player player) {
        if (getPuzzle() != null && intersect(player.getHitbox())){
            getPuzzle().solve(root, player);
        } else if (getPuzzle() != null) {
            getPuzzle().setSolving(false);
        }
    }

    /**
     * setup panel movement to be dragged on inside map with mouse interaction.
     *
     * @param root node that contain this panel.
     */
    public void setupPanelMovement(Node root) {
        double[] offset = new double[2];

        hitbox.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> {
            canDrag = true;
        });
        hitbox.addEventHandler(MouseEvent.MOUSE_EXITED,e -> {
            canDrag = false;

        });

        root.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> {
            if (canDrag) {
                offset[0] = e.getSceneX() - group.getTranslateX();
                offset[1] = e.getSceneY() - group.getTranslateY();
                setHover(true);
                group.setOpacity(0.75);
                hover();
            }
        });


        root.addEventHandler(MouseEvent.MOUSE_DRAGGED,e -> {
            if (canDrag) {
                hover = true;
                group.setOpacity(0.75);

                double newX = e.getSceneX() - offset[0];
                double newY = e.getSceneY() - offset[1];

                setX(Math.clamp(newX, -640 + hitbox.getWidth()/2, 640 - hitbox.getWidth()/2));
                setY(Math.clamp(newY, -360 + hitbox.getHeight()/2, 310 - hitbox.getHeight()/2));

                hover();


            }
        });
    }

    /**
     * Make this panel hover ,reduce opacity and can not be dragged for 1000 millisecond.
     */
    public void hover() {
        if (hoverThread != null) hoverThread.interrupt();

        hoverThread = new Thread(() -> {
            try {
                Thread.sleep(1000);
                Platform.runLater(() -> {
                    hover = false;
                    group.setOpacity(1);
                });
            } catch (InterruptedException ex) {

            }
        });
        hoverThread.setDaemon(true);
        hoverThread.start();
    }

    public void addPuzzle(Puzzle puzzle){
        this.puzzles.add(puzzle);
    }

    public void nextStage(){
        stage.set(stage.get() + 1 );
    }

    //Getters

    public boolean canDrag() {
        return canDrag;
    }

    public boolean Hover(){
        return hover;
    }

    public boolean isVisible() {
        return visible;
    }

    public ImageView getPanelView(){
        return panelView;
    }

    public Puzzle getPuzzle() {
         if (stage.get() < puzzles.size()) {
             return puzzles.get(stage.get());
        } else {
             return null;
         }
    }
    public ArrayList<Puzzle> getPuzzles() {
        return puzzles;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public int getStage() {
        return stage.get();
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

    public void setCanDrag(boolean canDrag) {
        this.canDrag = canDrag;
    }

    public void setHover(boolean hover) {
        this.hover = hover;
    }

    public void setVisibleAll(Node node, boolean visible) {
        this.visible = visible;
        node.setVisible(visible);

        if (node instanceof Parent p) {
            for (Node child : p.getChildrenUnmodifiable()) {
                setVisibleAll(child, visible);
            }
        }
    }

    public void setIsVisible(boolean visible) {
        this.visible = visible;
    }

    public void setPanelView(ImageView panelView) {
        this.panelView = panelView;
    }

    public void setPuzzles(ArrayList<Puzzle> puzzles) {
        this.puzzles = puzzles;
    }

    public void setStage(int stage){
        this.stage.set(Math.max(0, stage));
    }

    //Property
    public IntegerProperty stageProperty(){
        return stage;
    }

}

