package logic;

import java.io.*;

/**
 * Represents player save data that can be serialized
 * and stored in a file.
 */
public class SaveData implements Serializable {

    /**
     * The player's name.
     */
    public String name;

    /**
     * The player's current level.
     */
    public int level;

    /**
     * The highest unlocked level.
     */
    public int maxLevel;

    /**
     * Creates a save data object with player information.
     *
     * @param name the player's name
     * @param level the player's current level
     */
    public SaveData(String name, int level) {
        this.name = name;
        this.level = level;
        this.maxLevel = 0;
    }
}
