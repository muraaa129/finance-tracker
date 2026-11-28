package financetracker;

import java.time.LocalDate;
import java.util.Objects;
import java.math.BigDecimal;

public abstract class Operation {
    private Integer id;
    private BigDecimal amount;
    private LocalDate date;
    private String note;

    public Operation(BigDecimal amount, LocalDate date, String note) {
        this.id = null;
        
        this.amount = Objects.requireNonNull(amount, "Amount must not be NULL");
        if (this.amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        this.date = Objects.requireNonNull(date, "Date must not be NULL");
        this.note = note;
    }

    public Operation(int id, BigDecimal amount, LocalDate date, String note) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be positive");
        }
        this.id = id;

        this.amount = Objects.requireNonNull(amount, "Amount must not be NULL");
        if (this.amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        this.date = Objects.requireNonNull(date, "Date must not be null");
        this.note = note;
    }

    public BigDecimal getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getNote() { return note; }
    public Integer getId() { return id; }

    public void setAmount(BigDecimal amount) {
        Objects.requireNonNull(amount, "Amount must not be NULL");
        if(amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        this.amount = amount;
    }
    public void setDate(LocalDate date) { 
        this.date = Objects.requireNonNull(date, "Date must not be NULL");

    }
    public void setNote(String note) { 
        this.note = note; 
    }

    void assignId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be positive");
        }
        if (this.id != null) {
            throw new IllegalStateException("ID is already assigned");
        }
        this.id = id;
    }

    @Override
    public String toString() {
        String notePart = (note == null || note.isBlank()) ? "" : " | " + note;
        return "#" + id + " | " + date + " | " + amount + notePart;
    }
}

class Expense extends Operation {
    private Category category;

    public Expense(BigDecimal amount, LocalDate date, String note, Category category) {
        super(amount, date, note);
        this.category = Objects.requireNonNull(category, "Category must not be NULL");
    }

    public Expense(int id, BigDecimal amount, LocalDate date, String note, Category category) {
        super(id, amount, date, note);
        this.category = Objects.requireNonNull(category, "Category must not be NULL");
    }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { 
        this.category = Objects.requireNonNull(category, "Category must not be NULL"); 
    }

    @Override
    public String toString() {
        return "Expense [" + category.getTitle() + "] " + super.toString();
    }
}

class Income extends Operation {
    public Income(BigDecimal amount, LocalDate date, String note) {
        super(amount, date, note);
    }

    public Income(int id, BigDecimal amount, LocalDate date, String note) {
        super(id, amount, date, note);
    }

    @Override
    public String toString() {
        return "Income " + super.toString();
    }
}