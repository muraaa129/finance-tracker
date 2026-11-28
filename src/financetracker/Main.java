package financetracker;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        DatabaseManager dbManager = new DatabaseManager();
        dbManager.initialize();

        List<Operation> operations = dbManager.getAllOperations();
        System.out.println("Загружено операций: " + operations.size());
        for (Operation op : operations) {
            System.out.println(op);
        }
    }
}