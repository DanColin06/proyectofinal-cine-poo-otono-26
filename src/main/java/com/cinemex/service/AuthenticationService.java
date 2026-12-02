package com.cinemex.service;

import com.cinemex.model.Account;
import com.cinemex.model.User;
import com.cinemex.repository.UserRepository;
import com.cinemex.util.PasswordUtils;

import java.sql.SQLException;

public class AuthenticationService {
    private static User currentUser;

    private final UserRepository userRepository = new UserRepository();

    public boolean registerUser(User user, Account account) throws SQLException {
        if (userRepository.emailExists(account.getEmail())) {
            return false;
        }
        userRepository.insert(user, account);
        return true;
    }

    public boolean login(String email, String password) throws SQLException {
        if (email == null || email.isBlank() || password == null || password.isEmpty()) {
            return false;
        }
        User user = userRepository.findByEmail(email);
        if (user == null || !user.getAccount().validateCredentials(email, password)) {
            return false;
        }
        currentUser = user;
        return true;
    }

    public boolean verifySession() {
        return currentUser != null;
    }

    public void logout() {
        currentUser = null;
    }

    public boolean changePassword(String currentPassword, String newPassword) throws SQLException {
        if (!verifySession()) {
            return false;
        }
        Account account = currentUser.getAccount();
        if (!account.validateCredentials(account.getEmail(), currentPassword) || !PasswordUtils.isStrong(newPassword)) {
            return false;
        }
        account.updateCredentials(newPassword);
        userRepository.updatePassword(currentUser);
        return true;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }
}
