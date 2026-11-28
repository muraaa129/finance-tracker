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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class DatabaseManager {
    private static final String URL = "jdbc:sqlite:finance.db";

    public void initialize() {
        String sql = """
                CREATE TABLE IF NOT EXISTS Operations (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    type TEXT NOT NULL CHECK(type IN ('INCOME', 'EXPENSE')),
                    amount TEXT NOT NULL,
                    date TEXT NOT NULL,
                    note TEXT,
                    category TEXT
                );
                """;

        try (Connection conn = DriverManager.getConnection(URL); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database schema", e);
        }
    }

    public void addIncome(Income income) {
        Objects.requireNonNull(income, "Income must not be NULL");
        
        String sql = """
                INSERT INTO Operations (type, amount, date, note, category)
                VALUES (?, ?, ?, ?, ?);
                """;

        try(Connection conn = DriverManager.getConnection(URL); 
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, "INCOME");
            pstmt.setString(2, income.getAmount().toPlainString());
            pstmt.setString(3, income.getDate().toString());
            pstmt.setString(4, income.getNote());
            pstmt.setNull(5, Types.NULL);
            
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

    public void addExpense(Expense expense) {
        Objects.requireNonNull(expense, "Expense must not be NULL");

        String sql = """
                INSERT INTO Operations (type, amount, date, note, category)
                VALUES(?, ?, ?, ?, ?);
                """;

        try(Connection conn = DriverManager.getConnection(URL); 
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, "EXPENSE");
            pstmt.setString(2, expense.getAmount().toPlainString());
            pstmt.setString(3, expense.getDate().toString());
            pstmt.setString(4, expense.getNote());
            pstmt.setString(5, expense.getCategory().name());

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

    public List<Operation> getAllOperations() {
        List<Operation> operations = new ArrayList<>();
        String sql = "SELECT id, type, amount, date, note, category FROM Operations ORDER BY id ASC;";

        try (Connection conn = DriverManager.getConnection(URL);
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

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
        } catch (SQLException e) {
            throw new RuntimeException("Failed to load operations from database", e);
        }

        return operations;
    }



}
