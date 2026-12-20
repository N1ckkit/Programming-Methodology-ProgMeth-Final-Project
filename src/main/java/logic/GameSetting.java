package logic;

/*
* Represent settings for a game for user.
*
* Did not use it in game currently.
 */
public class GameSetting {

    // Singleton instance
    private static GameSetting instance;

    // Settings fields
    private int volume;
    private boolean fullscreen;
    private String language;
    private int difficulty;

    private GameSetting() {
        this.volume = 80;
        this.fullscreen = false;
        this.language = "th";
        this.difficulty = 1;
    }

    public static GameSetting getInstance() {
        if (instance == null) {
            instance = new GameSetting();
        }
        return instance;
    }

    // Getters & Setters
    public int getVolume() { return volume; }
    public void setVolume(int volume) {
        if (volume < 0 || volume > 100) throw new IllegalArgumentException("Volume must be 0-100");
        this.volume = volume;
    }

    public boolean isFullscreen() { return fullscreen; }
    public void setFullscreen(boolean fullscreen) { this.fullscreen = fullscreen; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public int getDifficulty() { return difficulty; }
    public void setDifficulty(int difficulty) { this.difficulty = difficulty; }
}
