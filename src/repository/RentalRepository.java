package repository;

import model.Rental;
import model.RentalStatus;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RentalRepository {
    private static final String DELIMITER = "\\|";
    private static final String JOIN_DELIMITER = "|";
    private final File file;

    public RentalRepository() {
        this("data/rentals.txt");
    }

    public RentalRepository(String filePath) {
        this.file = new File(filePath);
        ensureFileExists();
    }

    private void ensureFileExists() {
        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to initialize rentals file: " + file.getPath(), e);
        }
    }

    public List<Rental> findAll() {
        ensureFileExists();
        List<Rental> rentals = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                Rental rental = parseLine(line);
                if (rental != null) {
                    rentals.add(rental);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read rentals file", e);
        }

        return rentals;
    }

    /**
     * Compatibility method kept for Member 3's VehicleService, which calls
     * rentalRepository.getAllRentals(). Returns every rental on file.
     */
    public List<Rental> getAllRentals() {
        return findAll();
    }

    public Optional<Rental> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        for (Rental r : findAll()) {
            if (id.equals(r.getId())) {
                return Optional.of(r);
            }
        }
        return Optional.empty();
    }

    public void save(Rental rental) {
        if (rental == null) {
            throw new IllegalArgumentException("Rental cannot be null");
        }
        List<Rental> rentals = findAll();
        rentals.add(rental);
        writeAll(rentals);
    }

    public void update(Rental updatedRental) {
        if (updatedRental == null || updatedRental.getId() == null) {
            throw new IllegalArgumentException("Updated rental or ID cannot be null");
        }
        List<Rental> rentals = findAll();
        boolean found = false;

        for (int i = 0; i < rentals.size(); i++) {
            if (updatedRental.getId().equals(rentals.get(i).getId())) {
                rentals.set(i, updatedRental);
                found = true;
                break;
            }
        }

        if (!found) {
            throw new IllegalArgumentException("Rental not found with ID: " + updatedRental.getId());
        }

        writeAll(rentals);
    }

    private void writeAll(List<Rental> rentals) {
        ensureFileExists();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, false))) {
            for (Rental r : rentals) {
                writer.write(formatLine(r));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to write rentals file", e);
        }
    }

    private String formatLine(Rental r) {
        String actualReturnStr = (r.getActualReturnDate() == null)
                ? "null"
                : r.getActualReturnDate().toString();

        return String.join(JOIN_DELIMITER,
                safe(r.getId()),
                safe(r.getCustomerId()),
                safe(r.getVehicleId()),
                safe(r.getEmployeeId()),
                r.getStartDate().toString(),
                r.getExpectedReturnDate().toString(),
                actualReturnStr,
                String.valueOf(r.getDailyPrice()),
                String.valueOf(r.getTotalCost()),
                r.getStatus().name()
        );
    }

    private Rental parseLine(String line) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length < 10) {
            return null;
        }

        String id = parts[0].trim();
        String customerId = parts[1].trim();
        String vehicleId = parts[2].trim();
        String employeeId = parts[3].trim();
        LocalDate startDate = LocalDate.parse(parts[4].trim());
        LocalDate expectedReturnDate = LocalDate.parse(parts[5].trim());

        String actualStr = parts[6].trim();
        LocalDate actualReturnDate = (actualStr.isEmpty() || "null".equalsIgnoreCase(actualStr))
                ? null
                : LocalDate.parse(actualStr);

        double dailyPrice = Double.parseDouble(parts[7].trim());
        double totalCost = Double.parseDouble(parts[8].trim());
        RentalStatus status = RentalStatus.valueOf(parts[9].trim());

        return new Rental(
                id,
                customerId,
                vehicleId,
                employeeId,
                startDate,
                expectedReturnDate,
                actualReturnDate,
                dailyPrice,
                totalCost,
                status
        );
    }

    private String safe(String value) {
        return value == null ? "" : value.replace("|", "/").trim();
    }
}
