package arm.dealer;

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
            loadShopsFromFile("src/main/resources/arm/dealer/shops.txt");
            loadManagerShopMap();
        } catch (FileNotFoundException e) {
            System.out.println("File not found");
            throw new RuntimeException(e);
        }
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
                    System.out.println("Loaded shop: " + shopId + ", Name: " + name); // Debugging
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading shop" + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private static void loadManagerShopMap() {
        managerShopMap.put("Bangladesh Armed Forces", "Bangladesh Armed Forces");
        managerShopMap.put("FBI", "FBI");
        managerShopMap.put("INTERPOL", "INTERPOL");
        managerShopMap.put("RAW", "RAW");
        managerShopMap.put("Mossad", "Mossad");
    }

    public static Shop getShopById(String shopId) {
        Shop shop = shops.get(shopId);
        if (shop == null) {
            System.out.println("Shop not found for shopId: " + shopId);
        }
        return shop;
    }

    public static Shop getShopForManager(String managerUsername) {
        String shopId = managerShopMap.get(managerUsername);
        if (shopId == null) {
            System.out.println("No shop found for manager: " + managerUsername); // Debugging
        }
        return shopId != null ? getShopById(shopId) : null;
    }

    public static Map<String, Shop> getAllShops() {
        return shops;
    }
}
