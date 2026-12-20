package logic.apps;


import javafx.animation.PauseTransition;
import javafx.scene.effect.InnerShadow;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import logic.player.Player;
import logic.player.PlayerAction;
import logic.base.App;
import logic.base.Panel;
import logic.base.Unit;
import logic.interfaces.Interactable;



import static application.Main.addSoundEffect;

/**
 * Represents an application that can be opened
 * and interacted with by the player.
 */
public class OpenableApp extends App implements Interactable {

    /**
     * The panel that contain in this app.
     */
    protected Panel panel;

    /**
     * Indicates whether the panel image has been created.
     */
    protected boolean isMakeImage;

    /**
     * Indicates whether the player is intersecting with the app.
     */
    protected boolean isIntersect;

    /**
     * Creates an openable app with an associated panel.
     *
     * @param root the pane containing the app
     * @param name the name of the app
     * @param appearance the appearance path of the app
     * @param panelAppearance the appearance path of the panel
     * @param col the column position of the app
     * @param row the row position of the app
     */
    public OpenableApp(Pane root, String name, String appearance,
                       String panelAppearance, int col, int row) {

        super(root, name, appearance, col, row);

        panel = new Panel(name, panelAppearance);
    }

    /**
     * Shows or removes the highlight effect of the app.
     *
     * @param hasEffect true to show the effect, false to remove it
     */
    public void showEffect(boolean hasEffect){
        InnerShadow inner = new InnerShadow();

        inner.setColor(Color.LIGHTGRAY);
        inner.setRadius(20);

        if (hasEffect){
            group.setEffect(inner);
        } else {
            group.setEffect(null);
        }
    }

    /**
     * Change the panel of this app and
     * setup all value in panel to be same as older panel.
     * But did not remove from entity array.
     *
     * @param root pane that contain panel.
     * @param newPanel panel want to be changed to.
     */
    public void changePanel(StackPane root, Panel newPanel){
        if (isMakeImage){
            newPanel.makeImage(root);
            root.getChildren().remove(newPanel.getGroup());
            root.getChildren().remove(panel.getGroup());

            newPanel.setPuzzles(panel.getPuzzles());
            newPanel.setStage(panel.getStage());
            newPanel.setX(panel.getX());
            newPanel.setY(panel.getY());
            newPanel.setVisibleAll(newPanel.getGroup(), panel.isVisible());

            setPanel(newPanel);

            root.getChildren().add(panel.getGroup());
        } else  {
            setPanel(newPanel);
        }


    }


    @Override
    public void checkCollision(Unit unit) {
        if (unit instanceof Player) {
            if (!panel.isVisible() && unit.intersect(hitbox)) {
                showEffect(true);
                ((Player) unit).setAction(PlayerAction.INTERACTABLE);
            } else {
                showEffect(false);
            }

        }
    }

    @Override
    public void makeImage(Pane screen) {
        super.makeImage(screen);
        hitbox.setStroke(Color.WHITE);

        Interactable.interactable.add(this);
    }

    /**
     * Handles interaction between the player and openable app.
     * When interacted with, it will create a panel in the map.
     *
     * @param root the main container of the scene
     * @param player the player interacting with the item
     */
    @Override
    public void interact(Pane root, Player player) {
        if (player.isInteract()){
            PauseTransition pause = new PauseTransition(Duration.seconds(0.5));
           if (!panel.isVisible()) {
               addSoundEffect("/sound/app_open.wav");
           }


            if (isMakeImage){
                panel.getGroup().setVisible(true);
                panel.setVisibleAll(panel.getGroup(), true);
            } else {
                panel.makeImage(root);
                isMakeImage = true;
            }
        }
    }

    //Getters
    public boolean isIntersect() {
        return isIntersect;
    }

    public boolean isMakeImage() {
        return isMakeImage;
    }

    public Panel getPanel(){
        return panel;
    }

    //Setters
    public void setIntersect(boolean intersect) {
        isIntersect = intersect;
    }

    public void setMakeImage(boolean makeImage) {
        isMakeImage = makeImage;
    }

    public void setPanel(Panel panel) {
        this.panel = panel;
    }


}

