package financetracker;

import java.time.YearMonth;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        DatabaseManager dbManager = new DatabaseManager();
        dbManager.initialize();

        int mainAccountId = dbManager.getAccountId("Main Account");
        int depositAccountId = dbManager.getAccountId("Deposit Account");

        Account mainAccount = new Account("Main Account");
        Account depositAccount = new Account("Deposit Account");

        mainAccount.loadOperations(dbManager.getAllOperationsForAccount(mainAccountId));
        depositAccount.loadOperations(dbManager.getAllOperationsForAccount(depositAccountId));

        OperationService mainService = new OperationService(mainAccount, dbManager, mainAccountId);
        OperationService depositService = new OperationService(depositAccount, dbManager, depositAccountId);

        YearMonth november = YearMonth.of(2026, 11);

        // 1. Все операции двух аккаунтов
        System.out.println("=== 1. ВСЕ ОПЕРАЦИИ ДО УДАЛЕНИЯ НОЯБРЯ ===");
        printOperations("Main Account — все операции", mainAccount, mainAccount.getOperations());
        printOperations("Deposit Account — все операции", depositAccount, depositAccount.getOperations());

        // 2. Операции за ноябрь двух аккаунтов
        System.out.println("\n=== 2. ОПЕРАЦИИ ЗА " + november + " ===");
        printOperations("Main Account — " + november, mainAccount, mainAccount.getOperationsForMonth(november));
        printOperations("Deposit Account — " + november, depositAccount, depositAccount.getOperationsForMonth(november));

        // 3. Удаление ноября (БД + список аккаунта)
        System.out.println("\n=== 3. УДАЛЯЕМ АРХИВ ЗА " + november + " ===");
        mainService.deleteArchiveMonth(november);
        depositService.deleteArchiveMonth(november);

        // 4. Снова все операции двух аккаунтов
        System.out.println("\n=== 4. ВСЕ ОПЕРАЦИИ ПОСЛЕ УДАЛЕНИЯ НОЯБРЯ ===");
        printOperations("Main Account — все операции", mainAccount, mainAccount.getOperations());
        printOperations("Deposit Account — все операции", depositAccount, depositAccount.getOperations());
    }

    private static void printOperations(String title, Account account, List<Operation> operations) {
        System.out.println("\n--- " + title + " ---");
        System.out.println("Баланс (в памяти): " + account.getBalance());
        System.out.println("Количество операций: " + operations.size());
        for (Operation op : operations) {
            System.out.println("  " + op);
        }
    }
}