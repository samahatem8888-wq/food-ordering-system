public class DrinkItem extends MenuItem {
   private boolean isCold;
   private boolean available;

   public DrinkItem(String name, double price, boolean isCold) {
      this(name, price, isCold, true);
   }

   public DrinkItem(String name, double price, boolean isCold, boolean available) {
      super(name, price);
      this.isCold = isCold;
      this.available = available;
   }

   @Override
   public String getCategory() {
      return "Drink";
   }

   public boolean isCold() {
      return this.isCold;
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
   public String getOrderConfirmation() {
      return this.available
         ? "Order confirmed: " + this.name + " (" + (this.isCold ? "Cold" : "Hot") + ") ($" + String.format("%.2f", this.price) + ")"
         : this.name + " is currently unavailable.";
   }

   @Override
   public String toFileString() {
      return "DRINK," + this.name + "," + this.price + "," + this.isCold + "," + this.available;
   }

   public static DrinkItem fromFileString(String line) {
      try {
         String[] parts = line.split(",");
         String n = parts[1].trim();
         double p = Double.parseDouble(parts[2].trim());
         boolean cold = Boolean.parseBoolean(parts[3].trim());
         boolean avail = parts.length > 4 ? Boolean.parseBoolean(parts[4].trim()) : true;
         return new DrinkItem(n, p, cold, avail);
      } catch (NumberFormatException e) {
         System.out.println("Error parsing DrinkItem: " + line);
         return null;
      }
   }

   @Override
   public String toString() {
      return String.format("[Drink] %s (%s) - $%.2f (%s)", this.name, this.isCold ? "Cold" : "Hot", this.price, this.available ? "Available" : "Unavailable");
   }
}
