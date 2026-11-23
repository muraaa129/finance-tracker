package financetracker;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Account {
    private final String name;
    private BigDecimal balance;
    private final List<Operation> operations;

    public Account (String name) {
        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name must not be NULL");
        }
        this.name = name;
        balance = BigDecimal.ZERO;
        operations = new ArrayList<>();
    }

    public void addIncome(Income income) {
        Objects.requireNonNull(income, "Income must not be empty or NULL");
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

    public List<Operation> getOperations() {
        return List.copyOf(operations);
    }

    public String getName() { 
        return name; 
    }

    public BigDecimal getBalance() {
        return balance; 
    }
}