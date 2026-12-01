package com.cinemex.model;

import com.cinemex.util.PasswordUtils;

/**
 * Cuenta (UML Entrega 1). Administra las credenciales del usuario.
 * La contraseña NUNCA se guarda en texto plano (RNF03): se guarda
 * SHA-256(salt + contraseña).
 */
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

    /** Crea una cuenta nueva a partir de la contraseña escrita por el usuario. */
    public static Account create(String email, String plainPassword) {
        Account account = new Account();
        account.email = email.trim().toLowerCase();
        account.updateCredentials(plainPassword);
        return account;
    }

    /** UML: validarCredenciales(correo, contrasena): boolean. RN02. */
    public boolean validateCredentials(String email, String password) {
        if (email == null || password == null || !active) {
            return false;
        }
        boolean sameEmail = this.email.equalsIgnoreCase(email.trim());
        boolean samePassword = PasswordUtils.hash(salt, password).equals(passwordHash);
        return sameEmail && samePassword;
    }

    /** UML: actualizarCredenciales(): void. Genera un salt nuevo y guarda el hash. */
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
