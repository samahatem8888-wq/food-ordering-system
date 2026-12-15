import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;

public class ClientHandler implements Runnable {
   private final Socket socket;
   private final ArrayList<MenuItem> menu;

   public ClientHandler(Socket socket, ArrayList<MenuItem> menu) {
      this.socket = socket;
      this.menu = menu;
   }

   @Override
   public void run() {
      try (
         BufferedReader in = new BufferedReader(new InputStreamReader(this.socket.getInputStream()));
         PrintWriter out = new PrintWriter(this.socket.getOutputStream(), true);
      ) {
         ArrayList<String> cart = new ArrayList<>();
         double total = 0.0;
         synchronized (this.menu) {
            this.menu.clear();
            this.menu.addAll(FileManager.loadMenu());
            out.println("=== MENU ===");

            for (int i = 0; i < this.menu.size(); i++) {
               out.println(i + ": " + this.menu.get(i).toString());
            }

            out.println("END_OF_MENU");
         }

         String input;
         while ((input = in.readLine()) != null) {
            input = input.trim();
            if (input.equalsIgnoreCase("quit")) {
               out.println("Goodbye! Total charged: $" + String.format("%.2f", total));
               break;
            }

            if (input.equalsIgnoreCase("VIEW_CART")) {
               if (cart.isEmpty()) {
                  out.println("CART_EMPTY");
               } else {
                  out.println("CART_START");

                  for (String entry : cart) {
                     out.println(entry);
                  }

                  out.println("CART_TOTAL:" + String.format("%.2f", total));
                  out.println("CART_END");
               }
            } else if (input.equalsIgnoreCase("CLEAR_CART")) {
               cart.clear();
               total = 0.0;
               out.println("Cart cleared.");
            } else if (input.equalsIgnoreCase("CHECKOUT")) {
               if (cart.isEmpty()) {
                  out.println("CHECKOUT_EMPTY");
               } else {
                  out.println("CHECKOUT_START");

                  for (String entry : cart) {
                     out.println(entry);
                  }

                  out.println("CHECKOUT_TOTAL:" + String.format("%.2f", total));
                  out.println("CHECKOUT_END");
                  cart.clear();
                  total = 0.0;
               }
            } else {
               try {
                  int index = Integer.parseInt(input);
                  synchronized (this.menu) {
                     if (index >= 0 && index < this.menu.size()) {
                        MenuItem item = this.menu.get(index);
                        if (item.isAvailable()) {
                           String confirmation = item.getOrderConfirmation();
                           cart.add(confirmation);
                           total += item.getPrice();
                           out.println("ADDED:" + confirmation + " | Cart total: $" + String.format("%.2f", total));
                        } else {
                           out.println("UNAVAILABLE:" + item.getName() + " is currently unavailable.");
                        }
                     } else {
                        out.println("ERROR:Invalid item number.");
                     }
                  }
               } catch (NumberFormatException e) {
                  out.println("ERROR:Please enter a valid number, VIEW_CART, CLEAR_CART, CHECKOUT, or quit.");
               }
            }
         }
      } catch (IOException e) {
         System.out.println("Client disconnected: " + e.getMessage());
      } finally {
         try {
            this.socket.close();
         } catch (IOException ignored) {
         }
      }
   }
}
