import java.util.*;
import java.time.LocalDateTime;

class Stock {
    private String symbol;
    private String name;
    private double currentPrice;

    public Stock(String symbol, String name, double currentPrice) {
        this.symbol = symbol;
        this.name = name;
        this.currentPrice = currentPrice;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getName() {
        return name;
    }

    public double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(double currentPrice) {
        this.currentPrice = currentPrice;
    }

    @Override
    public String toString() {
        return symbol + " - " + name + " : $" + String.format("%.2f", currentPrice);
    }
}

class Market {
    private Map<String, Stock> stocks = new HashMap<>();

    public void addStock(Stock stock) {
        stocks.put(stock.getSymbol(), stock);
    }

    public Stock getStock(String symbol) {
        return stocks.get(symbol);
    }

    public void displayMarket() {
        System.out.println("===== MARKET DATA =====");
        for (Stock s : stocks.values()) {
            System.out.println(s);
        }
        System.out.println("=======================");
    }

    public void simulatePriceChanges() {
        for (Stock s : stocks.values()) {
            double oldPrice = s.getCurrentPrice();
            double change = (Math.random() - 0.5) * 2; // -1 to +1
            double newPrice = Math.max(1, oldPrice + change);
            s.setCurrentPrice(newPrice);
        }
    }
}

enum TransactionType {
    BUY,
    SELL
}

class Transaction {
    private String stockSymbol;
    private int quantity;
    private double price;
    private TransactionType type;
    private LocalDateTime timestamp;

    public Transaction(String stockSymbol, int quantity, double price, TransactionType type) {
        this.stockSymbol = stockSymbol;
        this.quantity = quantity;
        this.price = price;
        this.type = type;
        this.timestamp = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return timestamp + " - " + type + " " + quantity + " of " + stockSymbol + " @ $" + String.format("%.2f", price);
    }
}

class Portfolio {
    private double cashBalance;
    private Map<String, Integer> holdings;
    private List<Transaction> transactions;

    public Portfolio(double initialCash) {
        this.cashBalance = initialCash;
        this.holdings = new HashMap<>();
        this.transactions = new ArrayList<>();
    }

    public double getCashBalance() {
        return cashBalance;
    }

    public Map<String, Integer> getHoldings() {
        return holdings;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public boolean buyStock(String symbol, int quantity, Market market) {
        Stock stock = market.getStock(symbol);
        if (stock == null) {
            System.out.println("Stock symbol not found.");
            return false;
        }

        double cost = stock.getCurrentPrice() * quantity;
        if (cost > cashBalance) {
            System.out.println("Not enough cash. Need $" + String.format("%.2f", cost)
                    + " but have $" + String.format("%.2f", cashBalance));
            return false;
        }

        cashBalance -= cost;
        holdings.put(symbol, holdings.getOrDefault(symbol, 0) + quantity);
        transactions.add(new Transaction(symbol, quantity, stock.getCurrentPrice(), TransactionType.BUY));

        System.out.println("Bought " + quantity + " of " + symbol);
        return true;
    }

    public boolean sellStock(String symbol, int quantity, Market market) {
        Stock stock = market.getStock(symbol);
        if (stock == null) {
            System.out.println("Stock symbol not found.");
            return false;
        }

        int owned = holdings.getOrDefault(symbol, 0);
        if (quantity > owned) {
            System.out.println("Not enough shares to sell. You own " + owned);
            return false;
        }

        double revenue = stock.getCurrentPrice() * quantity;
        cashBalance += revenue;

        int remaining = owned - quantity;
        if (remaining == 0) {
            holdings.remove(symbol);
        } else {
            holdings.put(symbol, remaining);
        }

        transactions.add(new Transaction(symbol, quantity, stock.getCurrentPrice(), TransactionType.SELL));
        System.out.println("Sold " + quantity + " of " + symbol);
        return true;
    }

    public double getPortfolioValue(Market market) {
        double value = cashBalance;
        for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
            Stock stock = market.getStock(entry.getKey());
            if (stock != null) {
                value += stock.getCurrentPrice() * entry.getValue();
            }
        }
        return value;
    }

    public void printPortfolio(Market market) {
        System.out.println("===== PORTFOLIO =====");
        System.out.println("Cash: $" + String.format("%.2f", cashBalance));
        System.out.println("Holdings:");
        if (holdings.isEmpty()) {
            System.out.println("  No stocks.");
        } else {
            for (Map.Entry<String, Integer> entry : holdings.entrySet()) {
                Stock stock = market.getStock(entry.getKey());
                double price = (stock != null) ? stock.getCurrentPrice() : 0.0;
                System.out.println("  " + entry.getKey() + " - " + entry.getValue()
                        + " shares @ $" + String.format("%.2f", price));
            }
        }
        System.out.println("Total Portfolio Value: $" + String.format("%.2f", getPortfolioValue(market)));
        System.out.println("=====================");
    }

    public void printTransactionHistory() {
        System.out.println("===== TRANSACTION HISTORY =====");
        if (transactions.isEmpty()) {
            System.out.println("No transactions yet.");
        } else {
            for (Transaction t : transactions) {
                System.out.println(t);
            }
        }
        System.out.println("================================");
    }
}

class User {
    private String username;
    private Portfolio portfolio;

    public User(String username, double initialCash) {
        this.username = username;
        this.portfolio = new Portfolio(initialCash);
    }

    public String getUsername() {
        return username;
    }

    public Portfolio getPortfolio() {
        return portfolio;
    }
}

public class TradingApp {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        Market market = new Market();
        market.addStock(new Stock("AAPL", "Apple Inc.", 180.0));
        market.addStock(new Stock("GOOG", "Alphabet Inc.", 2900.0));
        market.addStock(new Stock("TSLA", "Tesla Inc.", 250.0));
        market.addStock(new Stock("INFY", "Infosys Ltd.", 1500.0));

        System.out.print("Enter your username: ");
        String username = sc.nextLine();
        User user = new User(username, 10000.0);

        int choice;
        do {
            System.out.println("\n===== STOCK TRADING PLATFORM =====");
            System.out.println("1. View Market");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio");
            System.out.println("5. View Transaction History");
            System.out.println("6. Simulate Price Changes");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            while (!sc.hasNextInt()) {
                System.out.print("Enter a valid number: ");
                sc.next();
            }
            choice = sc.nextInt();
            sc.nextLine(); 

            switch (choice) {
                case 1:
                    market.displayMarket();
                    break;
                case 2:
                    System.out.print("Enter stock symbol to buy: ");
                    String buySymbol = sc.nextLine().toUpperCase();
                    System.out.print("Enter quantity: ");
                    int buyQty = sc.nextInt();
                    sc.nextLine();
                    user.getPortfolio().buyStock(buySymbol, buyQty, market);
                    break;
                case 3:
                    System.out.print("Enter stock symbol to sell: ");
                    String sellSymbol = sc.nextLine().toUpperCase();
                    System.out.print("Enter quantity: ");
                    int sellQty = sc.nextInt();
                    sc.nextLine();
                    user.getPortfolio().sellStock(sellSymbol, sellQty, market);
                    break;
                case 4:
                    user.getPortfolio().printPortfolio(market);
                    break;
                case 5:
                    user.getPortfolio().printTransactionHistory();
                    break;
                case 6:
                    market.simulatePriceChanges();
                    System.out.println("Prices updated.");
                    break;
                case 0:
                    System.out.println("Exiting... Goodbye " + user.getUsername() + "!");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 0);

        sc.close();
    }
}

