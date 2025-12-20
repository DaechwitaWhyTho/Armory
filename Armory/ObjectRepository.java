package Armory;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.HashMap;
import java.util.Map;

public class ObjectRepository {
    private static final Map<String, Product> map = new HashMap<>();

    static {
        loadFromFile("src/Armory/product.txt");
    }

    private static void loadFromFile(String filename) {
         try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 7) { // Updated for productionCost
                    String id = parts[0];
                    String name = parts[1];
                    String category = parts[2];
                    double productionCost = Double.parseDouble(parts[3]);
                    double purchasePrice = Double.parseDouble(parts[4]);
                    double sellingPrice = Double.parseDouble(parts[5]);
                    int quantity = Integer.parseInt(parts[6]);
                    Product p = new Product(id, name, category, productionCost, purchasePrice, sellingPrice, quantity);
                    map.put(name.toLowerCase(), p);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Product getObjectByName(String name) {
        return map.getOrDefault(name.toLowerCase(), null);
    }

    public static String[] getAllProductNames() {
        return map.keySet().toArray(new String[0]);
    }

    public static Product getObjectById(String productId) {
        return map.values().stream()
                .filter(p -> p.getProductId().equals(productId))
                .findFirst()
                .orElse(null);
    }
}
