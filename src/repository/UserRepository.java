package repository;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import model.Role;
import model.User;

/**
 * Reads and writes data/users.txt.
 * Line format: id|name|username|password|phone|email|role
 */
public class UserRepository {

    private static final String FILE_PATH = "data/users.txt";

    /** Reads all users from the file. Returns an empty list if the file is missing. */
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            return users;
        }
        try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] p = line.split("\\|", -1);
                if (p.length < 7) {
                    continue; // skip a broken line
                }
                users.add(new User(p[0], p[1], p[2], p[3], p[4], p[5], Role.valueOf(p[6].trim())));
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("Could not read " + FILE_PATH + ": " + e.getMessage());
        }
        return users;
    }

    /** Writes all users to the file (replaces its content). */
    public void saveAll(List<User> users) {
        File file = new File(FILE_PATH);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
        try (PrintWriter out = new PrintWriter(file, "UTF-8")) {
            for (User u : users) {
                out.println(u.getId() + "|" + u.getName() + "|" + u.getUsername() + "|"
                        + u.getPassword() + "|" + u.getPhone() + "|" + u.getEmail() + "|" + u.getRole());
            }
        } catch (IOException e) {
            System.err.println("Could not write " + FILE_PATH + ": " + e.getMessage());
        }
    }
}
