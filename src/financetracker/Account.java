package financetracker;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Account {
    private final String name;
    private BigDecimal balance;
    private final List<Operation> operations;

    public Account (String name) {
        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("Account name must not be NULL");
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

    public void editIncome(Income income, BigDecimal newAmount, LocalDate newDate, String newNote) {
        Objects.requireNonNull(income, "Income must not be NULL");
        Objects.requireNonNull(newAmount, "Amount must not be NULL");
        if (newAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        Objects.requireNonNull(newDate, "Date must not be NULL");
        if (!operations.contains(income)) {
            throw new IllegalArgumentException("Income does not belong to this account");
        }

        BigDecimal oldAmount = income.getAmount();
        BigDecimal difference = newAmount.subtract(oldAmount);
        BigDecimal newBalance = balance.add(difference);

        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        balance = newBalance;
        income.setAmount(newAmount);
        income.setDate(newDate);
        income.setNote(newNote);
    }

    public void editExpense(Expense expense, BigDecimal newAmount, LocalDate newDate, String newNote, Category newCategory) {
        Objects.requireNonNull(expense, "Expense must not be NULL");
        Objects.requireNonNull(newAmount, "Amount must not be NULL");
        if (newAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        Objects.requireNonNull(newDate, "Date must not be NULL");
        Objects.requireNonNull(newCategory, "Category must not be NULL");
        if (!operations.contains(expense)) {
            throw new IllegalArgumentException("Expense does not belong to this account");
        }

        BigDecimal oldAmount = expense.getAmount();
        BigDecimal difference = newAmount.subtract(oldAmount);
        BigDecimal newBalance = balance.subtract(difference);

        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }

        balance = newBalance;
        expense.setAmount(newAmount);
        expense.setDate(newDate);
        expense.setNote(newNote);
        expense.setCategory(newCategory);
    }

    public void validateIncomeEdit(Income income, BigDecimal newAmount) {
        Objects.requireNonNull(income, "Income must not be NULL");
        Objects.requireNonNull(newAmount, "Amount must not be NULL");

        if (newAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        if (!operations.contains(income)) {
            throw new IllegalArgumentException("Income does not belong to this account");
        }

        BigDecimal difference = newAmount.subtract(income.getAmount());
        BigDecimal newBalance = balance.add(difference);

        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }
    }

    public void validateExpenseEdit(Expense expense, BigDecimal newAmount) {
        Objects.requireNonNull(expense, "Expense must not be NULL");
        Objects.requireNonNull(newAmount, "Amount must not be NULL");

        if (newAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        if (!operations.contains(expense)) {
            throw new IllegalArgumentException("Expense does not belong to this account");
        }

        BigDecimal difference = newAmount.subtract(expense.getAmount());
        BigDecimal newBalance = balance.subtract(difference);

        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }
    }

    public void validateAddExpense(Expense expense) {
        Objects.requireNonNull(expense, "Expense must not be NULL");

        if (balance.compareTo(expense.getAmount()) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }
    }

    public void loadOperations(List<Operation> loadedOperations) {
        Objects.requireNonNull(loadedOperations, "Operations must not be NULL");

        if (!operations.isEmpty()) {
            throw new IllegalStateException("Account already contains operations");
        }

        BigDecimal loadedBalance = BigDecimal.ZERO;

        for (Operation operation : loadedOperations) {
            Objects.requireNonNull(operation, "Operation must not be NULL");

            if (operation instanceof Income) {
                loadedBalance = loadedBalance.add(operation.getAmount());
            } 
            else if (operation instanceof Expense) {
                loadedBalance = loadedBalance.subtract(operation.getAmount());
            }
            else {
                throw new IllegalArgumentException("Unknown operation type");
            }
        }

        operations.addAll(loadedOperations);
        balance = loadedBalance;
    }

    public void removeOperation(int id) {
        Operation operation = findOperationById(id);

        if (operation instanceof Income) {
            balance = balance.subtract(operation.getAmount());
        } else if(operation instanceof Expense) {
            balance = balance.add(operation.getAmount());
        } else {
            throw new IllegalArgumentException("Unknown operation type");
        }

        operations.remove(operation);
    }

    public Operation findOperationById(int id) {
        for(Operation operation: operations) {
            if(operation.getId() == id)
                return operation;
        }
        throw new IllegalArgumentException("Operation with such ID does not exist");
    }

    public List<Operation> getOperations() {
        return List.copyOf(operations);
    }

    // deletes without changing a balance
    public void removeOperationsForMonth(YearMonth month) {
        Objects.requireNonNull(month, "Month must not be NULL");

        operations.removeIf(operation ->
            YearMonth.from(operation.getDate()).equals(month)
        );
    }

    public List<Operation> getOperationsForMonth(YearMonth month) {
        Objects.requireNonNull(month, "Month must not be NULL");

        List<Operation> monthlyOperations = new ArrayList<>();

        for(Operation operation: operations) {
            if(YearMonth.from(operation.getDate()).equals(month)) {
                monthlyOperations.add(operation);
            }
        }

        return List.copyOf(monthlyOperations);
    }

    public String getName() { 
        return name; 
    }

    public BigDecimal getBalance() {
        return balance; 
    }
}