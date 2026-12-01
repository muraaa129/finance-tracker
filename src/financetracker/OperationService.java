package financetracker;

import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.util.Objects;
import java.math.BigDecimal;

public class OperationService {
    private final Account account;
    private final DatabaseManager databaseManager;
    private final int accountId;

    public OperationService(Account account, DatabaseManager databaseManager, int accountId) {
        this.account = Objects.requireNonNull(account, "Account must not be NULL");
        this.databaseManager = Objects.requireNonNull(databaseManager, "DatabaseManager must not be NULL");

        if (accountId <= 0) {
            throw new IllegalArgumentException("Invalid account ID");
        }
        this.accountId = accountId;
    }

    public void addIncome(BigDecimal amount, LocalDate date, String note) {
        Income income = new Income(amount, date, note);

        databaseManager.addIncome(accountId, income);
        account.addIncome(income);
    }

    public void addExpense(BigDecimal amount, LocalDate date, String note, Category category) {
        Expense expense = new Expense(amount, date, note, category);

        account.validateAddExpense(expense);

        databaseManager.addExpense(accountId, expense);
        account.addExpense(expense);
    }

    public void editIncome(int id, BigDecimal newAmount, LocalDate newDate, String newNote) {
        Objects.requireNonNull(newAmount, "Amount must not be NULL");
        Objects.requireNonNull(newDate, "Date must not be NULL");

        Operation operation = account.findOperationById(id);

        if (!(operation instanceof Income income)) {
            throw new IllegalArgumentException("Operation is not an Income");
        }

        account.validateIncomeEdit(income, newAmount);

        boolean updated = databaseManager.updateIncome(
            new Income(id, newAmount, newDate, newNote)
        );

        if (!updated) {
            throw new IllegalArgumentException("Failed to update Income in database");
        }

        account.editIncome(income, newAmount, newDate, newNote);
    }

    public void editExpense(int id, BigDecimal newAmount, LocalDate newDate, String newNote, Category newCategory) {
        Objects.requireNonNull(newAmount, "Amount must not be NULL");
        Objects.requireNonNull(newDate, "Date must not be NULL");
        Objects.requireNonNull(newCategory, "Category must not be NULL");

        Operation operation = account.findOperationById(id);

        if (!(operation instanceof Expense expense)) {
            throw new IllegalArgumentException("Operation is not an Expense");
        }

        account.validateExpenseEdit(expense, newAmount);

        boolean updated = databaseManager.updateExpense(
            new Expense(id, newAmount, newDate, newNote, newCategory)
        );

        if (!updated) {
            throw new IllegalArgumentException("Failed to update Expense in database");
        }

        account.editExpense(expense, newAmount, newDate, newNote, newCategory);
    }

    public void deleteOperation(int id) {
        account.findOperationById(id);

        boolean deleted = databaseManager.deleteOperation(accountId, id);
        
        if(!deleted) {
            throw new IllegalArgumentException("Failed to delete operation from database");
        }

        account.removeOperation(id);
    }

    public void deleteArchiveMonth(YearMonth month) {
        Objects.requireNonNull(month, "Month must not be NULL");

        // delete from db
        databaseManager.deleteOperationsForMonth(accountId, month);
        // delete from account (list<>)
        account.removeOperationsForMonth(month);
    }
}
