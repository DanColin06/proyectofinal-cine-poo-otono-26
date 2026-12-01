package com.cinemex.service;

import com.cinemex.model.Account;
import com.cinemex.model.User;
import com.cinemex.repository.UserRepository;
import com.cinemex.util.PasswordUtils;

import java.sql.SQLException;

/**
 * ServicioAutenticacion (UML Entrega 1).
 * Coordina el registro, el inicio y el cierre de sesión.
 * La sesión se guarda en un atributo static para que todas las pantallas
 * sepan quién inició sesión.
 */
public class AuthenticationService {

    private static User currentUser;   // usuario con sesión activa (null si nadie)

    private final UserRepository userRepository = new UserRepository();

    /**
     * UML: registrarUsuario(usuario, cuenta): boolean.
     * RN01: el correo debe ser único.
     */
    public boolean registerUser(User user, Account account) throws SQLException {
        if (userRepository.emailExists(account.getEmail())) {
            return false;
        }
        userRepository.insert(user, account);
        return true;
    }

    /**
     * UML: iniciarSesion(correo, contrasena): boolean.
     * RN02: solo entra si el correo y la contraseña coinciden y la cuenta está activa.
     */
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

    /** UML: verificarSesion(): boolean. RN03: se usa antes de confirmar una compra. */
    public boolean verifySession() {
        return currentUser != null;
    }

    /** UML: cerrarSesion(): void. RN10. */
    public void logout() {
        currentUser = null;
    }

    /** Cambia la contraseña verificando la actual. */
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
