package financetracker;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:finance.db";

    public void initialize() {
        String enableForeignKeysSql = "PRAGMA foreign_keys = ON;";

        String createAccountsSql = """
                CREATE TABLE IF NOT EXISTS Accounts (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL UNIQUE
                );
                """;
        String createOperationsSql = """
                CREATE TABLE IF NOT EXISTS Operations (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    account_id INTEGER NOT NULL,
                    type TEXT NOT NULL CHECK(type IN ('INCOME', 'EXPENSE')),
                    amount TEXT NOT NULL,
                    date TEXT NOT NULL,
                    note TEXT,
                    category TEXT,
                    FOREIGN KEY (account_id) REFERENCES Accounts(id)
                );
                """;
        
        String insertMainAccountSql = "INSERT OR IGNORE INTO Accounts (name) VALUES ('Main Account');";
        String insertDepositAccountSql = "INSERT OR IGNORE INTO Accounts (name) VALUES ('Deposit Account');";

        try (Connection conn = DriverManager.getConnection(URL); Statement stmt = conn.createStatement()) {
            stmt.execute(enableForeignKeysSql);
            stmt.execute(createAccountsSql);
            stmt.execute(createOperationsSql);
            stmt.execute(insertMainAccountSql);
            stmt.execute(insertDepositAccountSql);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database schema", e);
        }
    }

    public int getAccountId(String accountName) {
        if (accountName == null || accountName.isBlank()) {
            throw new IllegalArgumentException("Account name must not be null or blank");
        }

        String sql = "SELECT id FROM Accounts WHERE name = ?;";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, accountName);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                } else {
                    throw new IllegalArgumentException("Account not found: " + accountName);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch account ID for: " + accountName, e);
        }
    }

    public void addIncome(int accountId, Income income) {
        Objects.requireNonNull(income, "Income must not be NULL");
        if (accountId <= 0) {
            throw new IllegalArgumentException("Invalid account ID");
        }
        if (income.getId() != null) {
            throw new IllegalArgumentException("Income is already saved");
        }
        
        String sql = """
                INSERT INTO Operations (account_id, type, amount, date, note, category)
                VALUES (?, ?, ?, ?, ?, ?);
                """;

        try(Connection conn = DriverManager.getConnection(URL); 
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, accountId);
            pstmt.setString(2, "INCOME");
            pstmt.setString(3, income.getAmount().toPlainString());
            pstmt.setString(4, income.getDate().toString());
            pstmt.setString(5, income.getNote());
            pstmt.setNull(6, Types.VARCHAR);
            
            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    income.assignId(generatedId);
                    System.out.println("Generated ID: " + generatedId);
                } else {
                    throw new IllegalStateException("Failed to retrieve generated ID for Income");
                }
            }
        } catch(SQLException e) {
            throw new RuntimeException("Failed to add Income to database", e);
        }
    }

    public void addExpense(int accountId, Expense expense) {
        Objects.requireNonNull(expense, "Expense must not be NULL");
        if (accountId <= 0) {
            throw new IllegalArgumentException("Invalid account ID");
        }
        if (expense.getId() != null) {
            throw new IllegalArgumentException("Expense is already saved");
        }

        String sql = """
                INSERT INTO Operations (account_id, type, amount, date, note, category)
                VALUES(?, ?, ?, ?, ?, ?);
                """;

        try(Connection conn = DriverManager.getConnection(URL); 
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, accountId);
            pstmt.setString(2, "EXPENSE");
            pstmt.setString(3, expense.getAmount().toPlainString());
            pstmt.setString(4, expense.getDate().toString());
            pstmt.setString(5, expense.getNote());
            pstmt.setString(6, expense.getCategory().name());

            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    expense.assignId(generatedId);
                    System.out.println("Generated ID: " + generatedId);
                } else {
                    throw new IllegalStateException("Failed to retrieve generated ID for Expense");
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to add Expense to database", e);
        }
    }

    public List<Operation> getAllOperationsForAccount(int accountId) {
        if (accountId <= 0) {
            throw new IllegalArgumentException("Account ID must be positive");
        }

        List<Operation> operations = new ArrayList<>();
        String sql = """
                SELECT id, type, amount, date, note, category
                FROM Operations
                WHERE account_id = ?
                ORDER BY id ASC;
                """;

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, accountId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String type = rs.getString("type");
                    BigDecimal amount = new BigDecimal(rs.getString("amount"));
                    LocalDate date = LocalDate.parse(rs.getString("date"));
                    String note = rs.getString("note");

                    if ("INCOME".equals(type)) {
                        operations.add(new Income(id, amount, date, note));
                    } else if ("EXPENSE".equals(type)) {
                        String categoryStr = rs.getString("category");
                        if (categoryStr == null || categoryStr.isBlank()) {
                            throw new IllegalStateException("EXPENSE operation is missing category");
                        }
                        Category category = Category.valueOf(categoryStr);
                        operations.add(new Expense(id, amount, date, note, category));
                    } else {
                        throw new IllegalStateException("Unknown operation type in DB: " + type);
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load operations for account id=" + accountId, e);
        }

        return operations;
    }

    public boolean updateIncome(Income income) {
        Objects.requireNonNull(income, "Income must not be NULL");
        if (income.getId() == null) {
            throw new IllegalStateException("Cannot update Income without an assigned ID");
        }

        String sql = """
                UPDATE Operations
                SET amount = ?, date = ?, note = ?
                WHERE id = ? AND type = 'INCOME';
                """;

        try(Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, income.getAmount().toPlainString());
            pstmt.setString(2, income.getDate().toString());
            pstmt.setString(3, income.getNote());
            pstmt.setInt(4, income.getId());

            int updatedRows = pstmt.executeUpdate();
            return updatedRows > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update Income in database", e);
        }
    }

    public boolean updateExpense(Expense expense) {
        Objects.requireNonNull(expense, "Expense must not be NULL");
        if (expense.getId() == null) {
            throw new IllegalStateException("Cannot update Expense without an assigned ID");
        }

        String sql = """
                UPDATE Operations
                SET amount = ?, date = ?, note = ?, category = ?
                WHERE id = ? AND type = 'EXPENSE';
                """;
        try(Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, expense.getAmount().toPlainString());
            pstmt.setString(2, expense.getDate().toString());
            pstmt.setString(3, expense.getNote());
            pstmt.setString(4, expense.getCategory().name());
            pstmt.setInt(5, expense.getId());

            int updatedRows = pstmt.executeUpdate();
            return updatedRows > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update Expense in database", e);
        }
    }

    public boolean deleteOperation(int accountId, int operationId) {
        if(accountId <= 0) {
            throw new IllegalArgumentException("Account ID must be positive");
        }
        if(operationId <= 0) {
            throw new IllegalArgumentException("Operation ID must be positive");
        }

        String sql = """
                DELETE FROM Operations
                WHERE id = ? AND account_id = ?;
                """;
        try(Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, operationId);
            pstmt.setInt(2, accountId);
            int deletedRows = pstmt.executeUpdate();
            return deletedRows > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete operation from database", e);
        }
    }

    // deletes without changing a balance
    public int deleteOperationsForMonth(int accountId, YearMonth month) {
        if (accountId <= 0) {
            throw new IllegalArgumentException("Invalid account ID");
        }
        Objects.requireNonNull(month, "Month must not be NULL");

        LocalDate startDate = month.atDay(1);
        LocalDate endDate = month.plusMonths(1).atDay(1);

        String sql = """
                DELETE FROM Operations
                WHERE account_id = ?
                AND date >= ?
                AND date < ?;
        """;

        try (Connection connection = DriverManager.getConnection(URL);
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, accountId);
            statement.setString(2, startDate.toString());
            statement.setString(3, endDate.toString());

            return statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete monthly operations", e);
        }
    }
}
