
package financetracker;

public class Main {
    public static void main(String[] args) {

        // 1. Initialize database
        DatabaseManager databaseManager = new DatabaseManager();
        databaseManager.initialize();

        // 2. Get account IDs from database
        int mainAccountId = databaseManager.getAccountId("Main Account");
        int depositAccountId = databaseManager.getAccountId("Deposit Account");

        // 3. Create Account objects
        Account mainAccount = new Account("Main Account");
        Account depositAccount = new Account("Deposit Account");

        // 4. Load operations from database
        mainAccount.loadOperations(
            databaseManager.getAllOperationsForAccount(mainAccountId)
        );

        depositAccount.loadOperations(
            databaseManager.getAllOperationsForAccount(depositAccountId)
        );

        // 5. Create OperationService objects
        OperationService mainAccountService =
            new OperationService(mainAccount, databaseManager, mainAccountId);

        OperationService depositAccountService =
            new OperationService(depositAccount, databaseManager, depositAccountId);

        

        // 6. Display account information
        System.out.println("=== Main Account ===");
        System.out.println("Balance: " + mainAccount.getBalance());
        System.out.println("Operations: " + mainAccount.getOperations().size());

        System.out.println("\n=== Deposit Account ===");
        System.out.println("Balance: " + depositAccount.getBalance());
        System.out.println("Operations: " + depositAccount.getOperations().size());
    }
}
