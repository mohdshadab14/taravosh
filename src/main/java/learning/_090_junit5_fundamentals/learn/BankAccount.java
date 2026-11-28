package learning._090_junit5_fundamentals.learn;

/** Stateful class under test: used to show lifecycle methods (@BeforeEach etc.). */
public class BankAccount {
    private final String owner;
    private double balance;
    private int transactionCount;

    public BankAccount(String owner, double openingBalance) {
        if (owner == null || owner.isBlank()) {
            throw new IllegalArgumentException("Owner is required");
        }
        if (openingBalance < 0) {
            throw new IllegalArgumentException("Opening balance cannot be negative");
        }
        this.owner = owner;
        this.balance = openingBalance;
    }

    public void deposit(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Deposit must be positive");
        balance += amount;
        transactionCount++;
    }

    public void withdraw(double amount) {
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal must be positive");
        if (amount > balance) {
            throw new InsufficientFundsException("Balance " + balance + " is less than " + amount);
        }
        balance -= amount;
        transactionCount++;
    }

    public String getOwner()         { return owner; }
    public double getBalance()       { return balance; }
    public int getTransactionCount() { return transactionCount; }
}
