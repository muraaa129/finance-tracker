package financetracker;

import java.time.LocalDate;
import java.util.Objects;
import java.math.BigDecimal;

public class OperationService {
    private final Account account;

    public OperationService(Account account) {
        this.account = Objects.requireNonNull(account, "Account must not be NULL");
    }

    public void addIncome(BigDecimal amount, LocalDate date, String note) {
        Income income = new Income(amount, date, note);
        account.addIncome(income);
    }

    public void addExpense(BigDecimal amount, LocalDate date, String note, Category category) {
        Expense expense = new Expense(amount, date, note, category);
        account.addExpense(expense);
    }

    public void editIncome(int id, BigDecimal newAmount, LocalDate newDate, String newNote) {
        Objects.requireNonNull(newAmount, "Amount must not be NULL");
        if (newAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        Objects.requireNonNull(newDate, "Date must not be NULL");

        Operation operation = account.findOperationById(id);
        if (!(operation instanceof Income income)) {
            throw new IllegalArgumentException("Operation is not an Income");
        }
        account.editIncome(income, newAmount, newDate, newNote);
    }

    public void editExpense(int id, BigDecimal newAmount, LocalDate newDate, String newNote, Category newCategory) {
        Objects.requireNonNull(newAmount, "Amount must not be NULL");
        if (newAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        Objects.requireNonNull(newDate, "Date must not be NULL");
        Objects.requireNonNull(newCategory, "Category must not be NULL");
        
        Operation operation = account.findOperationById(id);
        if (!(operation instanceof Expense expense)) {
            throw new IllegalArgumentException("Operation is not an Expense");
        }
        account.editExpense(expense, newAmount, newDate, newNote, newCategory);
    }
}
