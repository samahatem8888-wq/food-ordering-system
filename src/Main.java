import javax.swing.SwingUtilities;

public class Main {
   public static void main(String[] args) {
      System.out.println("Starting Restaurant System...");
      Thread serverThread = new Thread(() -> Server.main(new String[0]));
      serverThread.setDaemon(true);
      serverThread.start();

      try {
         Thread.sleep(1000L);
      } catch (InterruptedException ignored) {
      }

      SwingUtilities.invokeLater(AdminGUI::new);
   }
}
