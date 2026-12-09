package service;
import java.util.List;
import java.util.ArrayList;
import model.User;
import repository.UserRepository;

public class UserService {

    private void validateUser(User user){
        validateUser(user, true);
    }

    private void validateUser(User user, boolean checkPassword){
        if(user==null){
            throw new IllegalArgumentException("User cannot be empty");
        }
        if(user.getId()== null || user.getId().trim().isEmpty()){
            throw new IllegalArgumentException(" user id cannot be empty");
        }
        if(user.getName()==null ||user.getName().trim().isEmpty()){
            throw new IllegalArgumentException("Name cannot be empty");
        }
        if(user.getUsername()==null ||user.getUsername().trim().isEmpty()){
            throw new IllegalArgumentException(" userName cannot be empty");
        }
        String password = user.getPassword();
        if (checkPassword) {
            if (password == null || password.trim().isEmpty()) {
                throw new IllegalArgumentException("Password cannot be empty");
            }
            if (password.length() < 8) {
                throw new IllegalArgumentException("Password must be at least 8 characters long");
            }
            if (!password.matches(".*[A-Z].*")) {
                throw new IllegalArgumentException("Password must contain at least one uppercase letter");
            }
            if (!password.matches(".*[a-z].*")) {
                throw new IllegalArgumentException("Password must contain at least one lowercase letter");
            }
            if (!password.matches(".*[0-9].*")) {
                throw new IllegalArgumentException("Password must contain at least one digit");
            }
        }

        if (user.getPhone() == null || !user.getPhone().trim().matches("\\d{11}")) {
            throw new IllegalArgumentException("Phone must be 11 digits");
        }
        if (user.getEmail() == null || !user.getEmail().contains("@")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        if(user.getRole()==null){
            throw new IllegalArgumentException("Role cannot be null");
        }
    }

    private final UserRepository repository = new UserRepository();

    public void addUser(User user) {
        validateUser(user);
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
        validateUser(user);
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

    public List<User> searchUsers(String keyword) {
        List<User> result = new ArrayList<>();
        if (keyword == null || keyword.trim().isEmpty()) {
            return repository.findAll();
        }
        String key = keyword.trim().toLowerCase();
        for (User u : repository.findAll()) {
            if (u.getId().toLowerCase().contains(key) || u.getName().toLowerCase().contains(key) || u.getUsername().toLowerCase().contains(key)) {
                result.add(u);
            }
        }
        return result;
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
        updateProfile(user, true);
    }

    public void updateProfile(User user, boolean passwordChanged) {
        validateUser(user, passwordChanged);
        List<User> users =  this.repository.findAll();
        for (User existing : users) {
            if (existing.getId().equals(user.getId())) {
                existing.setName(user.getName());
                existing.setUsername(user.getUsername());
                existing.setPassword(user.getPassword());
                existing.setPhone(user.getPhone());
                existing.setEmail(user.getEmail());
                this.repository.saveAll(users);
                return;
            }
        }
        throw new IllegalArgumentException("user not found");
    }
}
