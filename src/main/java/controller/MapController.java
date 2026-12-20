package controller;

import javafx.animation.AnimationTimer;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.InnerShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import logic.player.Player;
import logic.Shop;
import logic.base.Entity;
import logic.base.Item;
import logic.maps.Map00;
import logic.maps.Map01;

import java.io.IOException;

import static application.Main.*;

/**
 * Controls the gameplay map, UI interactions,
 * camera behavior, and game state management.
 */
public class MapController {
    @FXML
    private StackPane root;

    @FXML
    private GridPane screen;

    @FXML
    private StackPane toolbarParent;

    @FXML
    private HBox rightBox;

    @FXML
    private HBox leftBox;

    /**
     * Main game controller instance.
     */
    private final GameController controller = GameController.getInstance();

    /**
     * Main game loop animation timer.
     */
    static AnimationTimer gameLoop;

    /**
     * The current player instance.
     */
    static Player player;

    /**
     * The pause menu UI.
     */
    private StackPane pauseMenu = null;

    /**
     * The shop menu UI.
     */
    private ScrollPane shopMenu = new ScrollPane();

    /**
     * Indicates whether the shop menu is open.
     */
    private boolean isShopOpen = false;

    /**
     * Zoom scaling factor for camera movement.
     * Did not use in the game currently.
     */
    private double zoomFactor = 1.05;

    private final Font GAME_FONT = Font.loadFont(getClass().getResourceAsStream("/fonts/Silkscreen-Regular.ttf"), 17);
    private final Font GAME_FONT_SMALL = Font.loadFont(getClass().getResourceAsStream("/fonts/Silkscreen-Regular.ttf"), 14);
    private final InnerShadow inner = new InnerShadow();

    /**
     * Creates the UI for the shop, tab bar,
     * glitch value display, and player health display.
     * Also selects the map based on the loaded save data.
     */
    public void initialize() throws IOException {
        //================ Initialize Sound ================

        mediaPlayer.stop();


        //================ Initialize Effect ================
        player = new Player(root, 0, 0);
        player.getGroup().setViewOrder(-2);
        //================ Initialize Effect ================
        inner.setColor(Color.LIGHTGRAY);
        inner.setRadius(20);

        //================ Initialize Border ================
        Rectangle border = new Rectangle(1285, 675);
        border.setTranslateY(-27.25);
        border.setStroke(Paint.valueOf("#514940"));
        border.setStrokeWidth(5);
        border.setFill(null);

        root.getChildren().add(border);



        //================ Initialize toolbar ================

        Text hpText = new Text(String.valueOf(player.getHp()));
        Text glicthText = new Text(String.valueOf(player.getGlitch()));

        ChangeListener<Number> PlayerListener = (obs, old, newVal) -> {
            hpText.setText(String.valueOf(player.getHp()));
            glicthText.setText(String.valueOf(player.getGlitch()));
        };
        player.hpProperty().addListener(PlayerListener);
        player.glitchProperty().addListener(PlayerListener);

        initialToolbar(hpText, glicthText);




        //============ Create Game Loop ===============
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                update();
            }
        };
        gameLoop.start();


        //================ Pause Menu ================
        root.addEventHandler(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                if (pauseMenu == null) {
                    try {
                        pauseMenu = FXMLLoader.load(getClass().getResource("/fxml/PauseMenu.fxml"));
                        pauseMenu.setId("pauseMenu");
                        root.getChildren().add(pauseMenu);
                        gameLoop.stop();
                        player.getTimer().stop();
                    } catch (IOException ex) {
                        throw new RuntimeException(ex);
                    }
                } else {
                    root.getChildren().remove(pauseMenu);
                    pauseMenu = null;
                    gameLoop.start();
                    player.getTimer().start();
                }

            }
        });

        //================ Map Initialize ================



        root.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                Image bgImg = new Image(getClass().getResource("/backgrouds/Background01.png").toString());
                mediaPlayer.stop();
                switch (getSaveData().level) {
                    case -1, 0 -> {
                        Map00 map = new Map00(root, screen, player, controller);
                        initializeShop(map.shop);
                        bgImg = new Image(getClass().getResource("/backgrouds/Background00.png").toString());


                    }
                    case 1 -> {
                        Map01 map = new Map01(root, screen, player, controller);
                        initializeShop(map.shop);
                        bgImg = new Image(getClass().getResource("/backgrouds/Background01.png").toString());


                    }
                }



                //================ Initialize Background ================

                BackgroundImage bg = new BackgroundImage(
                        bgImg,
                        BackgroundRepeat.NO_REPEAT,
                        BackgroundRepeat.NO_REPEAT,
                        BackgroundPosition.CENTER,
                        new BackgroundSize(
                                BackgroundSize.AUTO, BackgroundSize.AUTO,
                                true, true, true, true
                        )
                );
                root.setBackground(new Background(bg));
            }
        });

    }

    /**
     * Updates the game state by checking collisions,
     * interactable objects, and player actions.
     */
    public void update(){

        controller.checkCollision(root, Entity.entities, player);
        controller.checkCollision(toolbarParent, player);
        controller.checkInteractable(root, player);
        player.showAction();


    }



    public void initialToolbar(Text hpText, Text glitchText) {
        ImageView tbImg = new ImageView(new Image("/Toolbar.png", 1280 ,51 , false, false));
        tbImg.setViewOrder(2);
        toolbarParent.setAlignment(tbImg, Pos.BOTTOM_CENTER);
        toolbarParent.getChildren().addAll(tbImg);

        ImageView shopBtn = new ImageView(new Image("/buttons/Tiny_Button.png", 250, 50 ,true, false));
        ImageView shopIcon = new ImageView(new Image("/icon/Shop_icon.png" ,0 ,40 , true, false));
        StackPane shop = new StackPane(shopBtn, shopIcon);
        leftBox.getChildren().add(shop);

        ImageView glitchIcon = new ImageView(new Image("/icon/Glitch_icon.png", 40, 40 , true, false));
        ImageView hpIcon = new ImageView(new Image("/icon/Heart_icon.png", 40 , 40 , true, false));
        ImageView bg = new ImageView(new Image("/buttons/Tiny_Button.png", 250, 50 ,true, false));
        ImageView bg1 = new ImageView(new Image("/buttons/Tiny_Button.png", 250, 50 ,true, false));
        glitchText.setFont(GAME_FONT);
        hpText.setFont(GAME_FONT);

        HBox shopHb = new HBox(glitchIcon, glitchText);
        shopHb.setAlignment(Pos.CENTER);
        shopHb.setSpacing(10);
        StackPane glitch = new StackPane(bg, shopHb);

        HBox hpHb = new HBox(hpIcon, hpText);
        hpHb.setAlignment(Pos.CENTER);
        hpHb.setSpacing(3);
        StackPane hp = new StackPane(bg1, hpHb);

        rightBox.getChildren().addAll(glitch);
        rightBox.getChildren().addAll(hp);
        rightBox.setSpacing(-5);


        shop.setOnMouseEntered(e ->{
            shop.setEffect(inner);

        });

        shop.setOnMouseExited(e ->{
            shop.setEffect(null);

        });

        shop.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> {
            openShop();
        });
    }

    public void initializeShop(Shop shop){

        //================ Initialize Shop Background ================
        ImageView shopBg = new ImageView(new Image("Shop_interface.png", 240, 360, true, false));

        StackPane shopGroup = new StackPane(shopBg);
        shopGroup.setMaxWidth(shopBg.getBoundsInParent().getWidth());
        shopGroup.setMaxHeight(shopBg.getBoundsInParent().getHeight());


        shopMenu = new ScrollPane(shopGroup);
        openShop();
        shopMenu.setMaxWidth(shopBg.getBoundsInParent().getWidth());
        shopMenu.setMaxHeight(shopBg.getBoundsInParent().getHeight());
        shopMenu.setViewOrder(-3);

        shopMenu.setTranslateX(-640 + shopMenu.getMaxWidth()/2);
        shopMenu.setTranslateY(360 - shopMenu.getMaxHeight()/2 - 50);


        shopMenu.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        shopMenu.getStyleClass().add("scroll-pane");
        shopMenu.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());


        inner.setColor(Color.LIGHTGRAY);
        inner.setRadius(20);

        shopMenu.setOnMouseExited(e ->{
            shopMenu.setEffect(null);

        });

        root.getChildren().add(shopMenu);

        //================ Initialize Item ================
        VBox shopTab = new VBox();
        shopTab.setMaxWidth(shopMenu.getMaxWidth());
        shopTab.setMaxHeight(shopMenu.getMaxHeight());
        shopTab.setSpacing(-3);

        for (Object[] item : shop.getLists()) {
            if (item != null) {
                //BackGround
                Image tabImage = new Image("Item_tab.png", 240, 360, true, false);
                ImageView tabImg = new ImageView(tabImage);


                //Main stackPane
                StackPane tab = new StackPane();
                tab.setMaxWidth(tabImage.getWidth());
                tab.setMaxHeight(tabImage.getHeight());
                tab.setAlignment(Pos.CENTER);

                HBox content = new HBox();
                content.setAlignment(Pos.CENTER_LEFT);

                ImageView itemImg = new ImageView(new Image( ((Item) item[0]) .getAppearance(), 50, 50, true, false));
                Text itemName = new Text( ((Item) item[0]) .getName());
                itemName.setFont(GAME_FONT_SMALL);



                HBox priceTab = new HBox();
                priceTab.setMaxWidth(50);
                priceTab.setMaxHeight(50);
                priceTab.setPadding(new Insets(0, 20, 0, 0));
                ImageView priceIcon = new ImageView(new Image("/icon/Glitch_icon.png", 30, 30 , true, false));
                Text price = new Text(": " + String.valueOf(item[1]));
                price.setFont(GAME_FONT);

                priceTab.getChildren().addAll(priceIcon, price);
                priceTab.setAlignment(Pos.CENTER);

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                content.getChildren().addAll(itemImg, itemName, spacer, priceTab);

                //Lock item
                if (!shop.getItemList().isEmpty()) {
                    ImageView lockImg = new ImageView(new Image("Lock_item.png", 240, 360, true, false));
                    lockImg.setId("lock");
                    tab.setDisable(true);
                    tab.getChildren().addAll(tabImg, content, lockImg);
                } else {
                    tab.getChildren().addAll(tabImg, content);
                }
                shop.getItemList().add(tab);

                tab.addEventHandler(MouseEvent.MOUSE_CLICKED, e -> {
                    if (shop.getOrder() == shop.getItemList().indexOf(tab)) {
                        shop.buy(player);
                        root.requestFocus();
                    }
                });

                tab.setOnMouseEntered(e ->{
                    tab.setEffect(inner);

                });

                tab.setOnMouseExited(e ->{
                    tab.setEffect(null);

                });

                shopTab.getChildren().add(tab);

            }


        }
        shopGroup.getChildren().add(shopTab);

    }

    //initial in the future :P
    public void initializeZoom(){
        root.addEventHandler(ScrollEvent.SCROLL, e -> {
            double scale = (e.getDeltaY() > 0) ? zoomFactor : 1 / zoomFactor;


            // scale
            root.setScaleX(root.getScaleX() * scale);
            root.setScaleY(root.getScaleY() * scale);


            AnimationTimer timer = new AnimationTimer() {
                @Override
                public void handle(long now) {
                    double centerX = root.getWidth() / 2;
                    double centerY = root.getHeight() / 2;

                    root.setTranslateX(centerX - player.getX() * root.getScaleX());
                    root.setTranslateY(centerY - player.getY() * root.getScaleY());
                }
            };
            timer.start();
        });
    }

    public void openShop(){
        if (isShopOpen) {
            addSoundEffect("/sound/button.wav");
            shopMenu.setVisible(true);
            shopMenu.setDisable(false);
            isShopOpen = false;
        } else {
            addSoundEffect("/sound/button.wav");
            shopMenu.setVisible(false);
            shopMenu.setDisable(true);
            isShopOpen = true;
            root.requestFocus();
        }
    }

}
