package service;

import model.Role;
import model.User;

public class AuthService {

    private static final AuthService INSTANCE = new AuthService();

    private final UserService userService = new UserService();
    private User currentUser;

    private AuthService() {
    }

    public static AuthService getInstance() {
        return INSTANCE;
    }

    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            return null;
        }
        User user = userService.login(username.trim(), password);
        currentUser = user;
        return user;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean hasRole(Role... roles) {
        if (currentUser == null) {
            return false;
        }
        for (Role r : roles) {
            if (currentUser.getRole() == r) {
                return true;
            }
        }
        return false;
    }

    public void requireRole(Role... roles) {
        if (!hasRole(roles)) {
            throw new SecurityException("Access denied: you do not have permission for this action");
        }
    }
}
