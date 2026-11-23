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

}
