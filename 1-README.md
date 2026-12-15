# Food Ordering System (Java Swing + Sockets)

A small desktop restaurant ordering app in plain Java. An admin panel manages the menu, a
socket server serves it, and a client GUI lets a customer browse the menu, build a cart and
check out.

![Admin panel](admin-panel.png)

## How it works

| Class | Role |
| --- | --- |
| `Main` | Starts the server on a daemon thread, then opens the admin panel |
| `Server` | Listens on TCP port 12345, one `ClientHandler` per connection (pool of 10) |
| `ClientHandler` | Speaks the line-based protocol, keeps the cart and running total for one client |
| `AdminGUI` | Swing admin panel: add food and drinks, toggle availability, remove items, reload from file |
| `ClientGUI` | Swing customer panel: menu list, cart list, running total, checkout receipt |
| `FileManager` | Reads and writes `menu.txt` in the working directory |
| `MenuItem` | Abstract base: name, price, category, availability |
| `FoodItem` / `DrinkItem` | Menu item types (`DrinkItem` also carries hot/cold) |
| `Orderadble` | Interface both item types implement: availability plus an order confirmation string |

## Requirements

- A JDK. The recovered class files targeted Java 26, and the sources compile and run on JDK 26.
  `javac` is only needed to rebuild; `java` alone runs the compiled classes.

## Build

```bash
mkdir -p out
javac -d out src/*.java
```

## Run

```bash
cp menu.sample.txt menu.txt     # starter menu; the app writes back to menu.txt

java -cp out Main               # server + admin panel
java -cp out ClientGUI          # customer window, connects to localhost:12345
```

The three entry points also run on their own: `Server`, `AdminGUI`, `ClientGUI`.

## Menu file format

One item per line, comma separated, in `menu.txt` next to the running process:

```
FOOD,Cheeseburger,5.50,true
DRINK,Cola,1.50,true,true
```

`FOOD,name,price,available` and `DRINK,name,price,isCold,available`.

## Protocol

Line-based text over TCP. On connect the server sends:

```
=== MENU ===
0: [Food] Cheeseburger - $5.50 (Available)
...
END_OF_MENU
```

Then the client sends one command per line:

| Command | Reply |
| --- | --- |
| `<index>` | `ADDED:<confirmation> \| Cart total: $x` / `UNAVAILABLE:...` / `ERROR:...` |
| `VIEW_CART` | `CART_START`, entries, `CART_TOTAL:x`, `CART_END`, or `CART_EMPTY` |
| `CHECKOUT` | `CHECKOUT_START`, entries, `CHECKOUT_TOTAL:x`, `CHECKOUT_END`, or `CHECKOUT_EMPTY` |
| `CLEAR_CART` | `Cart cleared.` |
| `quit` | `Goodbye! Total charged: $x` |

## About the source

The original `.java` files were lost and only the compiled `.class` files survived. The sources
in `src/` were recovered by decompiling those classes (Vineflower 1.12) and then cleaned up
mechanically: Swing constants instead of magic numbers and strings (`BorderLayout.CENTER`,
`JFrame.EXIT_ON_CLOSE`, `TitledBorder.CENTER`), unused catch variables renamed, generated
parameter and local names replaced with meaningful ones, and a hard-coded port replaced with the
existing `PORT` constant. No logic was changed. The interface name `Orderadble` is spelled the
way it was in the original build.

## Known limitations

- The cart lives in server memory per connection. `ClientGUI`'s "Remove Item" clears the server
  cart and asks you to re-add the remaining items, because the protocol has no remove-one-item
  command.
- Prices are `double`, which is fine for a class project and wrong for real money.
- No authentication: the admin panel and the customer client talk to the same unauthenticated
  server on port 12345.
