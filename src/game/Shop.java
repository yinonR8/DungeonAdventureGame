package game;

import model.characters.Character;
import model.items.Item;
import model.items.Weapon;
import model.items.Armor;
import model.items.Potion;
import model.exceptions.InventoryFullException;
import model.exceptions.ItemNotFoundException;
import model.exceptions.InsufficientGoldException;
import java.util.ArrayList;
import java.util.HashMap;

/**
 * מחלקה המייצגת חנות במשחק.
 * מאפשרת קנייה ומכירה של פריטים.
 */
public class Shop {
    
    private String name;
    private ArrayList<Item> inventory;
    private HashMap<String, Integer> stock; // מיפוי שם פריט לכמות במלאי
    
    public Shop(String name) {
        this.name = name;
        this.inventory = new ArrayList<>();
        this.stock = new HashMap<>();
    }
    
    // ============================================================
    // TODO: ניהול מלאי החנות
    // ============================================================
    
    /**
     * TODO: מימוש addItemToShop
     * מוסיף פריט לחנות עם כמות מסוימת.
     * 
     * @param item הפריט להוספה
     * @param quantity הכמות
     */
    public void addItemToShop(Item item, int quantity) {
        // TODO: Implement this method
        // 1. הוסף את הפריט ל-inventory (אם לא קיים)
        // 2. עדכן את הכמות ב-stock (הוסף לכמות הקיימת או צור חדש)
        boolean flag = false;
        for(Item inventoryitems : inventory)
        {
            if(inventoryitems.getName().equals(item)) {
                flag = true;
                break;
            }
        }
        if(flag == false)
        {
            inventory.add(item);
        }
        int ItemStock = stock.getOrDefault(item.getName(),0);
        stock.put(item.getName(),ItemStock + quantity);

    }
    
    /**
     * TODO: מימוש getAvailableItems
     * מחזיר רשימה של כל הפריטים הזמינים (שיש מהם במלאי).
     * 
     * @return רשימת פריטים זמינים
     */
    public ArrayList<Item> getAvailableItems() {
        // TODO: Implement this method
        ArrayList<Item> availableItemlist = new ArrayList<Item>();
        for(Item inventoryItems : inventory)
        {
            if(stock.getOrDefault(inventoryItems.getName(),0) > 0)
            {
                availableItemlist.add(inventoryItems);
            }
        }
        return availableItemlist;
    }
    
    /**
     * TODO: מימוש getItemsByCategory
     * מחזיר פריטים לפי קטגוריה (Weapon, Armor, Potion).
     * השתמש ב-instanceof.
     * 
     * @param category שם הקטגוריה ("weapon", "armor", "potion")
     * @return רשימת פריטים מהקטגוריה
     */
    public ArrayList<Item> getItemsByCategory(String category) {
        // TODO: Implement this method
        ArrayList<Item> ItemList = new ArrayList<Item>();
        for(Item item : getAvailableItems())
        {
            switch (category)
            {
                case "weapon":
                    if(item instanceof Weapon)
                        ItemList.add(item);
                    break;
                case "armor":
                    if(item instanceof Armor)
                        ItemList.add(item);
                    break;
                case "potion":
                    if(item instanceof Potion)
                        ItemList.add(item);
                    break;
            }
        }
        return ItemList;
    }
    
    // ============================================================
    // TODO: קנייה ומכירה
    // ============================================================
    
    /**
     * TODO: מימוש buyItem
     * השחקן קונה פריט מהחנות.
     * 
     * @param customer השחקן הקונה
     * @param itemName שם הפריט לקנייה
     * @return הפריט שנקנה
     * @throws ItemNotFoundException אם הפריט לא קיים בחנות
     * @throws InsufficientGoldException אם אין מספיק זהב
     * @throws InventoryFullException אם המלאי של השחקן מלא
     */
    public Item buyItem(Character customer, String itemName) 
            throws ItemNotFoundException, InsufficientGoldException, 
                   InventoryFullException {
        // TODO: Implement this method
        // 1. חפש את הפריט ב-inventory לפי שם
        // 2. בדוק שיש מלאי (stock > 0)
        // 3. בדוק שיש לשחקן מספיק זהב
        // 4. בדוק שיש מקום במלאי של השחקן
        // 5. בצע את העסקה: הורד זהב, הוסף פריט לשחקן, הפחת מלאי
        Item itemtoBuy = null;
        for(Item item : inventory)
        {
            if(item.getName().equals(itemName));
            {
                itemtoBuy = item;
                break;
            }
        }
        if(itemtoBuy == null || stock.getOrDefault(itemName,0) <= 0)
        {
            throw new ItemNotFoundException(itemName);
        }
        if(customer.getGold() < itemtoBuy.getBuyPrice())
        {
            throw new InsufficientGoldException(itemtoBuy.getBuyPrice(),customer.getGold());
        }
        customer.spendGold(itemtoBuy.getBuyPrice());
        customer.addItem(itemtoBuy);
        stock.put(itemName,stock.get(itemName) -1);

        return itemtoBuy;
    }
    
    /**
     * TODO: מימוש sellItem
     * השחקן מוכר פריט לחנות.
     * 
     * @param seller השחקן המוכר
     * @param itemName שם הפריט למכירה
     * @return כמות הזהב שהתקבלה
     * @throws ItemNotFoundException אם הפריט לא נמצא במלאי השחקן
     * @throws InvalidActionException אם הפריט לא ניתן למכירה
     */
    public int sellItem(Character seller, String itemName) 
            throws ItemNotFoundException {
        // TODO: Implement this method
        // 1. חפש את הפריט במלאי השחקן
        // 2. בדוק שהפריט ניתן למכירה (isSellable)
        // 3. הסר מהשחקן והוסף לחנות
        // 4. תן לשחקן את הזהב (getSellPrice)
        Item itemToSell = seller.removeItem(itemName);

        if (!itemToSell.isSellable()) {
            try {
                seller.addItem(itemToSell);
            } catch (InventoryFullException e) {
            }
            throw new ItemNotFoundException(itemName);
        }
        int sellPrice = itemToSell.getSellPrice();
        seller.addGold(sellPrice);
        addItemToShop(itemToSell, 1);
        return sellPrice;    }
    
    /**
     * TODO: מימוש getItemStock
     * מחזיר את כמות המלאי של פריט מסוים.
     * 
     * @param itemName שם הפריט
     * @return הכמות במלאי, או 0 אם לא קיים
     */
    public int getItemStock(String itemName) {
        // TODO: Implement this method
        return stock.getOrDefault(itemName, 0);
    }
    
    /**
     * TODO: מימוש getTotalValue
     * מחשב את הערך הכולל של כל הפריטים בחנות.
     * 
     * @return הערך הכולל
     */
    public int getTotalValue() {
        // TODO: Implement this method
        // סכום של (מחיר קנייה * כמות) לכל פריט
        int total = 0;
        for (Item item : inventory) {
            int quantity = stock.getOrDefault(item.getName(), 0);
            total += item.getBuyPrice() * quantity;
        }
        return total;
    }
    
    // ============================================================
    // TODO: דוחות (שימוש ב-HashMap)
    // ============================================================
    
    /**
     * TODO: מימוש getInventoryReport
     * מחזיר HashMap עם דוח מלאי: שם פריט -> מידע (מחיר וכמות).
     * 
     * @return HashMap של (String -> String) בפורמט "Price: X, Stock: Y"
     */
    public HashMap<String, String> getInventoryReport() {
        // TODO: Implement this method
        HashMap<String, String> report = new HashMap<>();
        for (Item item : inventory) {
            int quantity = stock.getOrDefault(item.getName(), 0);
            report.put(item.getName(),
                    String.format("Price: %d, Stock: %d", item.getBuyPrice(), quantity));
        }
        return report;
    }
    
    /**
     * TODO: מימוש getPriceComparison
     * משווה מחירים בין קנייה למכירה.
     * 
     * @return HashMap של (String -> int[]) כאשר [0]=buyPrice, [1]=sellPrice
     */
    public HashMap<String, int[]> getPriceComparison() {
        // TODO: Implement this method
        HashMap<String, int[]> comparison = new HashMap<>();
        for (Item item : inventory) {
            int[] prices = new int[] { item.getBuyPrice(), item.getSellPrice() };
            comparison.put(item.getName(), prices);
        }
        return comparison;
    }
    
    // Getters
    public String getName() {
        return name;
    }
    
    public int getUniqueItemCount() {
        return inventory.size();
    }
    
    public int getTotalItemCount() {
        int total = 0;
        for (int count : stock.values()) {
            total += count;
        }
        return total;
    }
    
    @Override
    public String toString() {
        return String.format("Shop: %s | Items: %d unique, %d total",
            name, getUniqueItemCount(), getTotalItemCount());
    }
}
