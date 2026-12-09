package com.warteg.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.warteg.dao.DatabaseConnection;
import com.warteg.dao.ItemDao;
import com.warteg.exception.AppException;
import com.warteg.model.Item;
import com.warteg.model.MovementType;
import com.warteg.model.StockMovement;
import com.warteg.model.Transaction;

// Yuta
/** Bagian: Jan Agra Adyuta Harnowo */
public class StockService {

    private static final String PURCHASE_CATEGORY = "Pembelian Barang";

    private final ItemDao itemDao;
    private final TransactionService transactionService;

    public StockService(ItemDao itemDao, TransactionService transactionService) {
        this.itemDao = itemDao;
        this.transactionService = transactionService;
    }

    public Item manageStock(String itemName, MovementType type, int quantity, double purchasePrice,
                            String unit, int minStock) {
        if (quantity <= 0) {
            throw new AppException("Jumlah tidak valid");
        }
        try {
            Optional<Item> existing = itemDao.findByName(itemName);
            Item item;
            if (existing.isPresent()) {
                item = existing.get();
            } else if (type == MovementType.Keluar) {
                throw new AppException("Barang belum terdaftar");
            } else {
                item = addItem(itemName, unit, minStock);
            }
            return recordMovement(item.getId(), type, quantity, purchasePrice);
        } catch (SQLException e) {
            throw new AppException("Pencatatan stok gagal, tidak ada data yang berubah", e);
        }
    }

    public List<Item> getItems() {
        try {
            return itemDao.findAll();
        } catch (SQLException e) {
            throw new AppException("Gagal membaca data barang", e);
        }
    }

    public List<Item> getShoppingList() {
        return getItems().stream().filter(Item::isLowStock).toList();
    }

    private Item addItem(String name, String unit, int minStock) throws SQLException {
        if (name == null || name.isBlank() || unit == null || unit.isBlank()) {
            throw new AppException("Data barang tidak lengkap");
        }
        if (minStock < 0) {
            throw new AppException("Batas minimum tidak valid");
        }
        if (itemDao.findByName(name).isPresent()) {
            throw new AppException("Barang sudah terdaftar");
        }
        return itemDao.save(new Item(0, name.trim(), unit.trim(), 0, minStock));
    }

    private Item recordMovement(int itemId, MovementType type, int quantity, double purchasePrice) throws SQLException {
        Item item = itemDao.findById(itemId).orElseThrow(() -> new AppException("Barang tidak ditemukan"));
        if (quantity <= 0 || purchasePrice < 0) {
            throw new AppException("Jumlah atau harga beli tidak valid");
        }
        if (type == MovementType.Keluar && quantity > item.getStock()) {
            throw new AppException("Stok tidak mencukupi");
        }

        DatabaseConnection db = DatabaseConnection.getInstance();
        db.beginTransaction();
        try {
            Transaction expense = null;
            String note;
            if (type == MovementType.Masuk) {
                item.addStock(quantity);
                note = "Beli " + item.getName() + " " + quantity + " " + item.getUnit();
                if (purchasePrice > 0) {
                    expense = transactionService.recordExpense(purchasePrice, PURCHASE_CATEGORY, note);
                }
            } else {
                item.reduceStock(quantity);
                note = "Pakai " + item.getName() + " " + quantity + " " + item.getUnit();
            }
            itemDao.updateStock(item);
            itemDao.saveMovement(new StockMovement(0, item, expense, LocalDate.now(), type, quantity, note));

            db.commit();
            return item;
        } catch (SQLException | RuntimeException e) {
            db.rollback();
            throw new AppException("Pencatatan stok gagal, tidak ada data yang berubah", e);
        }
    }
}
