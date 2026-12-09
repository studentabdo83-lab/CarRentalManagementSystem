package repository;

import model.RentalRequest;
import model.RentalRequestStatus;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RentalRequestRepository {
    private static final String DELIMITER = "\\|";
    private static final String JOIN_DELIMITER = "|";
    private final File file;

    public RentalRequestRepository() {
        this("data/rental_requests.txt");
    }

    public RentalRequestRepository(String filePath) {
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
            throw new RuntimeException("Failed to initialize rental requests file: " + file.getPath(), e);
        }
    }

    public List<RentalRequest> findAll() {
        ensureFileExists();
        List<RentalRequest> requests = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                RentalRequest request = parseLine(line);
                if (request != null) {
                    requests.add(request);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read rental requests file", e);
        }

        return requests;
    }

    public Optional<RentalRequest> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        for (RentalRequest r : findAll()) {
            if (id.equals(r.getId())) {
                return Optional.of(r);
            }
        }
        return Optional.empty();
    }

    public List<RentalRequest> findByCustomerId(String customerId) {
        List<RentalRequest> matches = new ArrayList<>();
        if (customerId == null) {
            return matches;
        }
        for (RentalRequest r : findAll()) {
            if (customerId.equals(r.getCustomerId())) {
                matches.add(r);
            }
        }
        return matches;
    }

    public List<RentalRequest> findByStatus(RentalRequestStatus status) {
        List<RentalRequest> matches = new ArrayList<>();
        if (status == null) {
            return matches;
        }
        for (RentalRequest r : findAll()) {
            if (status == r.getStatus()) {
                matches.add(r);
            }
        }
        return matches;
    }

    public void save(RentalRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Rental request cannot be null");
        }
        List<RentalRequest> requests = findAll();
        requests.add(request);
        writeAll(requests);
    }

    public void update(RentalRequest updatedRequest) {
        if (updatedRequest == null || updatedRequest.getId() == null) {
            throw new IllegalArgumentException("Updated rental request or ID cannot be null");
        }
        List<RentalRequest> requests = findAll();
        boolean found = false;

        for (int i = 0; i < requests.size(); i++) {
            if (updatedRequest.getId().equals(requests.get(i).getId())) {
                requests.set(i, updatedRequest);
                found = true;
                break;
            }
        }

        if (!found) {
            throw new IllegalArgumentException("Rental request not found with ID: " + updatedRequest.getId());
        }

        writeAll(requests);
    }

    private void writeAll(List<RentalRequest> requests) {
        ensureFileExists();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, false))) {
            for (RentalRequest r : requests) {
                writer.write(formatLine(r));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to write rental requests file", e);
        }
    }

    private String formatLine(RentalRequest r) {
        String createdStr = (r.getCreatedAt() == null) ? "null" : r.getCreatedAt().toString();

        return String.join(JOIN_DELIMITER,
                safe(r.getId()),
                safe(r.getCustomerId()),
                safe(r.getVehicleId()),
                r.getStartDate().toString(),
                r.getExpectedReturnDate().toString(),
                String.valueOf(r.getDailyPrice()),
                r.getStatus() == null ? RentalRequestStatus.PENDING.name() : r.getStatus().name(),
                safe(r.getEmployeeId()),
                createdStr
        );
    }

    private RentalRequest parseLine(String line) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length < 9) {
            return null;
        }

        String id = parts[0].trim();
        String customerId = parts[1].trim();
        String vehicleId = parts[2].trim();
        LocalDate startDate = LocalDate.parse(parts[3].trim());
        LocalDate expectedReturnDate = LocalDate.parse(parts[4].trim());
        double dailyPrice = Double.parseDouble(parts[5].trim());
        RentalRequestStatus status = RentalRequestStatus.valueOf(parts[6].trim());
        String employeeId = parts[7].trim();

        String createdStr = parts[8].trim();
        LocalDateTime createdAt = (createdStr.isEmpty() || "null".equalsIgnoreCase(createdStr))
                ? null
                : LocalDateTime.parse(createdStr);

        return new RentalRequest(
                id,
                customerId,
                vehicleId,
                startDate,
                expectedReturnDate,
                dailyPrice,
                status,
                employeeId.isEmpty() ? null : employeeId,
                createdAt
        );
    }

    private String safe(String value) {
        return value == null ? "" : value.replace("|", "/").trim();
    }
}
