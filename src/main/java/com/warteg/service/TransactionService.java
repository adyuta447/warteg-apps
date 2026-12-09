package com.warteg.service;

import com.warteg.dao.TransactionDao;
import com.warteg.exception.AppException;
import com.warteg.model.Expense;
import com.warteg.model.Income;
import com.warteg.model.Transaction;
import com.warteg.model.User;
import java.sql.SQLException;
import java.time.LocalDate;

/** Bagian: Dinda Aulia */
public class TransactionService {

    private final TransactionDao transactionDao;
    private final LoginService loginService;

    public TransactionService(TransactionDao transactionDao, LoginService loginService) {
        this.transactionDao = transactionDao;
        this.loginService = loginService;
    }

    public Transaction recordIncome(double amount, String category, String note) {
        User user = loginService.getActiveUser();
        return save(new Income(0, LocalDate.now(), amount, category, note, user));
    }

    public Transaction recordExpense(double amount, String category, String note) {
        User user = loginService.getActiveUser();
        return save(new Expense(0, LocalDate.now(), amount, category, note, user));
    }

    private Transaction save(Transaction transaction) {
        try {
            return transactionDao.save(transaction);
        } catch (SQLException e) {
            throw new AppException("Transaksi gagal disimpan", e);
        }
    }
}
