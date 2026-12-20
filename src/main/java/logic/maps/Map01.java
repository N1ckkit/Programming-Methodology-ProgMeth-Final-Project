package logic.maps;

import controller.GameController;
import javafx.beans.value.ChangeListener;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;

import logic.Glitch;
import logic.player.Player;
import logic.Portal;
import logic.Shop;
import logic.apps.*;
import logic.base.*;
import logic.interfaces.Interactable;

import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Represents a map 1 .
 * Handles map initialization, entities,
 * shop setup, and game loop control.
 */
public class Map01 {
    public ArrayList<Entity> entities = Entity.entities;
    public App[][] apps = App.apps;
    public CopyOnWriteArrayList<Interactable> interactable = Interactable.interactable;

    public Player player;
    public Portal portal;
    public Shop shop;
    public GameController controller;

    public Map01(StackPane root, GridPane screen, Player player, GameController controller){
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

        Item emptyHand = new Item("empty hand", "items/Empty_hand.png" ,0, 0);
        player.getItemsList().add(emptyHand);

        for (int i = 0 ; i <= 6 ; i++ ){
            Glitch g = new Glitch( -288 + i * 128, 270);
            g.makeImage(root);
        }

        OpenableApp d1 = new OpenableApp(screen, "My home","apps/Document.png", "Panel/File_dicrectory_panel.png", 8 , 6);

        Puzzle pz1 = new Puzzle(emptyHand, 15, root);
        d1.getPanel().addPuzzle(pz1);

        ChangeListener<Boolean> pz1Listener = (obs, old, newVal) -> {
            Glitch g2 = new Glitch(-70,40);
            Glitch g3 = new Glitch(70, 40);
            g2.makeImage(d1.getPanel().getGroup());
            g3.makeImage(d1.getPanel().getGroup());

        };
        pz1.solvedProperty().addListener(pz1Listener);

        OpenableApp np1 = new OpenableApp(screen, "Mail Pass", "apps/Notepad.png", "Panel/Lock_panel.png", 11, 6);
        Item key = new Item("key", "items/Key.png", 0, 0);
        Puzzle pz2 = new Puzzle(key, 0, root);

        ChangeListener<Boolean> pz2Listener = ((obs, oldVal, newVal) -> {

           controller.changePanel(root, np1, new Panel("password", "Panel/Notepad4_panel.png"));
           Item password = new Item("password", "items/Useful_file.png", 0, 0);
           password.makeImage(np1.getPanel().getGroup());

           Glitch g1 = new Glitch(-20, 0);
           Glitch g2 = new Glitch(20, 0);
           g1.makeImage(np1.getPanel().getGroup());
           g2.makeImage(np1.getPanel().getGroup());
        });
        pz2.solvedProperty().addListener(pz2Listener);
        np1.getPanel().addPuzzle(pz2);

        Glitch g1 = new Glitch(0, 40);
        g1.makeImage(np1.getPanel().getGroup());


        App obs1 = new App(screen, "Recycle Bin", "apps/Recycle_bin.png", 14, 6);
        App obs2 = new App(screen, "Document", "apps/Document.png", 2,0);
        App obs3 = new App(screen, "C0d3", "apps/Exe_file.png", 10, 0);
        App obs6 = new App(screen, "Pr0gr4m", "apps/Exe_file.png", 10, 3);
        App obs7 = new App(screen, "Prog meth", "apps/Exe_file.png", 0, 3);
        App obs8 = new App(screen, "Com prog", "apps/Exe_file.png", 1, 3);
        App obs9 = new App(screen, "homework", "apps/Image.png", 16,1);

        for (int i = 1 ; i<4 ; i++){
            App obs = new App(screen, "Project" + i+1, "apps/File.png", 2,i);
        }

        String[] obsName = {"Document", "Image", "Video", "App data", "user", "micro  wave"};
        for (int i = 0 ; i < 3 ; i++){
            for (int j = 0 ; j < 2 ; j++){
                App obs = new App(screen, obsName[i*2 + j], "apps/Document.png", i + 4, j + 2);

            }
        }

        for (int i = 1 ; i<4 ; i++) {
            App app = new App(screen, "Tool", "apps/Normal_app" + (i + 3) + ".png", 15 + i, 5);
        }

        String[] obsName2 = {"Moo", "Maa", "Kaa", "Kai"};
        for (int i = 0 ; i<4 ; i++) {
            App app = new App(screen, obsName2[i], "apps/File.png", 9, i);
        }



        OpenableApp myComputer = new OpenableApp(screen, "my computer", "apps/MyComputer.png", "Panel/Alert2_panel.png", 10, 1);
        OpenableApp notePad = new OpenableApp(screen, "to-do list", "apps/Notepad.png", "Panel/Notepad2_panel.png", 10, 2);




        Item spyGlass = new Item("Spy glass", "items/Spyglass.png", 480, 35);
        spyGlass.makeImage(root);



        OpenableApp image = new OpenableApp(screen, "screenshot(internet)", "apps/Image.png", "Panel/Alert_panel.png", 16,2);

        OpenableApp mail = new OpenableApp(screen, "mail box", "apps/Mail.png", "Panel/Mail_panel.png", 0 ,1);
        OpenableApp settings = new OpenableApp(screen,"Settings", "apps/Setting.png", "Panel/Settings_panel.png", 5, 1);
        OpenableApp internetExplorer = new OpenableApp(screen, "my browser", "apps/Internet_explorer.png", "Panel/Internet_explorer_panel3.png", 12, 2);

        Puzzle pz3 = new Puzzle(emptyHand, 0 , root);
        settings.getPanel().addPuzzle(pz3);

        ChangeListener<Boolean> pz3Listener = (obs, old, newVal) -> {
            controller.changePanel(root, settings, new Panel(settings.getName(), "Panel/Settings2_panel.png"));
            settings.getPanel().nextStage();
        };
        pz3.solvedProperty().addListener(pz3Listener);

        Glitch g2 = new Glitch(-544, -180);
        g2.makeImage(root);
        Glitch g3 = new Glitch(-544, -270);
        g3.makeImage(root);

        OpenableApp image2 = new OpenableApp(screen, "is it key", "apps/Image.png", "Panel/Image2_panel.png", 1 ,5);
        OpenableApp notepad2 = new OpenableApp(screen, "or this", "apps/Notepad.png", "Panel/Notepad3_panel.png", 1 ,6);
        OpenableApp notepad3 = new OpenableApp(screen, "not this one", "apps/Notepad.png", "Panel/Notepad_panel.png", 2 ,6);



    }



    public void initializeShop(StackPane root, GridPane screen){

        Item addApp = new Item("Hex tool", "items/App_add.png", 0, 0);
        Item MysteryFile = new Item("Sussy file", "items/Mystery_file.png", 0, 0);
        Item wifi = new Item("enable wi-fi", "items/Wifi_tools.png", 0, 270);
        Item brokenFile = new Item("Broken file", "items/Useful_file.png", 0, 0);
        Item tcpBox = new Item("tcp box", "items/Tcp_Box.png", -166, 60);

        Object[][] itemList = {
                {addApp, 5},
                {MysteryFile, 5},
                {wifi, 5},
                {brokenFile, 5},
                {tcpBox, 5}
                // row อื่นๆ ต่อได้เลย
        };

        shop = new Shop(itemList);



        shop.orderProperty().addListener((obs, oldVal, newVal) -> {
            switch (newVal.intValue()) {
                case 1 -> {
                    OpenableApp hexAnalyst = new OpenableApp(screen, "Hex toaster", "apps/Hex_analyst.png", "Panel/Hex_analyst_panel.png", 17,2);

                    Puzzle pz3 = new Puzzle(player.getItemsList().get(0), 10, root);
                    hexAnalyst.getPanel().addPuzzle(pz3);

                    ChangeListener<Boolean> pz3Listener = (innerObs, innerOld, innerNewVal) -> {
                        Panel panel = new Panel("fixed image", "Panel/Image1_panel.png");
                        Glitch g3 = new Glitch(-40, 40);
                        Glitch g4 = new Glitch(40, -40);

                        g3.makeImage(panel.getGroup());
                        g4.makeImage(panel.getGroup());

                        controller.removeEntity(root, controller.getOpenable(2, 16).getPanel());
                        controller.getOpenable(2, 16).changePanel(root, panel);

                        hexAnalyst.getPanel().nextStage();
                    };
                    pz3.solvedProperty().addListener(pz3Listener);



                }

                case 2 -> {
                    OpenableApp notePad = new OpenableApp(screen, "sussy file", "apps/Notepad.png", "Panel/Notepad2_panel.png", 5, 5);


                    Puzzle puzzle = new Puzzle(player.getItemsList().get(0), 15, root);
                    controller.getOpenable(2, 17).getPanel().addPuzzle(puzzle);

                    ChangeListener<Boolean> puzzleListener = (Obs, Old, New) -> {
                        controller.removeEntity(root,((OpenableApp) apps[5][5]).getPanel());
                        controller.removeEntity(screen, apps[5][5]);

                        ExecutableApp executableApp = new ExecutableApp(screen, "destroyer123","apps/Exe_file.png", 5, 5);

                        ChangeListener<Boolean> executeListener = (innerObs, innerOld, innerNewVal) -> {
                            controller.removeEntity(screen, apps[1][2]);
                            controller.removeEntity(screen, apps[2][2]);

                            Glitch g4 = new Glitch(-480, -135);
                            g4.makeImage(root);
                            Glitch g5 = new Glitch(-480, -225);
                            g5.makeImage(root);

                        };

                        executableApp.isOpenProperty().addListener(executeListener);

                        ((OpenableApp) apps[2][17]).getPanel().setStage(2);
                    };
                    puzzle.solvedProperty().addListener(puzzleListener);

                }

                case 3 -> {
                    player.getItemsList().remove(wifi);

                    ((Item) shop.getLists()[2][0]).makeImage(root);

                    Item config = new Item("config", "items/Config.png", 32 , -145);
                    config.makeImage(root);



                    Puzzle pz = new Puzzle(wifi, 5, root);
                    controller.getOpenable(1, 5).getPanel().addPuzzle(pz);

                    ChangeListener<Boolean> pz2Listener = (Obs,Old,New) -> {
                        Item note = new Item("note", "items/Useful_file.png", 0, 20);
                        note.makeImage(controller.getOpenable(2, 12).getPanel().getGroup());
                        Glitch g3 = new Glitch(80,-15);
                        Glitch g4 = new Glitch(-80, -15);
                        g3.makeImage(controller.getOpenable(2, 12).getPanel().getGroup());
                        g4.makeImage(controller.getOpenable(2, 12).getPanel().getGroup());
                        controller.getOpenable(2, 12).getPanel().nextStage();
                    };

                    ChangeListener<Boolean> pz1Listener = (Obs,Old,New) -> {
                        controller.changePanel(root, controller.getOpenable(2, 12), new Panel("search", "Panel/Internet_explorer_panel2.png"));
                        Puzzle pz2 = new Puzzle(player.getItemsList().get(0), 20, root);
                        controller.getOpenable(2, 12).getPanel().addPuzzle(pz2);
                        pz2.solvedProperty().addListener(pz2Listener);

                        controller.getOpenable(2, 12).getPanel().nextStage();
                    };

                    ChangeListener<Boolean> pzListener = (Obs, Old, New) -> {
                        controller.changePanel(root, controller.getOpenable(1, 5), new Panel("wifi", "Panel/Settings1_panel.png"));

                        Glitch g1 = new Glitch(0,25);
                        Glitch g2 = new Glitch(0,-25);
                        g1.makeImage(controller.getOpenable(1, 5).getPanel().getGroup());
                        g2.makeImage(controller.getOpenable(1, 5).getPanel().getGroup());

                        controller.changePanel(root, controller.getOpenable(2, 12), new Panel("wifi","Panel/Internet_explorer_panel.png"));

                        Puzzle pz1 = new Puzzle(player.getItemsList().get(0), 0, root );
                        controller.getOpenable(2, 12).getPanel().addPuzzle(pz1);
                        pz1.solvedProperty().addListener(pz1Listener);


                        controller.getOpenable(1, 5).getPanel().nextStage();
                    };
                    pz.solvedProperty().addListener(pzListener);


                }

                case 4 -> {
                    OpenableApp brokenFileApp = new OpenableApp(screen, "broken file", "apps/Notepad.png", "Panel/Alert_panel.png",5 ,6);

                    Item config = controller.findItem("config");

                    Puzzle pz = new Puzzle(player.getItemsList().getFirst(), 5, root);

                    ChangeListener<Boolean> pz4Listener = ((Obs, Old ,New) -> {
                        controller.removeEntity(screen, apps[6][1]);
                        controller.removeEntity(root, controller.getOpenable(6, 1));

                        OpenableApp notepad2 = new OpenableApp(screen, "key checked", "apps/New_file.png", "Panel/Notepad3_panel.png", 1 ,6);
                        Glitch g = new Glitch(0, 50);
                        g.makeImage(notepad2.getPanel().getGroup());

                        Item key = new Item("key", "items/Key.png", 0, 0);
                        key.makeImage(controller.getOpenable(6 ,5).getPanel().getGroup());

                        controller.getOpenable(6 ,5).getPanel().nextStage();
                    });

                    ChangeListener<Boolean> pz3Listener = ((Obs, Old ,New) -> {
                        controller.removeEntity(screen, apps[5][1]);
                        controller.removeEntity(root, controller.getOpenable(5, 1));

                        OpenableApp image2 = new OpenableApp(screen, "key checked", "apps/New_file.png", "Panel/Image2_panel.png", 1 ,5);

                        Puzzle pz4 = new Puzzle(player.getItemsList().getFirst(), 15, root);
                        pz4.solvedProperty().addListener(pz4Listener);
                        controller.getOpenable(6 ,5).getPanel().addPuzzle(pz4);

                        controller.getOpenable(6, 5).getPanel().nextStage();
                    });

                    ChangeListener<Boolean> pz2Listener = ((Obs, Old ,New) -> {
                        controller.removeEntity(screen, apps[6][2]);
                        controller.removeEntity(root, controller.getOpenable(6, 2).getPanel());

                        OpenableApp notepad3 = new OpenableApp(screen, "key checked", "apps/New_file.png", "Panel/Notepad_panel.png", 2 ,6);
                        Glitch g = new Glitch(0, 50);
                        g.makeImage(notepad3.getPanel().getGroup());

                        Puzzle pz3 = new Puzzle(player.getItemsList().getFirst(), 10, root);
                        pz3.solvedProperty().addListener(pz3Listener);
                        controller.getOpenable(6 ,5).getPanel().addPuzzle(pz3);

                        controller.getOpenable(6 ,5).getPanel().nextStage();
                    });

                    ChangeListener<Boolean> pz1Listener = ((Obs, Old, New) -> {
                        controller.changePanel(root, controller.getOpenable(6, 5), new Panel("confined", "Panel/Encrypter_panel.png"));

                        Glitch g = new Glitch(0, 70);
                        g.makeImage(controller.getOpenable(6, 5).getPanel().getGroup());

                        Puzzle pz2 = new Puzzle(player.getItemsList().getFirst(), 5, root);
                        pz2.solvedProperty().addListener(pz2Listener);
                        controller.getOpenable(6, 5).getPanel().addPuzzle(pz2);
                        controller.getOpenable(6, 5).getPanel().nextStage();
                    });

                    ChangeListener<Boolean> pzListener = ((Obs, Old, New) -> {
                        controller.removeEntity(screen, brokenFileApp);
                        controller.removeEntity(root, brokenFileApp.getPanel());

                        OpenableApp encrypter = new OpenableApp(screen, "3ncrypter", "apps/Data_printer.png", "Panel/Encrypter(broken).png", 5 ,6);

                        controller.getOpenable(2, 17).getPanel().nextStage();

                        Puzzle pz1 = new Puzzle(config, 0, root);
                        pz1.solvedProperty().addListener(pz1Listener);
                        encrypter.getPanel().addPuzzle(pz1);
                    });
                    pz.solvedProperty().addListener(pzListener);
                    controller.getOpenable(2, 17).getPanel().addPuzzle(pz);



                }

                case 5 -> {
                    player.getItemsList().remove(tcpBox);
                    tcpBox.makeImage(controller.getOpenable(1, 0).getPanel().getGroup());

                    Puzzle pz = new Puzzle(tcpBox, 0, root);
                    ChangeListener<Boolean> pzListener = ((Obs, Old, New) -> {
                        portal = new Portal(0, 0);
                        portal.makeImage(controller.getOpenable(1, 0).getPanel().getGroup());
                    });
                    pz.solvedProperty().addListener(pzListener);
                    controller.getOpenable(1, 0).getPanel().addPuzzle(pz);




                }
            }
        });
    }



}
