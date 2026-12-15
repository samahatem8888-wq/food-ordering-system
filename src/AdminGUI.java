import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

public class AdminGUI {
   private final DefaultListModel<String> model = new DefaultListModel<>();
   private final ArrayList<MenuItem> menu = Server.getMenu();

   public AdminGUI() {
      this.refreshModel();
      JFrame frame = new JFrame("Admin Panel");
      frame.setSize(500, 400);
      frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      frame.setLayout(new BorderLayout());
      JList<String> list = new JList<>(this.model);
      list.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
      frame.add(new JScrollPane(list), BorderLayout.CENTER);
      JPanel panel = new JPanel(new FlowLayout());
      JButton addFood = new JButton("Add Food");
      addFood.addActionListener(e -> {
         String name = JOptionPane.showInputDialog(frame, "Food name:");
         if (name != null && !name.isBlank()) {
            String priceStr = JOptionPane.showInputDialog(frame, "Price:");

            try {
               double price = Double.parseDouble(priceStr);
               synchronized (this.menu) {
                  this.menu.add(new FoodItem(name.trim(), price));
                  FileManager.saveMenu(this.menu);
               }

               this.refreshModel();
            } catch (NumberFormatException ex) {
               JOptionPane.showMessageDialog(frame, "Invalid price.");
            }
         }
      });
      JButton addDrink = new JButton("Add Drink");
      addDrink.addActionListener(e -> {
         String name = JOptionPane.showInputDialog(frame, "Drink name:");
         if (name != null && !name.isBlank()) {
            String priceStr = JOptionPane.showInputDialog(frame, "Price:");

            try {
               double price = Double.parseDouble(priceStr);
               int cold = JOptionPane.showConfirmDialog(frame, "Is it cold?", "Type", JOptionPane.YES_NO_OPTION);
               synchronized (this.menu) {
                  this.menu.add(new DrinkItem(name.trim(), price, cold == 0));
                  FileManager.saveMenu(this.menu);
               }

               this.refreshModel();
            } catch (NumberFormatException ex) {
               JOptionPane.showMessageDialog(frame, "Invalid price.");
            }
         }
      });
      JButton toggleAvail = new JButton("Toggle Availability");
      toggleAvail.addActionListener(e -> {
         int idx = list.getSelectedIndex();
         if (idx < 0) {
            JOptionPane.showMessageDialog(frame, "Select an item first.");
         } else {
            synchronized (this.menu) {
               MenuItem item = this.menu.get(idx);
               item.setAvailable(!item.isAvailable());
               FileManager.saveMenu(this.menu);
            }

            this.refreshModel();
         }
      });
      JButton remove = new JButton("Remove");
      remove.addActionListener(e -> {
         int idx = list.getSelectedIndex();
         if (idx < 0) {
            JOptionPane.showMessageDialog(frame, "Select an item first.");
         } else {
            synchronized (this.menu) {
               this.menu.remove(idx);
               FileManager.saveMenu(this.menu);
            }

            this.refreshModel();
         }
      });
      JButton reloadMenu = new JButton("Reload Menu");
      reloadMenu.addActionListener(e -> {
         Server.reloadMenu();
         this.refreshModel();
         JOptionPane.showMessageDialog(frame, "Menu reloaded from file.");
      });
      panel.add(addFood);
      panel.add(addDrink);
      panel.add(toggleAvail);
      panel.add(remove);
      panel.add(reloadMenu);
      frame.add(panel, BorderLayout.SOUTH);
      frame.setVisible(true);
   }

   private void refreshModel() {
      this.model.clear();
      synchronized (this.menu) {
         for (MenuItem item : this.menu) {
            this.model.addElement(item.toString());
         }
      }
   }

   public static void main(String[] args) {
      SwingUtilities.invokeLater(AdminGUI::new);
   }
}
