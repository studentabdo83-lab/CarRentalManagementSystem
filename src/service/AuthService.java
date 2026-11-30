package service;

import model.Role;
import model.User;

/**
 * Login / Logout and the current user. Owner: Member 1.
 * One shared instance is used by the whole program: AuthService.getInstance().
 */
public class AuthService {

    private static final AuthService INSTANCE = new AuthService();

    private final UserService userService = new UserService();
    private User currentUser;

    private AuthService() {
    }

    public static AuthService getInstance() {
        return INSTANCE;
    }

    /** Tries to log in. Returns the user on success, or null if the data is wrong. */
    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            return null;
        }
        User user = userService.login(username.trim(), password);
        currentUser = user; // stays null if login failed
        return user;
    }

    /** Clears the current user. */
    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    /** True if the logged-in user has one of the given roles. */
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

    /**
     * Permission check for the Services (SRS section 12: hiding a button is not enough).
     * Call it at the start of any method that needs a role, for example:
     * AuthService.getInstance().requireRole(Role.ADMIN);
     */
    public void requireRole(Role... roles) {
        if (!hasRole(roles)) {
            throw new SecurityException("Access denied: you do not have permission for this action");
        }
    }
}
