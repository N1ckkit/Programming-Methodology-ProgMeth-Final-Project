package logic;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.effect.InnerShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import logic.base.Entity;
import logic.base.Unit;
import logic.interfaces.Interactable;
import logic.player.Player;
import logic.player.PlayerAction;

import java.io.IOException;

import static application.Main.addSoundEffect;
import static application.Main.getSaveData;

/**
 * Create an exit in each maps to clear map, go to next map and next scene.
 */
public class Portal extends Entity implements Interactable {
    /**
     *Represents interact between player and portal.
     */
    private BooleanProperty isInteract;
    private double x;
    private double y;

    /**
     * Creates a portal at the specified coordinates without adding in map.
     *
     * @param x the x-coordinate of the portal
     * @param y the y-coordinate of the portal
     */
    public Portal(double x, double y) {
        super("Portal", "Portal.gif");
        isInteract = new SimpleBooleanProperty(false);
        setX(x);
        setY(y);
    }

    /**
     *
     * @param root the pane that contains the entity
     */
    @Override
    public void makeImage(Pane root) {
        ImageView portalView = new ImageView(new Image("Portal.gif", 75, 100, true, false));

        setHitbox(new Rectangle(75, 100));
        //hitbox.setStroke(Color.CYAN);
        hitbox.setFill(Color.TRANSPARENT);

        group.getChildren().addAll(portalView, hitbox);
        root.getChildren().add(group);

        group.setMaxWidth(75);
        group.setMaxHeight(100);

        StackPane.setAlignment(hitbox, Pos.CENTER);
        StackPane.setAlignment(portalView, Pos.CENTER);

        group.setTranslateX(x);
        group.setTranslateY(y);

        Entity.entities.add(this);
        Interactable.interactable.add(this);

        addSoundEffect("/sound/Portal.wav");
    }


    @Override
    public void checkCollision(Unit unit) {
        if (unit instanceof Player && intersect(unit.getHitbox())) {
                ((Player) unit).setAction(PlayerAction.INTERACTABLE);
            }

    }

    @Override
    public void interact(Pane root, Player player) {
        if (player.isInteract() && group.isVisible() && !isInteract.get()) {
            setInteract(true);
            addSoundEffect("/sound/Portal.wav");
            if (getSaveData().level == 1) {
                StackPane newRoot = new StackPane();

                Image img = new Image("backgrouds/Background_win.png");
                BackgroundImage bgImage = new BackgroundImage(
                        img,
                        BackgroundRepeat.NO_REPEAT,
                        BackgroundRepeat.NO_REPEAT,
                        BackgroundPosition.CENTER,
                        new BackgroundSize(1280, 720, true, true, true, false)
                );
                newRoot.setBackground(new Background(bgImage));

                Text returnBackText = new Text("return to main menu");
                Font gameFont = Font.loadFont(getClass().getResourceAsStream("/fonts/Silkscreen-Regular.ttf"), 20);
                returnBackText.setFont(gameFont);
                ImageView returnBackBtn = new ImageView(new Image("/buttons/Medium_Button.png", 300, 200, true, false));
                StackPane returnBack = new StackPane(returnBackBtn, returnBackText);


                InnerShadow inner = new InnerShadow();
                inner.setColor(Color.LIGHTGRAY);
                inner.setRadius(20);


                returnBack.setOnMouseEntered(e -> {
                    returnBack.setEffect(inner);
                });
                returnBack.setOnMouseExited(e -> {
                    returnBack.setEffect(null);
                });
                newRoot.getChildren().add(returnBack);

                returnBack.setOnMouseClicked(e -> {
                    try {
                        StackPane pane = FXMLLoader.load(getClass().getResource("/fxml/MainMenu.fxml"));
                        Stage stage = (Stage) root.getScene().getWindow();
                        stage.getScene().setRoot(pane);
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    }
                });

                root.getChildren().setAll(newRoot);

            }



        }
    }



    //Getter
    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public boolean getInteract() {
        return isInteract.get();
    }

    //Setters
    public void setInteract(boolean interact) {
        this.isInteract.set(interact);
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

    //Property
    public BooleanProperty interactProperty() {
        return isInteract;
    }


}
