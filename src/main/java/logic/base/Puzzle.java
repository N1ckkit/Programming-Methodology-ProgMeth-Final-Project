package logic.base;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.util.Duration;
import logic.player.PlayerAction;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.input.KeyEvent;
import logic.player.Player;


import java.util.Random;

import static application.Main.addSoundEffect;


/**
 * Represents a puzzle minigame that the player
 * must solve to unlock an item.
 */
public class Puzzle {

    /**
     * The item unlocked after solving the puzzle.
     */
    private Item itemToUnlock;

    /**
     * The difficulty level of the puzzle.
     */
    private int difficulty;

    /**
     * Indicates whether the puzzle contains steps.
     */
    private boolean hesStep;

    /**
     * Indicates whether the puzzle has been solved.
     */
    private BooleanProperty solved;

    /**
     * The key/action currently pressed by the player.
     */
    private PlayerAction pressed;

    /**
     * The number of successful action passed.
     */
    private int passed = 0;

    /**
     * Indicates whether the puzzle is currently active.
     */
    private boolean isSolving;

    /**
     * The randomly selected action for the puzzle.
     */
    private PlayerAction random;

    /**
     * Prevents repeated key input while holding a key.
     */
    private boolean keyHeld = false;

    /**
     * Creates a puzzle and registers keyboard event handlers.
     *
     * @param itemToUnlock the item unlocked after solving
     * @param difficulty the difficulty level of the puzzle
     * @param root the node receiving keyboard input events
     */
    public Puzzle(Item itemToUnlock, int difficulty, Node root) {

        setItemToUnlock(itemToUnlock);
        setDifficulty(difficulty);

        hesStep = difficulty != 0;

        solved = new SimpleBooleanProperty(false);
        isSolving = false;

        root.addEventHandler(KeyEvent.KEY_PRESSED, handler);
        root.addEventHandler(KeyEvent.KEY_RELEASED, releaseHandler);
    }


    /**
     * Check if player has the correct item to solved puzzle ,then activate to solved action.
     *
     * @param player who solved this puzzle
     * @param root that contain player
     */
    public void solve(Node root, Player player) {

        if (solved.get()) return;
        if (isSolving) solveEvent(root, player);

        for (Item item : player.getItemsList()){
            if (item.getName() == itemToUnlock.getName() && !isSolving){
                if (hesStep) {
                    player.setAction(PlayerAction.INTERACTABLE);
                    if (player.isInteract()) {
                        solveEvent(root, player);
                        passed = 0;
                        isSolving = true;
                    }
                } else {
                    player.setAction(PlayerAction.INTERACTABLE);
                    if (player.isInteract()) {
                        success(player);
                        player.setAction(PlayerAction.SUCCESS);
                        isSolving = true;
                    }
                }
            }
        }
    }

    /**
     *  EventHandler for this puzzle, it will remove after solved this puzzle.
     *  Setup keyboard interaction
     */
    EventHandler<KeyEvent> handler = e -> {
        if (keyHeld) return;

        switch (e.getCode()) {
            case UP -> {
                keyHeld = true;
                pressed = PlayerAction.ARROW_UP;
            }
            case DOWN -> {
                keyHeld = true;
                pressed = PlayerAction.ARROW_DOWN;
            }
            case LEFT -> {
                keyHeld = true;
                pressed = PlayerAction.ARROW_LEFT;
            }
            case RIGHT -> {
                keyHeld = true;
                pressed = PlayerAction.ARROW_RIGHT;
            }
        }
    };

    /**
     *  EventHandler for this puzzle, it will remove after solved this puzzle.
     *  Setup keyboard interaction
     */
    EventHandler<KeyEvent> releaseHandler = e -> {
        switch (e.getCode()) {
            case UP, DOWN, LEFT, RIGHT -> {
                keyHeld = false;
                pressed = PlayerAction.NULL;
            }
        }
    };

    /**
     * Make player solved puzzle by showing random action.
     * If player did not solve and leave before success it will reset passed to 0.
     *
     * @param player who solved this puzzle
     * @param root that contain player
     */
    public void solveEvent(Node root, Player player){

        if (passed != difficulty){

            if (random == null) {
                randomAction();
            }
            player.setAction(random);

            if (random == pressed && keyHeld) {
                passed++;
                //addSoundEffect("/sound/arrow.wav");
                random = null;
            }
        }
        if (passed == difficulty){
            success(player);
            player.setAction(PlayerAction.SUCCESS);
            root.removeEventHandler(KeyEvent.KEY_PRESSED, handler);
            root.removeEventHandler(KeyEvent.KEY_RELEASED, releaseHandler);
        }
    }

    /**
     * Generates a random player action
     * that is different from the previous one.
     */
    public void randomAction() {
        PlayerAction[] values = {PlayerAction.ARROW_DOWN, PlayerAction.ARROW_UP, PlayerAction.ARROW_LEFT, PlayerAction.ARROW_RIGHT};
        PlayerAction nextRandom;
        do {
            nextRandom = values[new Random().nextInt(values.length)];
        } while (nextRandom == random);
        random = nextRandom;

    }

    /**
     * Plays the success animation and change to next
     * the puzzle progress.
     * Did not use in the game currently.
     *
     * @param player the player who failed the puzzle
     */
    public void failed(Player player){
        Timeline success = new Timeline(
                new KeyFrame(Duration.millis(16), e -> {
                    player.setAction(PlayerAction.FAIL);
                })
        );
        success.setCycleCount((int)(1000 / 16));
        success.setOnFinished(e -> {
            player.clearAction();
            passed = 0;
        });
        success.play();
    }

    /**
     * Plays the success animation and change to next
     * the puzzle progress.
     *
     * @param player the player who success the puzzle
     */
    public void success(Player player){


        Timeline success = new Timeline(
                new KeyFrame(Duration.millis(16), e -> {
                    player.setAction(PlayerAction.SUCCESS);
                })
        );
        success.setCycleCount((int)(1000 / 16));
        success.setOnFinished(e -> {
            player.clearAction();
            if (!solved.get()) {
                addSoundEffect("/sound/success.wav");
            }
            setSolved(true);

        });
        success.play();


    }

    //Getters
    public boolean hesStep() {
        return hesStep;
    }

    public boolean isSolved() {
        return solved.get();
    }

    public double getDifficulty() {
        return difficulty;
    }

    public Item getItemToUnlock() {
        return itemToUnlock;
    }

    public PlayerAction getPressed() {
        return pressed;
    }

    public boolean isSolving() {
        return isSolving;
    }

    //Setters
    public void setHesStep(boolean hesStep) {
        this.hesStep = hesStep;
    }

    public void setSolved(boolean solved) {
        this.solved.set(solved);
    }

    public void setDifficulty(int difficulty) {
        this.difficulty = Math.max(0, difficulty);
    }

    public void setPressed(PlayerAction pressed) {
        this.pressed = pressed;
    }

    public void setItemToUnlock(Item itemToUnlock) {
        this.itemToUnlock = itemToUnlock;
    }

    public void setSolving(boolean solving) {
        isSolving = solving;
    }

    //Property
    public BooleanProperty solvedProperty() {
        return solved;
    }
}
