package financetracker;

import java.time.LocalDate;
import java.util.Objects;
import java.math.BigDecimal;

public abstract class Operation {
    private BigDecimal amount;
    private LocalDate date;
    private String note;
    private final int id;
    private static int counter = 1;

    public Operation(BigDecimal amount, LocalDate date, String note) {
        Objects.requireNonNull(amount, "Amount must not be NULL");
        if(amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        this.amount = amount;
        this.date = Objects.requireNonNull(date, "Date must not be NULL");
        this.note = note;
        this.id = counter++;
    }

    public Operation(BigDecimal amount, String note) {
        this(amount, LocalDate.now(), note);
    }

    public BigDecimal getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getNote() { return note; }
    public int getId() { return id; }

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

    public Expense(BigDecimal amount, String note, Category category) {
        this(amount, LocalDate.now(), note, category);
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

    public Income(BigDecimal amount, String note) {
        this(amount, LocalDate.now(), note);
    }

    @Override
    public String toString() {
        return "Income " + super.toString();
    }
}