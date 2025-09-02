package banking;

import java.math.BigDecimal;

public class Account {
    private final int acNo;
    private final String name;
    private final BigDecimal balance;

    public Account(int acNo, String name, BigDecimal balance) {
        this.acNo = acNo;
        this.name = name;
        this.balance = balance;
    }

    public int getAcNo() { return acNo; }
    public String getName() { return name; }
    public BigDecimal getBalance() { return balance; }
}
