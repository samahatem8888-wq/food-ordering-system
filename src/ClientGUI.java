import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.ListSelectionModel;
import javax.swing.border.TitledBorder;

public class ClientGUI {
   private static final String HOST = "localhost";
   private static final int PORT = 12345;
   private final DefaultListModel<String> menuModel = new DefaultListModel<>();
   private final DefaultListModel<String> cartModel = new DefaultListModel<>();
   private double runningTotal = 0.0;
   private Socket socket;
   private BufferedReader in;
   private PrintWriter out;
   private JLabel totalLabel;
   private JTextArea statusArea;
   private JList<String> menuList;
   private JList<String> cartList;

   public ClientGUI() {
      JFrame frame = new JFrame("\ud83c\udf7d Restaurant — Order Panel");
      frame.setSize(700, 520);
      frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      frame.setLayout(new BorderLayout(8, 8));
      frame.getRootPane().setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
      this.menuList = new JList<>(this.menuModel);
      this.menuList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
      this.menuList.setFont(new Font("Monospaced", 0, 13));
      JScrollPane menuScroll = new JScrollPane(this.menuList);
      menuScroll.setBorder(
         BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(180, 180, 180)), "\ud83d\udccb Menu", TitledBorder.CENTER, TitledBorder.TOP, new Font("SansSerif", 1, 13))
      );
      menuScroll.setPreferredSize(new Dimension(340, 0));
      this.cartList = new JList<>(this.cartModel);
      this.cartList.setFont(new Font("SansSerif", 0, 12));
      JScrollPane cartScroll = new JScrollPane(this.cartList);
      cartScroll.setBorder(
         BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)), "\ud83d\uded2 Your Cart", TitledBorder.CENTER, TitledBorder.TOP, new Font("SansSerif", 1, 13)
         )
      );
      this.totalLabel = new JLabel("Total: $0.00");
      this.totalLabel.setFont(new Font("SansSerif", 1, 14));
      this.totalLabel.setForeground(new Color(0, 120, 0));
      this.totalLabel.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 0));
      JPanel cartPanel = new JPanel(new BorderLayout(0, 4));
      cartPanel.add(cartScroll, BorderLayout.CENTER);
      cartPanel.add(this.totalLabel, BorderLayout.SOUTH);
      JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, menuScroll, cartPanel);
      splitPane.setResizeWeight(0.55);
      splitPane.setDividerSize(6);
      frame.add(splitPane, BorderLayout.CENTER);
      this.statusArea = new JTextArea(3, 40);
      this.statusArea.setEditable(false);
      this.statusArea.setLineWrap(true);
      this.statusArea.setFont(new Font("SansSerif", 0, 12));
      this.statusArea.setBackground(new Color(245, 245, 245));
      JScrollPane statusScroll = new JScrollPane(this.statusArea);
      statusScroll.setBorder(BorderFactory.createTitledBorder("Status"));
      statusScroll.setPreferredSize(new Dimension(0, 80));
      frame.add(statusScroll, BorderLayout.NORTH);
      JButton btnLoad = this.makeButton("Load Menu", new Color(70, 130, 180));
      JButton btnAdd = this.makeButton("+ Add to Cart", new Color(34, 139, 34));
      JButton btnRemove = this.makeButton("Remove Item", new Color(200, 80, 80));
      JButton btnClear = this.makeButton("Clear Cart", new Color(160, 100, 30));
      JButton btnCheckout = this.makeButton("✔ Checkout", new Color(50, 50, 150));
      JButton btnDisc = this.makeButton("Disconnect", new Color(100, 100, 100));
      btnLoad.addActionListener(e -> this.loadMenu(frame));
      btnAdd.addActionListener(e -> {
         int idx = this.menuList.getSelectedIndex();
         if (idx < 0) {
            this.setStatus("Select a menu item first.");
         } else if (this.out == null) {
            this.setStatus("Load the menu first.");
         } else {
            try {
               this.out.println(idx);
               String response = this.in.readLine();
               if (response == null) {
                  this.setStatus("Server disconnected.");
                  return;
               }

               if (response.startsWith("ADDED:")) {
                  String msg = response.substring(6);
                  int pipe = msg.lastIndexOf("| Cart total: $");
                  if (pipe >= 0) {
                     String itemPart = msg.substring(0, pipe).trim();
                     String totalPart = msg.substring(pipe + 15).trim();
                     this.cartModel.addElement(itemPart);

                     try {
                        this.runningTotal = Double.parseDouble(totalPart);
                     } catch (NumberFormatException ignored) {
                     }

                     this.totalLabel.setText("Total: $" + String.format("%.2f", this.runningTotal));
                     this.setStatus("Added: " + itemPart);
                  } else {
                     this.cartModel.addElement(msg);
                     this.setStatus("Added to cart.");
                  }
               } else if (response.startsWith("UNAVAILABLE:")) {
                  this.setStatus(response.substring(12));
               } else {
                  this.setStatus(response);
               }
            } catch (IOException ex) {
               this.setStatus("Error: " + ex.getMessage());
            }
         }
      });
      btnRemove.addActionListener(e -> {
         int idx = this.cartList.getSelectedIndex();
         if (idx < 0) {
            this.setStatus("Select a cart item to remove.");
         } else if (this.out == null) {
            this.setStatus("Not connected.");
         } else {
            this.cartModel.remove(idx);
            this.syncCartToServer();
         }
      });
      btnClear.addActionListener(e -> {
         if (this.out == null) {
            this.setStatus("Not connected.");
         } else {
            try {
               this.out.println("CLEAR_CART");
               String resp = this.in.readLine();
               this.cartModel.clear();
               this.runningTotal = 0.0;
               this.totalLabel.setText("Total: $0.00");
               this.setStatus(resp != null ? resp : "Cart cleared.");
            } catch (IOException ex) {
               this.setStatus("Error: " + ex.getMessage());
            }
         }
      });
      btnCheckout.addActionListener(e -> {
         if (this.out == null) {
            this.setStatus("Not connected.");
         } else if (this.cartModel.isEmpty()) {
            this.setStatus("Your cart is empty!");
         } else {
            try {
               this.out.println("CHECKOUT");
               String line = this.in.readLine();
               if ("CHECKOUT_EMPTY".equals(line)) {
                  this.setStatus("Cart is empty on server.");
                  return;
               }

               if (!"CHECKOUT_START".equals(line)) {
                  this.setStatus("Unexpected response: " + line);
                  return;
               }

               StringBuilder receipt = new StringBuilder("=== RECEIPT ===\n");

               while ((line = this.in.readLine()) != null) {
                  if (line.startsWith("CHECKOUT_TOTAL:")) {
                     receipt.append("─────────────────\n");
                     receipt.append("TOTAL: $").append(line.substring(15)).append("\n");
                  } else {
                     if ("CHECKOUT_END".equals(line)) {
                        break;
                     }

                     receipt.append("  • ").append(line).append("\n");
                  }
               }

               this.cartModel.clear();
               this.runningTotal = 0.0;
               this.totalLabel.setText("Total: $0.00");
               this.setStatus("Order placed! See receipt.");
               JOptionPane.showMessageDialog(frame, receipt.toString(), "Order Receipt", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
               this.setStatus("Checkout error: " + ex.getMessage());
            }
         }
      });
      btnDisc.addActionListener(e -> this.disconnect());
      JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
      btnPanel.add(btnLoad);
      btnPanel.add(btnAdd);
      btnPanel.add(btnRemove);
      btnPanel.add(btnClear);
      btnPanel.add(btnCheckout);
      btnPanel.add(btnDisc);
      frame.add(btnPanel, BorderLayout.SOUTH);
      frame.setVisible(true);
   }

   private void loadMenu(JFrame frame) {
      try {
         if (this.socket != null && !this.socket.isClosed()) {
            this.socket.close();
         }
      } catch (IOException ignored) {
      }

      this.socket = null;
      this.in = null;
      this.out = null;
      this.cartModel.clear();
      this.runningTotal = 0.0;
      this.totalLabel.setText("Total: $0.00");
      this.menuModel.clear();
      this.setStatus("Connecting...");

      try {
         this.socket = new Socket(HOST, PORT);
         this.in = new BufferedReader(new InputStreamReader(this.socket.getInputStream()));
         this.out = new PrintWriter(this.socket.getOutputStream(), true);

         String line;
         while ((line = this.in.readLine()) != null) {
            if (!line.equals("=== MENU ===")) {
               if (line.equals("END_OF_MENU")) {
                  break;
               }

               if (!line.isBlank()) {
                  this.menuModel.addElement(line);
               }
            }
         }

         this.setStatus(this.menuModel.isEmpty() ? "Menu is empty." : "Menu loaded — select items and add to cart.");
      } catch (IOException ex) {
         this.setStatus("Could not connect: " + ex.getMessage());
      }
   }

   private void syncCartToServer() {
      if (this.out != null) {
         try {
            this.out.println("CLEAR_CART");
            this.in.readLine();
            this.runningTotal = 0.0;
            this.totalLabel.setText("Total: $0.00 (re-add items to restore total)");
            this.setStatus("Item removed. Note: cart total reset — please re-add remaining items if needed.");
         } catch (IOException ex) {
            this.setStatus("Sync error: " + ex.getMessage());
         }
      }
   }

   private void disconnect() {
      try {
         if (this.out != null) {
            this.out.println("quit");
         }

         if (this.socket != null) {
            this.socket.close();
         }

         this.setStatus("Disconnected.");
      } catch (IOException ex) {
         this.setStatus("Error disconnecting.");
      } finally {
         this.socket = null;
         this.in = null;
         this.out = null;
      }
   }

   private void setStatus(String msg) {
      this.statusArea.setText(msg);
   }

   private JButton makeButton(String text, Color bg) {
      JButton btn = new JButton(text);
      btn.setBackground(bg);
      btn.setForeground(Color.WHITE);
      btn.setFocusPainted(false);
      btn.setFont(new Font("SansSerif", 1, 12));
      btn.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(bg.darker()), BorderFactory.createEmptyBorder(5, 12, 5, 12)));
      return btn;
   }

   public static void main(String[] args) {
      SwingUtilities.invokeLater(ClientGUI::new);
   }
}
