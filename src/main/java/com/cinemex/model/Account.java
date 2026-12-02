package com.cinemex.model;

import com.cinemex.util.PasswordUtils;

public class Account {
    private int idAccount;
    private String email;
    private String passwordHash;
    private String salt;
    private boolean active = true;

    public Account() {
    }

    public Account(String email, String passwordHash, String salt, boolean active) {
        this.email = email;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.active = active;
    }

    public static Account create(String email, String plainPassword) {
        Account account = new Account();
        account.email = email.trim().toLowerCase();
        account.updateCredentials(plainPassword);
        return account;
    }

    public boolean validateCredentials(String email, String password) {
        if (email == null || password == null || !active) {
            return false;
        }
        boolean sameEmail = this.email.equalsIgnoreCase(email.trim());
        boolean samePassword = PasswordUtils.hash(salt, password).equals(passwordHash);
        return sameEmail && samePassword;
    }

    public void updateCredentials(String newPassword) {
        this.salt = PasswordUtils.generateSalt();
        this.passwordHash = PasswordUtils.hash(salt, newPassword);
    }

    public int getIdAccount() { return idAccount; }
    public void setIdAccount(int idAccount) { this.idAccount = idAccount; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }

    public String getSalt() { return salt; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
