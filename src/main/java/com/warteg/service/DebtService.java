package com.warteg.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.warteg.dao.CustomerDao;
import com.warteg.dao.DatabaseConnection;
import com.warteg.dao.DebtDao;
import com.warteg.exception.AppException;
import com.warteg.model.Customer;
import com.warteg.model.Debt;
import com.warteg.model.DebtorSummary;
import com.warteg.model.Payment;
import com.warteg.model.PaymentResult;
import com.warteg.model.Transaction;

/** Bagian: Danar Pramudya */
public class DebtService {

    private static final String PAYMENT_CATEGORY = "Pembayaran Utang";

    private final CustomerDao customerDao;
    private final DebtDao debtDao;
    private final TransactionService transactionService;

    public DebtService(CustomerDao customerDao, DebtDao debtDao, TransactionService transactionService) {
        this.customerDao = customerDao;
        this.debtDao = debtDao;
        this.transactionService = transactionService;
    }

    public double recordDebt(String customerName, String phone, double amount, LocalDate dueDate, String note) {
        if (amount <= 0) {
            throw new AppException("Nominal utang harus lebih dari 0");
        }
        try {
            DatabaseConnection db = DatabaseConnection.getInstance();
            db.beginTransaction();
            try {
                Customer customer = findOrCreateCustomer(customerName, phone);
                debtDao.save(new Debt(customer, amount, dueDate, note));
                db.commit();
                return debtDao.totalRemaining(customer.getId());
            } catch (SQLException | RuntimeException e) {
                db.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new AppException("Utang gagal disimpan, tidak ada data yang berubah", e);
        }
    }

    public PaymentResult payDebt(String customerName, double amount) {
        if (amount <= 0) {
            throw new AppException("Nominal pembayaran tidak valid");
        }
        try {
            Customer customer = customerDao.findByName(customerName)
                    .orElseThrow(() -> new AppException("Pelanggan tidak ditemukan"));
            List<Debt> debts = debtDao.findUnpaidOldestFirst(customer.getId());
            if (debts.isEmpty()) {
                throw new AppException("Pelanggan tidak memiliki utang");
            }

            double paid = savePayment(customer, debts, amount);
            double change = amount - paid;
            return new PaymentResult(paid, change, debtDao.totalRemaining(customer.getId()));
        } catch (SQLException e) {
            throw new AppException("Pembayaran gagal, tidak ada data yang berubah", e);
        }
    }

    public List<DebtorSummary> getDebtors() {
        try {
            return debtDao.findDebtors();
        } catch (SQLException e) {
            throw new AppException("Gagal membaca daftar utang", e);
        }
    }

    public List<Debt> getDueDebts() {
        try {
            return debtDao.findAllUnpaid().stream().filter(Debt::isDue).toList();
        } catch (SQLException e) {
            throw new AppException("Gagal membaca utang jatuh tempo", e);
        }
    }

    public List<Customer> getCustomers() {
        try {
            return customerDao.findAll();
        } catch (SQLException e) {
            throw new AppException("Gagal membaca data pelanggan", e);
        }
    }

    private Customer findOrCreateCustomer(String name, String phone) throws SQLException {
        if (name == null || name.isBlank()) {
            throw new AppException("Nama pelanggan tidak boleh kosong");
        }
        Optional<Customer> existing = customerDao.findByName(name);
        if (existing.isPresent()) {
            return existing.get();
        }
        return customerDao.save(new Customer(0, name, phone));
    }

    private double savePayment(Customer customer, List<Debt> debts, double amount) throws SQLException {
        DatabaseConnection db = DatabaseConnection.getInstance();
        db.beginTransaction();
        try {
            double paid = 0;
            for (Debt debt : debts) {
                if (paid == amount) {
                    break;
                }
                paid += debt.pay(amount - paid);
                debtDao.update(debt);
            }

            Transaction income = transactionService.recordIncome(paid, PAYMENT_CATEGORY,
                    "Pembayaran utang " + customer.getName());
            debtDao.savePayment(new Payment(0, customer, income, LocalDate.now(), paid));

            db.commit();
            return paid;
        } catch (SQLException | RuntimeException e) {
            db.rollback();
            throw new AppException("Pembayaran gagal, tidak ada data yang berubah", e);
        }
    }
}
