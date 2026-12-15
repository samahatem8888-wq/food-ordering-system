public class FoodItem extends MenuItem {
   private boolean available;

   public FoodItem(String name, double price) {
      super(name, price);
      this.available = true;
   }

   public FoodItem(String name, double price, boolean available) {
      super(name, price);
      this.available = available;
   }

   @Override
   public String getCategory() {
      return "Food";
   }

   @Override
   public String getOrderConfirmation() {
      return this.available ? "Order confirmed: " + this.name + " ($" + String.format("%.2f", this.price) + ")" : this.name + " is currently unavailable.";
   }

   @Override
   public boolean isAvailable() {
      return this.available;
   }

   @Override
   public void setAvailable(boolean available) {
      this.available = available;
   }

   @Override
   public String toString() {
      return String.format("[Food] %s - $%.2f (%s)", this.name, this.price, this.available ? "Available" : "Unavailable");
   }

   @Override
   public String toFileString() {
      return "FOOD," + this.name + "," + this.price + "," + this.available;
   }

   public static FoodItem fromFileString(String line) {
      try {
         String[] parts = line.split(",");
         String n = parts[1].trim();
         double p = Double.parseDouble(parts[2].trim());
         boolean a = Boolean.parseBoolean(parts[3].trim());
         return new FoodItem(n, p, a);
      } catch (Exception e) {
         System.out.println("Error parsing FoodItem: " + line);
         return null;
      }
   }
}
