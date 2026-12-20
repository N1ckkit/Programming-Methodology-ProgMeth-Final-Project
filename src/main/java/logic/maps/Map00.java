package logic.maps;

import controller.GameController;
import javafx.animation.PauseTransition;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Duration;
import logic.*;
import logic.apps.ExecutableApp;
import logic.apps.OpenableApp;
import logic.base.*;
import logic.interfaces.Interactable;
import logic.player.Player;


import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;

import static application.Main.getSaveData;
import static application.Main.save;

/**
 * Represents a base map 0.
 * Handles map initialization, entities,
 * shop setup, and game loop control.
 */
public class Map00 {
    public ArrayList<Entity> entities = Entity.entities;
    public App[][] apps = App.apps;
    public CopyOnWriteArrayList<Interactable> interactable = Interactable.interactable;

    public Player player;
    public Shop shop;
    public GameController controller;

    public Map00(StackPane root, GridPane screen, Player player, GameController controller){
        this.controller = controller;
        this.player = player;

        controller.clearEntity(player);

        player.setY(270);
        player.setX(-512);

        initializeMap(root, screen);
        initializeShop(root, screen);

        controller.startLoop(player);

    }

    public void initializeMap(StackPane root, GridPane screen) {
        Item hand = new Item("empty hand", "items/Empty_hand.png", 0, 0);
        player.getItemsList().add(hand);

        for (int i = 0 ; i < 7 ; i++) {
            App floor = new App(screen, "floor", "apps/Floor.png", 2 + i , 5);
        }
        for (int i = 0 ; i < 5 ; i++) {
            if (i != 3) {
                App floor = new App(screen, "floor", "apps/Floor.png", 13 + i, 4);
            } else {
                App floor = new App(screen, "not floor", "apps/Floor.png", 13 + i, 4);
            }
        }
        for (int i = 0 ; i < 5 ; i++) {
            App floor = new App(screen, "floor", "apps/Floor.png", 2 + i , 2);
        }
        for (int i = 0 ; i < 3 ; i++) {
            App floor = new App(screen, "floor", "apps/Floor.png", 15 + i , 2);
        }
        App floor = new App(screen, "floor", "apps/Floor.png", 11,7);


        OpenableApp firstApp = new OpenableApp(screen, "open me!!", "apps/Normal_app4.png", "Panel/Tutorial_panel.png", 11, 6);

        App app = new App(screen, "app", "apps/Normal_app3.png", 3, 4);
        OpenableApp openable = new OpenableApp(screen, "openable", "apps/MyComputer.png", "Panel/My_computer_panel.png", 5, 4);
        ExecutableApp execute = new ExecutableApp(screen, "execute", "apps/Exe_file.png", 7, 4);

        ChangeListener<Boolean> executeListener = ((obs, oldVal, newVal) -> {
            if (newVal == true) {
                Glitch g = new Glitch(Math.random() * 64 - 32, Math.random() * 90 - 90);
                g.makeImage(root);

                PauseTransition pause = new PauseTransition(Duration.seconds(0.5));
                pause.setOnFinished(e -> {
                    execute.setIsOpen(false);
                });
                pause.play();

            }
        });
        execute.isOpenProperty().addListener(executeListener);

        Glitch g1 = new Glitch(224, 185);
        g1.makeImage(root);

        Item item = new Item("tutorial", "items/Encrypter.png", 352, 185);
        item.makeImage(root);

        OpenableApp terminal = new OpenableApp(screen, "puzzle1", "apps/Terminal.png", "Panel/Terminal_panel.png", 14, 3);
        Puzzle pz = new Puzzle(hand, 0, root);
        ChangeListener<Boolean> pzListener = ((obs, oldVal, newVal) -> {
            Glitch g2 = new Glitch(-50, 30);
            Glitch g3 = new Glitch(50, 30);

            g2.makeImage(terminal.getPanel().getGroup());
            g3.makeImage(terminal.getPanel().getGroup());
        });
        pz.solvedProperty().addListener(pzListener);
        terminal.getPanel().addPuzzle(pz);

        OpenableApp file = new OpenableApp(screen, "puzzle2", "apps/Notepad.png", "Panel/Notepad3_panel.png", 16, 3);
        Puzzle pz1 = new Puzzle(hand, 15, root);
        ChangeListener<Boolean> pz1Listener = ((obs, oldVal, newVal) -> {
            controller.removeEntity(screen, file);
            controller.removeEntity(root, file.getPanel());

            OpenableApp image = new OpenableApp(screen, "puzzle2", "apps/Image.png", "Panel/Image3_panel.png", 16, 3);
        });
        pz1.solvedProperty().addListener(pz1Listener);
        file.getPanel().addPuzzle(pz1);

        OpenableApp notepad = new OpenableApp(screen, "puzzle3", "apps/Notepad.png", "Panel/Notepad_panel.png", 17, 1);
        Puzzle pz3 = new Puzzle(hand, 15, root);
        ChangeListener<Boolean> pz3Listener = ((obs, oldVal, newVal) -> {
            controller.changePanel(root, notepad,  new Panel("new panel", "Panel/Notepad3_panel.png"));
            notepad.getPanel().nextStage();
        });
        pz3.solvedProperty().addListener(pz3Listener);
        notepad.getPanel().addPuzzle(pz3);

        Puzzle pz4 = new Puzzle(hand, 15, root);
        ChangeListener<Boolean> pz4Listener = ((obs, oldVal, newVal) -> {
            Glitch g4 = new Glitch(0, 0);
            g4.makeImage(notepad.getPanel().getGroup());


        });
        pz4.solvedProperty().addListener(pz4Listener);
        notepad.getPanel().addPuzzle(pz4);


    }


    public void initializeShop(StackPane root, GridPane screen) {
        Item addApp = new Item("I'm app", "items/App_add.png", 0, 0);
        Item item = new Item("I'm item", "items/Config.png", -416, -225);
        Item portal = new Item("portal", "items/Portal.png", 0, 0);
        Item glitch = new Item("free money", "icon/Glitch_icon.png", 0, 0);


        Object[][] itemList = {
                {addApp, 0},
                {item, 1},
                {portal, 2},
                {glitch, 99},

                // row อื่นๆ ต่อได้เลย
        };

        shop = new Shop(itemList);
        shop.orderProperty().addListener((obs, oldVal, newVal) -> {
            switch (newVal.intValue()) {
                case 1 -> {
                    App app = new App(screen, "just app", "apps/Normal_app1.png", 5, 1);
                } case 2 -> {
                    item.makeImage(root);
                } case 3 -> {
                    Portal pt = new Portal(480, 225);
                    pt.makeImage(root);

                    ChangeListener<Boolean> ptListener = ((innerObs, innerOldVal, innerNewVal) -> {

                        StackPane pane = null;
                        try {
                            controller.stopLoop(player);

                            getSaveData().level++;
                            getSaveData().maxLevel = Math.max(getSaveData().level, getSaveData().maxLevel);
                            save();

                            pane = FXMLLoader.load(getClass().getResource("/fxml/Map.fxml"));
                            Stage stage = (Stage) root.getScene().getWindow();
                            stage.getScene().setRoot(pane);

                            pane.requestFocus();


                        } catch (IOException ex) {
                            throw new RuntimeException(ex);
                        }


                    });
                    pt.interactProperty().addListener(ptListener);

                } case 4 -> {
                    player.setGlitch(0);
                }
            }

            });
    }
}
