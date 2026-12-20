package logic.base;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

/**
 * Represents a movable unit in the game.
 * A unit can move, jump, and interact with gravity.
 */
public class Unit extends Entity {

    /**
     * The x-coordinate of the unit.
     */
    protected double x;

    /**
     * The y-coordinate of the unit.
     */
    protected double y;

    /**
     * The health points of the unit.
     */
    protected DoubleProperty hp = new SimpleDoubleProperty();

    /**
     * The gravity force applied to the unit.
     */
    protected double gravity;

    /**
     * The jump strength of the unit.
     */
    protected double jumpPower;

    /**
     * The movement speed of the unit.
     */
    protected double speed;

    /**
     * Horizontal velocity of the unit.
     */
    protected double dx;

    /**
     * Vertical velocity of the unit.
     */
    protected double dy;

    /**
     * The visual image of the unit.
     */
    protected ImageView unitView;


    protected boolean canMoveUp;
    protected boolean canMoveDown;
    protected boolean canMoveLeft;
    protected boolean canMoveRight;

    protected boolean moveUp;
    protected boolean moveDown;
    protected boolean moveLeft;
    protected boolean moveRight;
    protected boolean jump;

    /**
     * Creates a unit with position, health,
     * and movement properties.
     *
     * @param name the name of the unit
     * @param x the x-coordinate of the unit
     * @param y the y-coordinate of the unit
     * @param hp the health points of the unit
     * @param appearance the appearance path of the unit
     */
    public Unit(String name, double x, double y, double hp, String appearance){
        super(name,appearance);
        this.x = x;
        this.y = y;
        setHp(hp);
        setGravity(0.15);
        setDy(0);
        setJumpPower(3.8);
        setSpeed(4.5);

    }

    /**
     * Creates image and hitbox of this unit.
     *  and setup all values then store in entity array
     * @param root the pane that contains the entity.
     */
    @Override
    public void makeImage(Pane root) {
        unitView = new ImageView();

        //fixed value
        Image appearance = new Image(getAppearance(),80,80,true,false);
        setHitbox(new Rectangle(appearance.getWidth()/2,appearance.getHeight()/1.25));


        unitView.setImage(appearance);
        hitbox.setFill(Color.TRANSPARENT);
        //hitbox.setStroke(Color.RED);

        group.getChildren().addAll(unitView, hitbox);
        group.setMaxWidth(appearance.getWidth()/2);
        group.setMaxHeight(appearance.getHeight()/1.25);

        group.setTranslateX(x);
        group.setTranslateY(y);
        StackPane.setAlignment(hitbox, Pos.CENTER);
        StackPane.setAlignment(unitView, Pos.CENTER);
        root.getChildren().add(group);

        entities.add(this);
    }


    /**
     * Checks collision between the entity and a unit.
     * Did not use in game currently.
     *
     * @param unit the unit to check collision with
     */
    @Override
    public void checkCollision(Unit unit){
        Bounds p = unit.getHitbox().localToScene(unit.getHitbox().getBoundsInLocal());
        unit.setCanMoveUp(true);
        unit.setCanMoveDown(true);
        unit.setCanMoveLeft(true);
        unit.setCanMoveRight(true);

        //Create future bound
        Bounds b = hitbox.localToScene(hitbox.getBoundsInLocal());

        if (!p.intersects(b)) return;

        double overlapLeft = b.getMaxX() - p.getMinX();
        double overlapRight = p.getMaxX() - b.getMinX();
        double overlapTop = b.getMaxY() - p.getMinY();
        double overlapBottom = p.getMaxY() - b.getMinY() ;


        double minOverlap = Math.min(Math.min(overlapLeft, overlapRight), Math.min(overlapTop, overlapBottom));

        unit.andCanMoveUp(minOverlap != overlapTop);
        unit.andCanMoveDown(minOverlap != overlapBottom);
        unit.andCanMoveLeft(minOverlap != overlapLeft);
        unit.andCanMoveRight(minOverlap != overlapRight);

    }

    public void andCanMoveUp(boolean canMoveUp){
        this.canMoveUp &= canMoveUp;
    }
    public void andCanMoveDown(boolean canMoveDown){
        this.canMoveDown &= canMoveDown;
    }
    public void andCanMoveLeft(boolean canMoveLeft){
        this.canMoveLeft &= canMoveLeft;
    }
    public void andCanMoveRight(boolean canMoveRight){
        this.canMoveRight &= canMoveRight;
    }

    //Getters

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getHp() {
        return hp.get();
    }

    public double getGravity() {
        return gravity;
    }

    public double getJumpPower() {
        return jumpPower;
    }

    public double getDx() {
        return dx;
    }

    public double getDy() {
        return dy;
    }

    public boolean canMoveDown() {
        return canMoveDown;
    }

    public boolean canMoveUp() {
        return canMoveUp;
    }

    public boolean canMoveLeft() {
        return canMoveLeft;
    }

    public boolean canMoveRight() {
        return canMoveRight;
    }

    public ImageView getUnitView(){
        return unitView;
    }

    public double getSpeed() {
        return speed;
    }

    //Setters

    public void setHp(double hp) {
        this.hp.set(Math.max(0,hp));
    }

    public void setGravity(double gravity) {
        this.gravity = gravity;
    }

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

    public void setDx(double dx) {
        this.dx = dx;
    }

    public void setDy(double dy) {
        this.dy = dy;
    }

    public void setJumpPower(double jumpPower) {
        this.jumpPower = Math.max(0,jumpPower);
    }

    public void setSpeed(double speed) {
        this.speed = Math.max(0,speed);
    }

    public void setCanMoveUp(boolean canMoveUp){
        this.canMoveUp = canMoveUp;
    }

    public void setCanMoveDown(boolean canMoveDown){
        this.canMoveDown = canMoveDown;
    }

    public void setCanMoveLeft(boolean canMoveLeft){
        this.canMoveLeft = canMoveLeft;
    }

    public void setCanMoveRight(boolean canMoveRight){
        this.canMoveRight = canMoveRight;
    }

    public void setUnitView(ImageView unitView){
        this.unitView = unitView;
    }

    //Properties
    public DoubleProperty hpProperty() {
        return hp;
    }
}
