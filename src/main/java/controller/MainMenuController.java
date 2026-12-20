package controller;


import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.effect.InnerShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.*;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.util.ArrayList;

import static application.Main.*;

/**
 * Controls the main menu UI
 * and handles menu interactions.
 */
public class MainMenuController {

    @FXML StackPane mainRoot;

    @FXML VBox menu;

    /**
     * Array that contain button, use for setup interaction and effect.
     */
    private ArrayList<StackPane> nodes = new ArrayList<>();
    private final Font GAME_FONT = Font.loadFont(getClass().getResourceAsStream("/fonts/Silkscreen-Regular.ttf"), 15);

    /**
     * Animation of title.
     */
    private Timeline floatAnimation;

    /**
     * Creates new game button, load save button and exit button.
     * Setup animation and button interaction.
     */
    public void initialize() throws IOException, ClassNotFoundException {
        Image img = new Image("/backgrouds/Background_menu.png");
         addMusic("/sound/Main_title.m4a");

        BackgroundImage bg = new BackgroundImage(
                img,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(
                        BackgroundSize.AUTO, BackgroundSize.AUTO,
                        false, false, true, true
                )
        );


        mainRoot.setBackground(new Background(bg));
        mainRoot.addEventHandler(KeyEvent.KEY_PRESSED, e -> {
            switch (e.getCode()) {
                case F11:
                    Stage stage = (Stage) mainRoot.getScene().getWindow();
                    stage.setFullScreen(!stage.isFullScreen());
            }
        });

        DropShadow shadow = new DropShadow();
        shadow.setRadius(10);

        Glow glow = new Glow(0.1);
        glow.setInput(shadow);


        Text title = new Text("[Untitled]'s Adventure");
        title.setFont(Font.loadFont(getClass().getResourceAsStream("/fonts/Silkscreen-Regular.ttf"), 35));
        setUpFloating(title);
        title.setEffect(glow);
        title.setFill(Paint.valueOf("#CCE2E3"));

        mainRoot.getChildren().add(title);

        Text newGameText = new Text("New Game");
        newGameText.setFont(GAME_FONT);
        ImageView newGameBtn = new ImageView(new Image("buttons/Medium_Button_MainMenu.png", 200, 100, true, false));
        StackPane newGame = new StackPane(newGameBtn, newGameText);
        newGame.setMaxWidth(newGameBtn.getFitWidth());
        newGame.setMaxHeight(newGameBtn.getFitHeight());
        nodes.add(newGame);

        Text loadSaveText = new Text("Load Save");
        loadSaveText.setFont(GAME_FONT);
        ImageView loadSaveBtn = new ImageView(new Image("buttons/Medium_Button_MainMenu.png", 200, 100, true, false));
        StackPane loadSave = new StackPane(loadSaveBtn, loadSaveText);
        loadSave.setMaxWidth(newGameBtn.getFitWidth());
        loadSave.setMaxHeight(newGameBtn.getFitHeight());
        if (getSaveData().level != -1) {
            nodes.add(loadSave);
        }

        Text settingText = new Text("Settings");
        settingText.setFont(GAME_FONT);
        ImageView settingBtn = new ImageView(new Image("buttons/Medium_Button_MainMenu.png", 200, 100, true, false));
        StackPane setting = new StackPane(settingBtn, settingText);
        setting.setMaxWidth(newGameBtn.getFitWidth());
        setting.setMaxHeight(newGameBtn.getFitHeight());
        //nodes.add(setting);

        Text exitGameText = new Text("Exit Game");
        exitGameText.setFont(GAME_FONT);
        ImageView exitGameBtn = new ImageView(new Image("buttons/Medium_Button_MainMenu.png", 200, 100, true, false));
        StackPane exitGame = new StackPane(exitGameBtn, exitGameText);
        exitGame.setMaxWidth(newGameBtn.getFitWidth());
        exitGame.setMaxHeight(newGameBtn.getFitHeight());
        nodes.add(exitGame);


        InnerShadow inner = new InnerShadow();
        inner.setColor(Color.LIGHTGRAY);
        inner.setRadius(20);

        for (StackPane node : nodes) {
            node.setOnMouseEntered(e -> {
                node.setEffect(inner);
            });

            node.setOnMouseExited(e -> {
                node.setEffect(null);
            });
            menu.getChildren().add(node);
        }

        newGame.setOnMouseClicked(e -> {
            StackPane pane = null;
            try {
                addSoundEffect("/sound/button.wav");
                getSaveData().level = 0;
                save();
                pane = FXMLLoader.load(getClass().getResource("/fxml/Map.fxml"));
                Stage stage = (Stage) mainRoot.getScene().getWindow();
                stage.getScene().setRoot(pane);
                pane.requestFocus();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });

        loadSave.setOnMouseClicked(e -> {
            StackPane pane = null;
            try {
                pane = FXMLLoader.load(getClass().getResource("/fxml/LoadSaveMenu.fxml"));
                addSoundEffect("/sound/button.wav");
                Stage stage = (Stage) mainRoot.getScene().getWindow();
                stage.getScene().setRoot(pane);
                pane.requestFocus();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });

        setting.setOnMouseClicked(e -> {

        });

        exitGame.setOnMouseClicked(e -> {
            addSoundEffect("/sound/button.wav");
            System.exit(0);
        });


    }

    /**
     * Creates a floating animation effect for the title text.
     *
     * @param title the title text to animate
     */
    public void setUpFloating(Text title){
        floatAnimation = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(title.translateYProperty(), -250)
                ),
                new KeyFrame(Duration.seconds(1),
                        new KeyValue(title.translateYProperty(), -200,
                                Interpolator.EASE_BOTH)
                )
        );

        floatAnimation.setAutoReverse(true);
        floatAnimation.setCycleCount(Timeline.INDEFINITE);
        floatAnimation.play();
    }


}
