package financetracker;

import java.time.LocalDate;
import java.util.Objects;
import java.math.BigDecimal;

public abstract class Operation {
    private final BigDecimal amount;
    private final LocalDate date;
    private final String note;

    public Operation(BigDecimal amount, LocalDate date, String note) {
        Objects.requireNonNull(amount, "Amount must not be NULL");
        if(amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        this.amount = amount;
        this.date = Objects.requireNonNull(date, "Date must not be NULL");
        this.note = note;
    }

    public Operation(BigDecimal amount, String note) {
        this(amount, LocalDate.now(), note);
    }

    public BigDecimal getAmount() {
        return amount;
    }
    public LocalDate getDate() {
        return date;
    }
    public String getNote() {
        return note;
    }

    @Override
    public String toString() {
        String notePart = (note == null || note.isBlank()) ? "" : " | " + note;
        return date + " | " + amount + " | " + notePart;
    }
}

class Expense extends Operation {
    private final Category category;

    public Expense(BigDecimal amount, LocalDate date, String note, Category category) {
        super(amount, date, note);
        this.category = Objects.requireNonNull(category, "Category must not be NULL");
    }

    public Expense(BigDecimal amount, String note, Category category) {
        this(amount, LocalDate.now(), note, category);
    }

    public Category getCategory() {
        return category;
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