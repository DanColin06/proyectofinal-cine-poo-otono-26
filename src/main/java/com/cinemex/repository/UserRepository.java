package com.cinemex.repository;

import com.cinemex.model.Account;
import com.cinemex.model.Role;
import com.cinemex.model.User;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * CRUD de usuarios y cuentas (tablas users y accounts).
 */
public class UserRepository {

    private static final String SELECT_USER =
            "SELECT u.id_user, u.first_names, u.last_names, u.phone, u.birth_date, u.role, "
          + "a.id_account, a.email, a.password_hash, a.salt, a.active "
          + "FROM users u JOIN accounts a ON a.id_user = u.id_user ";

    /** CREATE: guarda el usuario y su cuenta en una sola transacción. */
    public int insert(User user, Account account) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int idUser;
                String sqlUser = "INSERT INTO users (first_names, last_names, phone, birth_date, role) VALUES (?,?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, user.getFirstNames());
                    ps.setString(2, user.getLastNames());
                    ps.setString(3, user.getPhone());
                    ps.setDate(4, user.getBirthDate() == null ? null : Date.valueOf(user.getBirthDate()));
                    ps.setString(5, user.getRole().name());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        keys.next();
                        idUser = keys.getInt(1);
                    }
                }
                String sqlAccount = "INSERT INTO accounts (id_user, email, password_hash, salt, active) VALUES (?,?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlAccount)) {
                    ps.setInt(1, idUser);
                    ps.setString(2, account.getEmail());
                    ps.setString(3, account.getPasswordHash());
                    ps.setString(4, account.getSalt());
                    ps.setBoolean(5, account.isActive());
                    ps.executeUpdate();
                }
                conn.commit();
                user.setIdUser(idUser);
                user.setAccount(account);
                return idUser;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /** READ: busca por correo (para iniciar sesión). */
    public User findByEmail(String email) throws SQLException {
        String sql = SELECT_USER + "WHERE a.email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /** RN01: el correo no debe existir antes de registrar. */
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM accounts WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email.trim().toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    /** READ: todos los usuarios (pantalla de administrador). */
    public List<User> findAll() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = SELECT_USER + "ORDER BY u.id_user";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(map(rs));
            }
        }
        return users;
    }

    /** UPDATE: datos personales. */
    public void update(User user) throws SQLException {
        String sql = "UPDATE users SET first_names = ?, last_names = ?, phone = ?, birth_date = ? WHERE id_user = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFirstNames());
            ps.setString(2, user.getLastNames());
            ps.setString(3, user.getPhone());
            ps.setDate(4, user.getBirthDate() == null ? null : Date.valueOf(user.getBirthDate()));
            ps.setInt(5, user.getIdUser());
            ps.executeUpdate();
        }
    }

    /** UPDATE: nueva contraseña (hash + salt). */
    public void updatePassword(User user) throws SQLException {
        String sql = "UPDATE accounts SET password_hash = ?, salt = ? WHERE id_user = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getAccount().getPasswordHash());
            ps.setString(2, user.getAccount().getSalt());
            ps.setInt(3, user.getIdUser());
            ps.executeUpdate();
        }
    }

    /** UPDATE (admin): activar o desactivar una cuenta y cambiar el rol. */
    public void updateStatusAndRole(int idUser, boolean active, Role role) throws SQLException {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement("UPDATE accounts SET active = ? WHERE id_user = ?");
                 PreparedStatement ps2 = conn.prepareStatement("UPDATE users SET role = ? WHERE id_user = ?")) {
                ps1.setBoolean(1, active);
                ps1.setInt(2, idUser);
                ps1.executeUpdate();
                ps2.setString(1, role.name());
                ps2.setInt(2, idUser);
                ps2.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    /** DELETE: borra el usuario (su cuenta, compras y boletos se borran en cascada). */
    public void delete(int idUser) throws SQLException {
        String sql = "DELETE FROM users WHERE id_user = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            ps.executeUpdate();
        }
    }

    private User map(ResultSet rs) throws SQLException {
        User user = new User();
        user.setIdUser(rs.getInt("id_user"));
        user.setFirstNames(rs.getString("first_names"));
        user.setLastNames(rs.getString("last_names"));
        user.setPhone(rs.getString("phone"));
        Date birth = rs.getDate("birth_date");
        user.setBirthDate(birth == null ? null : birth.toLocalDate());
        user.setRole(Role.valueOf(rs.getString("role")));

        Account account = new Account(rs.getString("email"), rs.getString("password_hash"),
                rs.getString("salt"), rs.getBoolean("active"));
        account.setIdAccount(rs.getInt("id_account"));
        user.setAccount(account);
        return user;
    }
}
