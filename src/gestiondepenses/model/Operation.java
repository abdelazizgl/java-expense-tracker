package gestiondepenses.model;

import java.time.LocalDate;

public class Operation {
    // ✅ Unique ID for edit/delete
    private long id;

    // ✅ Not final anymore (so we can edit)
    private LocalDate date;
    private OperationType type;
    private Category category;
    private double amount;
    private String note;

    // New constructor (id known)
    public Operation(long id, LocalDate date, OperationType type, Category category, double amount, String note) {
        this.id = id;
        this.date = date;
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.note = note;
    }

    // Backward constructor (id assigned later by StorageService)
    public Operation(LocalDate date, OperationType type, Category category, double amount, String note) {
        this(0L, date, type, category, amount, note);
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public OperationType getType() { return type; }
    public void setType(OperationType type) { this.type = type; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}
