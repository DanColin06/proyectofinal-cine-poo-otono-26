package com.cinemex.model;

import java.time.LocalDate;

/**
 * Usuario (UML Entrega 1). Representa los datos de la persona.
 * Las credenciales están en Account (relación 1 a 1).
 */
public class User {

    private int idUser;
    private String firstNames;
    private String lastNames;
    private String phone;
    private LocalDate birthDate;
    private Role role = Role.CUSTOMER;   // agregado en la Entrega 2
    private Account account;

    public User() {
    }

    public User(String firstNames, String lastNames, String phone, LocalDate birthDate) {
        this.firstNames = firstNames;
        this.lastNames = lastNames;
        this.phone = phone;
        this.birthDate = birthDate;
    }

    /** UML: consultarDatos(): String */
    public String getData() {
        return "Nombre: " + getFullName() + "\n"
                + "Correo: " + getEmail() + "\n"
                + "Teléfono: " + (phone == null ? "" : phone) + "\n"
                + "Fecha de nacimiento: " + (birthDate == null ? "" : birthDate) + "\n"
                + "Tipo de cuenta: " + (isAdmin() ? "Administrador" : "Cliente");
    }

    public boolean isAdmin() {
        return role == Role.ADMIN;
    }

    public String getFullName() {
        return firstNames + " " + lastNames;
    }

    public String getEmail() {
        return account == null ? "" : account.getEmail();
    }

    public int getIdUser() { return idUser; }
    public void setIdUser(int idUser) { this.idUser = idUser; }

    public String getFirstNames() { return firstNames; }
    public void setFirstNames(String firstNames) { this.firstNames = firstNames; }

    public String getLastNames() { return lastNames; }
    public void setLastNames(String lastNames) { this.lastNames = lastNames; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }

    // ----- Getters de apoyo para la tabla de usuarios del admin -----

    public String getRoleText() {
        return isAdmin() ? "Admin" : "Cliente";
    }

    public String getActiveText() {
        return account != null && account.isActive() ? "Activa" : "Inactiva";
    }
}
