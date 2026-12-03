package financetracker;

import java.time.YearMonth;
import java.util.Optional;

public class Main {
    public static void main(String[] args) {
        DatabaseManager dbManager = new DatabaseManager();
        dbManager.initialize();

        int mainAccountId = dbManager.getAccountId("Main Account");
        Account mainAccount = new Account("Main Account");
        mainAccount.loadOperations(dbManager.getAllOperationsForAccount(mainAccountId));

        Statistics statistics = new Statistics(mainAccount);
        YearMonth selectedMonth = YearMonth.of(2026, 10);

        Optional<Category> topCategory = statistics.getTopExpenseByCategory(selectedMonth);

        System.out.println("Total income: " + statistics.getTotalIncome(selectedMonth));
        System.out.println("Total expenses: " + statistics.getTotalExpenses(selectedMonth));
        System.out.println("Expenses by category: " + statistics.getExpenseByCategory(selectedMonth));
        System.out.println("Top expense category: " + topCategory.map(Category::getTitle).orElse("None"));
    }
}