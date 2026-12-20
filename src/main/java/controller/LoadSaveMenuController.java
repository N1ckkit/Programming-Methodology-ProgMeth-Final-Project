package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.effect.InnerShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;

import static application.Main.addSoundEffect;
import static application.Main.getSaveData;

/**
 * Controls the load and save menu UI
 * and menu interactions.
 */
public class LoadSaveMenuController {
    private final Font GAME_FONT = Font.loadFont(getClass().getResourceAsStream("/fonts/Silkscreen-Regular.ttf"), 15);

    @FXML
    private StackPane root;

    @FXML
    private VBox tab;

    /**
     * Creates the load save UI based on the loaded save data
     * using the highest unlocked level,
     * and creates a return button.
     */
    public void initialize() throws IOException {
        root.setViewOrder(-11);

        Image img = new Image("backgrouds/Background_menu.png");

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
        root.setBackground(new Background(bg));

        HBox bottomTab = new HBox();
        Text returnBackText = new Text("return to main menu");
        returnBackText.setFont(GAME_FONT);
        ImageView returnBackBtn = new ImageView(new Image("buttons/Medium_Button_MainMenu.png", 250, 125, true, false));
        StackPane returnBack = new StackPane(returnBackBtn, returnBackText);
        bottomTab.getChildren().add(returnBack);

        //bottomTab.setMaxWidth(returnBackBtn.getFitWidth());
        bottomTab.setMaxHeight(returnBackBtn.getFitHeight());

        bottomTab.setPadding(new Insets(20));
        bottomTab.setAlignment(Pos.CENTER_RIGHT);

        root.getChildren().add(bottomTab);
        root.setAlignment(bottomTab, Pos.BOTTOM_CENTER);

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

        InnerShadow inner = new InnerShadow();
        inner.setColor(Color.LIGHTGRAY);
        inner.setRadius(20);

        returnBack.setOnMouseEntered(e -> {
            returnBack.setEffect(inner);
        });

        returnBack.setOnMouseExited(e -> {
            returnBack.setEffect(null);
        });
        tab.setSpacing(10);

        for (int i = 0 ; i <= getSaveData().maxLevel ; i++) {
            ImageView mapImg = new ImageView();
            Text mapName = new Text("");
            mapName.setFont(GAME_FONT);
            int level = 0;

            switch (i) {
                case 0 -> {
                    mapImg.setImage(new Image("backgrouds/Background00.png", 256, 144, false, false));
                    mapName.setText("map 0 : tutorial");
                } case 1 -> {
                    mapImg.setImage(new Image("backgrouds/Background01.png", 256, 144, false, false));
                    mapName.setText("map 1 : first computer");
                    level = 1;
                }

            }

            Rectangle mapBg = new Rectangle(261, 149);
            mapBg.setFill(Paint.valueOf("CCE2E3"));
            mapBg.setStroke(Paint.valueOf("5F81A8"));
            mapBg.setStrokeWidth(5);

            StackPane mapGroup = new StackPane();
            mapGroup.setMaxWidth(261);
            mapGroup.setMaxHeight(149);

            mapGroup.getChildren().addAll(mapBg, mapImg, mapName);

            mapGroup.setAlignment(mapBg, Pos.TOP_CENTER);
            StackPane.setMargin(mapName, new Insets(100, 0, 0, 0));


            mapGroup.setOnMouseEntered(MouseEvent -> {
                mapGroup.setEffect(inner);
            });
            mapGroup.setOnMouseExited(MouseEvent -> {
                mapGroup.setEffect(null);
            });
            int finalLevel = level;
            mapGroup.setOnMouseClicked(MouseEvent -> {
                addSoundEffect("/sound/button.wav");
                StackPane pane = null;

                try {
                    getSaveData().level = finalLevel;
                    pane = FXMLLoader.load(getClass().getResource("/fxml/Map.fxml"));
                    Stage stage = (Stage) root.getScene().getWindow();
                    stage.getScene().setRoot(pane);
                    pane.requestFocus();
                } catch (IOException ex) {
                    throw new RuntimeException(ex);
                }
            });

            tab.getChildren().add(mapGroup);
        }

    }
}
