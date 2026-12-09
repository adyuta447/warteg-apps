package com.warteg.service;

import com.warteg.dao.UserDao;
import com.warteg.exception.AppException;
import com.warteg.model.User;
import java.sql.SQLException;

/** Bagian: Rizky Awaliyah Marroh */
public class LoginService {

    private static final String DEFAULT_PIN = "1234";

    private final UserDao userDao;
    private User activeUser;

    public LoginService(UserDao userDao) {
        this.userDao = userDao;
    }

    public boolean login(String pin) {
        try {
            User owner = userDao.findOwner().orElse(null);
            if (owner == null) {
                owner = userDao.save(User.withPin("Pemilik", DEFAULT_PIN));
            }
            if (!owner.checkPin(pin)) {
                return false;
            }
            activeUser = owner;
            return true;
        } catch (SQLException e) {
            throw new AppException("Gagal membaca data pengguna", e);
        }
    }

    public User getActiveUser() {
        if (activeUser == null) {
            throw new AppException("Silakan login terlebih dahulu");
        }
        return activeUser;
    }
}
