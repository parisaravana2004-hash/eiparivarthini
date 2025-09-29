import java.util.*;

// ======================= OBSERVER PATTERN =======================
interface Observer {
    void update(String stock, double price);
}

class Investor implements Observer {
    private String name;
    public Investor(String name) { this.name = name; }
    public void update(String stock, double price) {
        System.out.println(name + " notified: " + stock + " price changed to " + price);
    }
}

class StockMarket {
    private Map<String, Double> stocks = new HashMap<>();
    private List<Observer> observers = new ArrayList<>();

    public void addObserver(Observer o) { observers.add(o); }
    public void setPrice(String stock, double price) {
        stocks.put(stock, price);
        for (Observer o : observers) o.update(stock, price);
    }
}

// ======================= STRATEGY PATTERN =======================
interface PaymentStrategy {
    void pay(int amount);
}

class CreditCardPayment implements PaymentStrategy {
    public void pay(int amount) { System.out.println("Paid " + amount + " using Credit Card."); }
}

class UpiPayment implements PaymentStrategy {
    public void pay(int amount) { System.out.println("Paid " + amount + " using UPI."); }
}

class PayPalPayment implements PaymentStrategy {
    public void pay(int amount) { System.out.println("Paid " + amount + " using PayPal."); }
}

class Checkout {
    private PaymentStrategy strategy;
    public void setPaymentMethod(PaymentStrategy strategy) { this.strategy = strategy; }
    public void processOrder(int amount) { strategy.pay(amount); }
}

// ======================= SINGLETON PATTERN =======================
class Logger {
    private static Logger instance;
    private Logger() {}
    public static Logger getInstance() {
        if (instance == null) instance = new Logger();
        return instance;
    }
    public void log(String message) {
        System.out.println("[LOG]: " + message);
    }
}

// ======================= FACTORY PATTERN =======================
interface Shape {
    void draw();
}

class Circle implements Shape { public void draw() { System.out.println("Drawing Circle"); } }
class Square implements Shape { public void draw() { System.out.println("Drawing Square"); } }
class Triangle implements Shape { public void draw() { System.out.println("Drawing Triangle"); } }

class ShapeFactory {
    public static Shape getShape(String type) {
        switch(type.toLowerCase()) {
            case "circle": return new Circle();
            case "square": return new Square();
            case "triangle": return new Triangle();
            default: throw new IllegalArgumentException("Unknown shape");
        }
    }
}

// ======================= ADAPTER PATTERN =======================
interface MediaPlayer {
    void play(String fileName);
}

class Mp3Player implements MediaPlayer {
    public void play(String fileName) {
        System.out.println("Playing MP3 file: " + fileName);
    }
}

class AdvancedPlayer {
    public void playMp4(String fileName) {
        System.out.println("Playing MP4 file: " + fileName);
    }
}

class MediaAdapter implements MediaPlayer {
    private AdvancedPlayer advancedPlayer = new AdvancedPlayer();
    public void play(String fileName) {
        advancedPlayer.playMp4(fileName);
    }
}

// ======================= DECORATOR PATTERN =======================
interface Coffee {
    String getDescription();
    double getCost();
}

class BasicCoffee implements Coffee {
    public String getDescription() { return "Basic Coffee"; }
    public double getCost() { return 5.0; }
}

abstract class CoffeeDecorator implements Coffee {
    protected Coffee coffee;
    public CoffeeDecorator(Coffee coffee) { this.coffee = coffee; }
}

class Milk extends CoffeeDecorator {
    public Milk(Coffee coffee) { super(coffee); }
    public String getDescription() { return coffee.getDescription() + ", Milk"; }
    public double getCost() { return coffee.getCost() + 2.0; }
}

class Sugar extends CoffeeDecorator {
    public Sugar(Coffee coffee) { super(coffee); }
    public String getDescription() { return coffee.getDescription() + ", Sugar"; }
    public double getCost() { return coffee.getCost() + 1.0; }
}

// ======================= MAIN PROGRAM =======================
public class DesignPatternDemo {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n===== Design Pattern Demo Menu =====");
            System.out.println("1. Observer Pattern (Stock Alerts)");
            System.out.println("2. Strategy Pattern (Payments)");
            System.out.println("3. Singleton Pattern (Logger)");
            System.out.println("4. Factory Pattern (Shapes)");
            System.out.println("5. Adapter Pattern (Media Player)");
            System.out.println("6. Decorator Pattern (Coffee Shop)");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    StockMarket market = new StockMarket();
                    market.addObserver(new Investor("Alice"));
                    market.addObserver(new Investor("Bob"));
                    market.setPrice("AAPL", 175.5);
                    break;

                case 2:
                    Checkout checkout = new Checkout();
                    checkout.setPaymentMethod(new UpiPayment());
                    checkout.processOrder(500);
                    checkout.setPaymentMethod(new PayPalPayment());
                    checkout.processOrder(1000);
                    break;

                case 3:
                    Logger logger1 = Logger.getInstance();
                    Logger logger2 = Logger.getInstance();
                    logger1.log("Application started.");
                    System.out.println("Both loggers same instance? " + (logger1 == logger2));
                    break;

                case 4:
                    Shape shape1 = ShapeFactory.getShape("circle");
                    shape1.draw();
                    Shape shape2 = ShapeFactory.getShape("square");
                    shape2.draw();
                    break;

                case 5:
                    MediaPlayer player = new Mp3Player();
                    player.play("song.mp3");
                    player = new MediaAdapter();
                    player.play("video.mp4");
                    break;

                case 6:
                    Coffee coffee = new BasicCoffee();
                    System.out.println(coffee.getDescription() + " -> $" + coffee.getCost());
                    coffee = new Milk(coffee);
                    coffee = new Sugar(coffee);
                    System.out.println(coffee.getDescription() + " -> $" + coffee.getCost());
                    break;

                case 0:
                    System.out.println("Exiting... Goodbye!");
                    return;

                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }
}

