package com.warteg.model;

import com.warteg.exception.AppException;

/** Bagian: Danar Pramudya */
public class Customer {

    private int id;
    private String name;
    private final String phone;

    public Customer(int id, String name, String phone) {
        this.id = id;
        setName(name);
        this.phone = phone;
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

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new AppException("Nama pelanggan tidak boleh kosong");
        }
        this.name = name.trim();
    }

    public String getPhone() {
        return phone;
    }
}
