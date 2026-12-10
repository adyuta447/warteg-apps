package com.warteg.model;

import com.warteg.exception.AppException;
/** Bagian: Jan Agra Adyuta Harnowo */

public class Item {
    private int id;
    private final String name;
    private int stock;
    private final String unit;
    private final int minStock;

    public Item(int id, String name, String unit, int stock, int minStock) {
        this.id = id;
        this.name = name;
        this.unit = unit;
        this.stock = stock;
        this.minStock = minStock;
    }

    public void addStock(int quantity) {
        stock += quantity;
    }

    public void reduceStock(int quantity) {
        if (quantity > stock) {
            throw new AppException("Stock Tidak cukup bro...");
        } 
        stock -= quantity;
    }

    public boolean isLowStock() {
        return stock <= minStock;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public String getUnit() {
        return unit;
    }

    public int getStock() {
        return stock;
    }

    public int getMinStock() {
        return minStock;
    }
}
