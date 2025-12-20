package Armory;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class StoreRepository {

    private static final Map<String, Shop> shops = new HashMap<>();
    private static final Map<String, String> managerShopMap = new HashMap<>();

    static {
        try {
            loadShopsFromFile("src/Armory/shops.txt");
        } catch (FileNotFoundException e) {
            System.out.println("File not found");
            throw new RuntimeException(e);
        }
        loadManagerShopMap();
    }

    private static void loadShopsFromFile(String filename) throws FileNotFoundException {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 3) {
                    String shopId = parts[0];
                    String name = parts[1];
                    String[] stocks = parts[2].split(";");
                    HashMap<String, Integer> stock = new HashMap<>();
                    for (String entry : stocks) {
                        int colonIndex = entry.indexOf(':');
                        if (colonIndex != -1) {
                            String productId = entry.substring(0, colonIndex);
                            int amount = Integer.parseInt(entry.substring(colonIndex + 1));
                            stock.put(productId, amount);
                        } else {
                            System.out.println("Malformed product entry: " + entry);
                        }
                    }

                    Shop shop = new Shop(shopId, name, stock);
                    shops.put(shopId, shop);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void loadManagerShopMap() {
        // Hardcoded for example; can also load from a file.
        managerShopMap.put("Dhaka", "shop1");
        managerShopMap.put("Chattogram", "shop2");
        managerShopMap.put("Cumilla", "shop3");
        managerShopMap.put("Barishal", "shop4");
        managerShopMap.put("Khulna", "shop5");
    }

    public static Shop getShopById(String shopId) {
        return shops.get(shopId);
    }

    public static Shop getShopForManager(String managerUsername) {
        String shopId = managerShopMap.get(managerUsername);
        return shopId != null ? getShopById(shopId) : null;
    }

    public static Map<String, Shop> getAllShops() {
        return shops;
    }
}
