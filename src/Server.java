import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Server {
   private static final int PORT = 12345;
   private static final ArrayList<MenuItem> menu = new ArrayList<>();

   public static ArrayList<MenuItem> getMenu() {
      return menu;
   }

   public static void reloadMenu() {
      synchronized (menu) {
         menu.clear();
         menu.addAll(FileManager.loadMenu());
      }
   }

   public static void main(String[] args) {
      reloadMenu();
      ExecutorService pool = Executors.newFixedThreadPool(10);

      try {
         ServerSocket serverSocket = new ServerSocket(PORT);

         try {
            System.out.println("Server started on port 12345");

            while (true) {
               Socket clientSocket = serverSocket.accept();
               System.out.println("New client: " + clientSocket.getInetAddress());
               pool.execute(new ClientHandler(clientSocket, menu));
            }
         } catch (Throwable t) {
            try {
               serverSocket.close();
            } catch (Throwable ignored) {
               t.addSuppressed(ignored);
            }

            throw t;
         }
      } catch (IOException e) {
         System.out.println("Server error: " + e.getMessage());
      } finally {
         pool.shutdown();
      }
   }
}
