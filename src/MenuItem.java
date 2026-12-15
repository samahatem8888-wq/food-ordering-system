import java.io.Serializable;

public abstract class MenuItem implements Orderadble, Serializable {
   protected String name;
   protected double price;

   public MenuItem(String name, double price) {
      this.name = name;
      this.price = price;
   }

   public String getName() {
      return this.name;
   }

   public double getPrice() {
      return this.price;
   }

   public abstract String getCategory();

   public abstract String toFileString();

   @Override
   public abstract String getOrderConfirmation();

   @Override
   public abstract boolean isAvailable();

   @Override
   public abstract void setAvailable(boolean available);

   @Override
   public String toString() {
      return String.format("[%s] %s - $%.2f", this.getCategory(), this.name, this.price);
   }
}
