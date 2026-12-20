package logic.base;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.effect.InnerShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;

/**
 * Represents an application entity placed on the map grid.
 */
public class App extends Entity {

    /**
     * The column position of the app.
     */
    protected int col;

    /**
     * The row position of the app.
     */
    protected int row;

    /**
     * Stores all apps in the Array for usage.
     */
    public static App[][] apps = new App[8][20];

    /**
     * Creates an app entity and places it on the map.
     *
     * @param root the pane containing the app
     * @param name the name of the app
     * @param appearance the appearance path of the app
     * @param col the column position of the app
     * @param row the row position of the app
     */
    public App(Pane root, String name, String appearance, int col, int row) {
        super(name, appearance);
        setCol(col);
        setRow(row);
        makeImage(root);
    }

    /**
     * Creates image icon and hitbox of this app.
     *  and setup all values
     * @param root the pane that contains the entity that can be gridPane or StackPane.
     */
    @Override
    public void makeImage(Pane root) {
        ImageView appView = new ImageView();

        //initialize value
        Text appName = new Text(getName());
        appName.setWrappingWidth(64);
        appName.setTextAlignment(TextAlignment.CENTER);
        appName.setFont(Font.loadFont(getClass().getResourceAsStream("/fonts/Silkscreen-Regular.ttf"),10));

        Font.font("Silkscreen", 10);
        Image appearance = new Image(super.getAppearance(),50,50,true,false);
        setHitbox(new Rectangle(62,62));


        appView.setImage(appearance);

        hitbox.setFill(Color.TRANSPARENT);
        //hitbox.setStroke(Color.RED);

        group.setMaxWidth(62);
        group.setMaxHeight(90);

        group.getChildren().addAll(appView, hitbox, appName);
        StackPane.setAlignment(hitbox, Pos.CENTER);
        StackPane.setAlignment(appView, Pos.CENTER);
        StackPane.setAlignment(appName, Pos.BOTTOM_CENTER);

        if (root instanceof GridPane){
            GridPane screen = (GridPane) root;
            add(screen);
        } else {
            root.getChildren().add(group);
            group.setTranslateX(64*col-736);
            group.setTranslateY((90*row)-495);
        }

        entities.add(this);
        apps[row][col] = this;
    }

    /**
    * Add app to the grid map with
    * this app's column and app's row.
    * @param screen Grid pane to add this app.
     */
    public void add(GridPane screen) {
        screen.add(group,col,row);
    }

    @Override
    public void checkCollision(Unit unit){
        Bounds u = unit.getHitbox().localToScene(unit.getHitbox().getBoundsInLocal());

        //create future bound
        Bounds swept = createSweptBounds(u, unit.getDx(), unit.getDy());
        Bounds b = hitbox.localToScene(hitbox.getBoundsInLocal());

        if (!swept.intersects(b)) return;

        double overlapLeft = b.getMaxX() - swept.getMinX();
        double overlapRight = swept.getMaxX() - b.getMinX();
        double overlapTop = b.getMaxY() - u.getMinY();
        double overlapBottom = u.getMaxY() - b.getMinY();

        double minOverlap = Math.min(Math.min(overlapLeft, overlapRight), Math.min(overlapTop, overlapBottom));

        unit.andCanMoveUp((minOverlap != overlapTop));
        unit.andCanMoveDown(minOverlap != overlapBottom);
        unit.andCanMoveLeft(minOverlap != overlapLeft);
        unit.andCanMoveRight(minOverlap != overlapRight);

    }


    //Getters
    public int getCol() {
        return col;
    }

    public int getRow() {
        return row;
    }

    //Setters
    public void setCol(int col) {
        this.col = Math.min(19, Math.max(0, col));
    }

    public void setRow(int row) {
        this.row = Math.min(7, Math.max(0, row));;
    }


}
