package financetracker;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Objects;

public class Account {
    private final String name;
    private BigDecimal balance;
    private final ArrayList<Operation> operations;

    public Account (String name) {
        this.name = name;
        balance = BigDecimal.ZERO;
        operations = new ArrayList<>();
    }

    public void addIncome(Income income) {
        Objects.requireNonNull(income, "Income must not be NULL");
        balance = balance.add(income.getAmount());
        operations.add(income);
    }
    
    public void addExpense(Expense expense) {
        Objects.requireNonNull(expense, "Expense must not be NULL");
        if(balance.compareTo(expense.getAmount()) >= 0) {
            balance = balance.subtract(expense.getAmount());
            operations.add(expense);
        } else {
            throw new IllegalArgumentException("Insufficient balance");
        }
    }

    // getOperations();

    public String getName() { 
        return name; 
    }

    public BigDecimal getBalance() {
        return balance; 
    }
}