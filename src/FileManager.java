import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

public class FileManager {
   private static final String FILE_NAME = System.getProperty("user.dir") + "/menu.txt";

   public static void saveMenu(ArrayList<MenuItem> menu) {
      System.out.println("Saving to: " + new File(FILE_NAME).getAbsolutePath());

      try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
         for (MenuItem item : menu) {
            pw.println(item.toFileString());
         }
      } catch (IOException e) {
         System.out.println("Error saving file: " + e.getMessage());
      }
   }

   public static ArrayList<MenuItem> loadMenu() {
      ArrayList<MenuItem> menu = new ArrayList<>();
      File file = new File(FILE_NAME);
      System.out.println("Loading from: " + file.getAbsolutePath());
      if (!file.exists()) {
         System.out.println("No menu file found – starting fresh.");
         return menu;
      }

      String line;
      try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
         while ((line = br.readLine()) != null) {
            line = line.trim();
            if (!line.isEmpty()) {
               if (line.startsWith("FOOD,")) {
                  FoodItem item = FoodItem.fromFileString(line);
                  if (item != null) {
                     menu.add(item);
                  }
               } else if (line.startsWith("DRINK,")) {
                  DrinkItem item = DrinkItem.fromFileString(line);
                  if (item != null) {
                     menu.add(item);
                  }
               }
            }
         }
      } catch (IOException e) {
         System.out.println("Error loading file: " + e.getMessage());
      }

      return menu;
   }
}
