package logic.apps;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.scene.layout.Pane;
import logic.player.Player;
import logic.interfaces.Interactable;

import static application.Main.addSoundEffect;

/**
 * Represents an executable application
 * that can not be opened but can interact with.
 */
public class ExecutableApp extends OpenableApp implements Interactable {

    /**
     * Indicates whether the application is currently open.
     */
    private BooleanProperty isOpen;

    /**
     * Indicates whether the player is intersecting with the app.
     */
    protected boolean isIntersect;

    /**
     * Creates an executable application.
     *
     * @param root the pane containing the app
     * @param name the name of the app
     * @param appearance the appearance path of the app
     * @param col the column position of the app
     * @param row the row position of the app
     */
    public ExecutableApp(Pane root, String name, String appearance, int col, int row) {
        super(root, name, appearance, null, col, row);
        isOpen = new SimpleBooleanProperty(false);
        isIntersect = false;

    }

    /**
     * Handles interaction between the player and executable app.
     * When interacted with, the behavior depends on
     * the change event of the isInteract property.
     *
     * @param root the main container of the scene
     * @param player the player interacting with the item
     */
    @Override
    public void interact(Pane root, Player player) {
        if (!isOpen() && player.isInteract()){
            addSoundEffect("/sound/destory.wav");
            setIsOpen(true);
        }
    }


    //Getters
    public boolean isOpen(){
        return isOpen.get();
    }

    //Setters
    public void setIsOpen(boolean isOpen){
        this.isOpen.set(isOpen);
    }

    //Property
    public BooleanProperty isOpenProperty() {
        return isOpen;
    }
}






