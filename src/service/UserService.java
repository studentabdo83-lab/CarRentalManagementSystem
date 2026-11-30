package service;

import java.util.List;
import model.User;
import repository.UserRepository;

/**
 * User logic. Owner: Member 2 (User Management).
 * The method names below are fixed by the SRS (section 10).
 * Member 1 only needs login(); the rest are basic versions for Member 2 to finish
 * (validation, role checks, duplicate checks).
 */
public class UserService {

    private final UserRepository repository = new UserRepository();

    /** Adds a user. Rejects duplicate id or username. */
    public void addUser(User user) {
        List<User> users = repository.findAll();
        for (User u : users) {
            if (u.getId().equals(user.getId())) {
                throw new IllegalArgumentException("ID already exists");
            }
            if (u.getUsername().equalsIgnoreCase(user.getUsername())) {
                throw new IllegalArgumentException("Username already exists");
            }
        }
        users.add(user);
        repository.saveAll(users);
    }

    /** Replaces the user that has the same id. */
    public void updateUser(User user) {
        List<User> users = repository.findAll();
        for (int i = 0; i < users.size(); i++) {
            if (users.get(i).getId().equals(user.getId())) {
                users.set(i, user);
                repository.saveAll(users);
                return;
            }
        }
        throw new IllegalArgumentException("User not found");
    }

    public void deleteUser(String id) {
        List<User> users = repository.findAll();
        if (users.removeIf(u -> u.getId().equals(id))) {
            repository.saveAll(users);
        } else {
            throw new IllegalArgumentException("User not found");
        }
    }

    public List<User> getAllUsers() {
        return repository.findAll();
    }

    /** Returns the user with this id, or null if not found. */
    public User findUserById(String id) {
        for (User u : repository.findAll()) {
            if (u.getId().equals(id)) {
                return u;
            }
        }
        return null;
    }

    /** Returns the user if username and password match, otherwise null. */
    public User login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        for (User u : repository.findAll()) {
            if (u.getUsername().equals(username) && u.getPassword().equals(password)) {
                return u;
            }
        }
        return null;
    }

    /** Updates the profile data. The id cannot change (it is the key). */
    public void updateProfile(User user) {
        updateUser(user);
    }
}
