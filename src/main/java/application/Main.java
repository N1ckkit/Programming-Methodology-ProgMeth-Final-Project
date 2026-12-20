package application;


import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Stage;
import logic.SaveData;

import java.io.*;

/**
 * Main class the application.
 * Handles game startup, scene initialization,
 * music playback, and save data management.
 */
public class Main extends Application {
    /**
     * Media player used for background music
     * and sound effects.
     */
    public static MediaPlayer mediaPlayer;

    /**
     * Store the current save data.
     */
    private static SaveData saveData;

    /**
     * Start the JavaFX application.
     *
     * @param primaryStage the main application stage
     */
    @Override
    public void start(Stage primaryStage){
        try {
            load();
            //addMusic("/sound/Main_title.m4a");

            Parent root = FXMLLoader.load(getClass().getResource("/fxml/MainMenu.fxml"));

            StackPane scaledRoot = new StackPane(root);
            Scene scene = new Scene(scaledRoot, 1280, 720);

            primaryStage.setTitle("[Untitled]'s Adventure");
            primaryStage.setResizable(false);
            primaryStage.getIcons().add(new Image("/Untitled’s hat.png",20,20,true,true));
            primaryStage.setScene(scene);
            primaryStage.show();

            primaryStage.setOnCloseRequest(e -> {
                try { save(); } catch (IOException ex) { ex.printStackTrace(); }
            });

        } catch (Exception e){
            e.printStackTrace();
        }
    }

    /**
     * Plays background music in a loop.
     *
     * @param path the path of the music file
     */
    public static void addMusic(String path) {
        Media sound = new Media(Main.class.getResource(path).toString());
        mediaPlayer = new MediaPlayer(sound);
        mediaPlayer.setAutoPlay(true);
        mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        mediaPlayer.setVolume(0.1);
        mediaPlayer.play();
    }

    /**
     * Plays a sound effect once.
     *
     * @param path the path of the sound file
     */
    public static void addSoundEffect(String path) {
        Media sound = new Media(Main.class.getResource(path).toString());
        mediaPlayer = new MediaPlayer(sound);
        mediaPlayer.setAutoPlay(true);
        mediaPlayer.setVolume(0.25);
        mediaPlayer.play();
    }

    /**
     * Returns the current save data.
     *
     * @return the save data object
     */
    public static SaveData getSaveData(){
        return saveData;
    }

    /**
     * Saves the current game data to a file.
     *
     * @throws IOException if saving fails
     */
    public static void save() throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("data.txt"))) {
            out.writeObject(saveData);
        }
    }

    /**
     * Loads save data from a file.
     * Creates default save data if no file exists.
     *
     * @throws IOException if file reading fails
     * @throws ClassNotFoundException if the class cannot be found
     */
    public static void load() throws IOException, ClassNotFoundException {

        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream("data.txt"))) {
            saveData = (SaveData) in.readObject();
        } catch (FileNotFoundException | NullPointerException e) {
            saveData = new SaveData("", -1);
        }
    }

    /**
     * Launches the application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }


}

