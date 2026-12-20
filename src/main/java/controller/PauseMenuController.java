package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.effect.InnerShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;

import static application.Main.addMusic;
import static application.Main.addSoundEffect;

/**
 * Controls the pause menu UI
 * and handles pause menu interactions.
 */
public class PauseMenuController {
    @FXML
    private StackPane root;

    @FXML
    private VBox tab;


    /**
     * Stores all pause menu buttons.
     */
    private ArrayList<StackPane> Buttons = new ArrayList<>();
    private final Font GAME_FONT = Font.loadFont(getClass().getResourceAsStream("/fonts/Silkscreen-Regular.ttf"), 18);

    /**
     * Create resume button, restart button and return back button
     */
    public void initialize() {
        root.setViewOrder(-11);

        root.setBackground(new Background(new BackgroundFill(
                new Color(0, 0, 0, 0.2),
                CornerRadii.EMPTY,
                Insets.EMPTY
        )));


        Text resumeText = new Text("resume game");
        resumeText.setFont(GAME_FONT);
        ImageView resumeBtn = new ImageView(new Image("/buttons/Medium_Button.png", 300, 200, true, false));
        StackPane resume = new StackPane(resumeBtn, resumeText);
        resume.setMaxWidth(resumeBtn.getFitWidth());
        resume.setMaxHeight(resumeBtn.getFitHeight());
        Buttons.add(resume);


        Text restartText = new Text("restart game");
        restartText.setFont(GAME_FONT);
        ImageView restartBtn = new ImageView(new Image("/buttons/Medium_Button.png", 300, 200, true, false));
        StackPane restart = new StackPane(restartBtn, restartText);
        Buttons.add(restart);

//        Text settingText = new Text("settings");
//        settingText.setFont(gameFont);
//        ImageView settingBtn = new ImageView(new Image("/buttons/Medium_Button.png", 300, 200, true, false));
//        StackPane setting = new StackPane(settingBtn, settingText);
//        Buttons.add(setting);

        Text returnBackText = new Text("return to main menu");
        returnBackText.setFont(GAME_FONT);
        ImageView returnBackBtn = new ImageView(new Image("/buttons/Medium_Button.png", 300, 200, true, false));
        StackPane returnBack = new StackPane(returnBackBtn, returnBackText);
        Buttons.add(returnBack);


        InnerShadow inner = new InnerShadow();
        inner.setColor(Color.LIGHTGRAY);
        inner.setRadius(20);

        for (StackPane btn : Buttons) {
            btn.setOnMouseEntered(e -> {
                btn.setEffect(inner);
            });

            btn.setOnMouseExited(e -> {
                btn.setEffect(null);
            });
            tab.getChildren().add(btn);
        }

        resume.setOnMouseClicked(e -> {
            addSoundEffect("/sound/button.wav");
            ((Pane) root.getParent()).getChildren().remove(root);
            MapController.gameLoop.start();
            MapController.player.getTimer().start();
        });

        restart.setOnMouseClicked(e -> {
            addSoundEffect("/sound/button.wav");
            StackPane pane = null;
            try {
                pane = FXMLLoader.load(getClass().getResource("/fxml/Map.fxml"));
                Stage stage = (Stage) root.getScene().getWindow();
                stage.getScene().setRoot(pane);
                pane.requestFocus();
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });

//        setting.setOnMouseClicked(e -> {
//
//        });

        returnBack.setOnMouseClicked(e -> {
            addSoundEffect("/sound/button.wav");
            try {
                StackPane pane = FXMLLoader.load(getClass().getResource("/fxml/MainMenu.fxml"));
                Stage stage = (Stage) returnBack.getScene().getWindow();
                stage.getScene().setRoot(pane);
            } catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        });


    }

}
