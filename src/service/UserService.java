package service;

import java.util.List;
import model.User;
import repository.UserRepository;

public class UserService {

    private final UserRepository repository = new UserRepository();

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

    public User findUserById(String id) {
        for (User u : repository.findAll()) {
            if (u.getId().equals(id)) {
                return u;
            }
        }
        return null;
    }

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

    public void updateProfile(User user) {
        updateUser(user);
    }
}
