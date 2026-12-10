package com.warteg.model;

import java.time.LocalDate;
/** Bagian: Jan Agra Adyuta Harnowo */

public class StockMovement {
    private int id;
    private final Item item;
    private final Transaction transaction;
    private final LocalDate date;
    private final MovementType type;
    private final int quantity;
    private final String note;

    public StockMovement(int id, Item item, Transaction transaction, LocalDate date, MovementType type, int quantity, String note) {
        this.id = id;
        this.item = item;
        this.transaction = transaction;
        this.date = date;
        this.type = type;
        this.quantity = quantity;
        this.note = note;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Item getItem() {
        return item;
    }

    public Transaction getTransaction() {
        return transaction;
    }

    public LocalDate getDate() {
        return date;
    }
    
    public MovementType getType() {
        return type;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getNote() {
        return note;
    }
}
