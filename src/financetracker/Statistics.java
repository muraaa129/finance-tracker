package financetracker;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class Statistics {
    private final Account account;

    public Statistics(Account account) {
        this.account = Objects.requireNonNull(account, "Account must not be NULL");
    }

    public BigDecimal getTotalIncome(YearMonth month) {
        BigDecimal total = BigDecimal.ZERO;

        for(Operation operation : account.getOperationsForMonth(month)) {
            if(operation instanceof Income) {
                total = total.add(operation.getAmount());
            } 
        }

        return total;
    }

    public BigDecimal getTotalExpenses(YearMonth month) {
        BigDecimal total = BigDecimal.ZERO;

        for (Operation operation : account.getOperationsForMonth(month)) {
            if (operation instanceof Expense) {
                total = total.add(operation.getAmount());
            }
        }

        return total;
    }

    public Map<Category, BigDecimal> getExpenseByCategory(YearMonth month) {
        Objects.requireNonNull(month, "Month must not be NULL");

        Map<Category, BigDecimal> expenseByCategory = new HashMap<>();

        for(Operation operation : account.getOperationsForMonth(month)) {
            if(operation instanceof Expense expense) {
                expenseByCategory.merge(expense.getCategory(), expense.getAmount(), BigDecimal::add);
            }
        }

        return Map.copyOf(expenseByCategory);
    }
    
    public void printExpenseByCategory(YearMonth month) {
        Map<Category,BigDecimal> expenses = getExpenseByCategory(month);

        if(expenses.isEmpty()) {
            System.out.println("There is no Expenses for " + month);
            return;
        }

        expenses.forEach((category, amount) -> System.out.println(category + " - " + amount));
    }

    public Optional<Category> getTopExpenseByCategory(YearMonth month) {
        Objects.requireNonNull(month, "Month must not be NULL");
        
        return getExpenseByCategory(month).entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey);
    }
}
