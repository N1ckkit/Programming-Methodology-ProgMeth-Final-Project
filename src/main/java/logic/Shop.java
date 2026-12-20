package logic;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import logic.base.Item;
import logic.player.Player;

import java.util.ArrayList;

import static application.Main.addSoundEffect;

/**
 * Manages the shop system such as purchasing items,
 * unlocking products, and storing item order.
 */
public class Shop {

    /**
     * Stores shop item data.
     * [row][0] = Item
     * [row][1] = Price
     */
    private Object[][] lists;

    /**
     * Stores the UI nodes of each shop item.
     */
    private ArrayList<StackPane> itemList;

    /**
     * Represents the current item order.
     */
    private IntegerProperty order;

    /**
     * Creates a shop with the given item list.
     *
     * @param lists the shop items and their prices
     */
    public Shop(Object[][] lists){
        setItemList(new ArrayList<>());
        setLists(lists);
        order = new SimpleIntegerProperty(0);
    }

    /**
     * Purchases the current item if the player has enough currency.
     * Removes the item from the shop UI and unlocks the next item.
     *
     * @param player the player purchasing the item
     */
    public void buy(Player player){
        if ((int) lists[getOrder()][1] <= player.getGlitch()) {
            addSoundEffect("/sound/buy.wav");

            player.setGlitch(player.getGlitch() - ((int) lists[getOrder()][1]));
            player.getItemsList().add((Item) lists[getOrder()][0]);

            Node node = itemList.get(getOrder());
            Parent parent = node.getParent();

            if (parent instanceof VBox) {
                ((VBox) parent).getChildren().remove(node);
                player.getGroup().requestFocus();
            }

            unlock();
            setOrder(getOrder() + 1);

        } else {
            addSoundEffect("/sound/reject.wav");
        }
    }

    /**
     * Unlocks the next item in the shop.
     */
    public void unlock() {
        if ((getOrder() + 1) < itemList.size()) {
            itemList.get(getOrder() + 1)
                    .getChildren()
                    .remove(itemList.get(getOrder() + 1).lookup("#lock"));

            itemList.get(getOrder() + 1).setDisable(false);
        }
    }


    public Object[][] getLists() {
        return lists;
    }

    public ArrayList<StackPane> getItemList() {
        return itemList;
    }


    public int getOrder() {
        return order.get();
    }

    public void setLists(Object[][] lists) {
        this.lists = lists;
    }

    public void setItemList(ArrayList<StackPane> itemList) {
        this.itemList = itemList;
    }

    public void setOrder(int order) {
        this.order.set(Math.max(0, order));
    }

    public IntegerProperty orderProperty(){
        return order;
    }
}