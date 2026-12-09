package service;

import model.Rental;
import model.RentalRequest;
import model.RentalRequestStatus;
import model.RentalStatus;
import repository.RentalRepository;
import repository.RentalRequestRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RentalRequestService {
    private final RentalRequestRepository requestRepository;
    private final RentalService rentalService;
    private final VehicleService vehicleService;

    public RentalRequestService() {
        this(new RentalRequestRepository(), new RentalService(new RentalRepository()));
    }

    public RentalRequestService(RentalRequestRepository requestRepository) {
        this(requestRepository, new RentalService(new RentalRepository()));
    }

    public RentalRequestService(RentalRequestRepository requestRepository, RentalService rentalService) {
        if (requestRepository == null) {
            throw new IllegalArgumentException("RentalRequestRepository cannot be null");
        }
        if (rentalService == null) {
            throw new IllegalArgumentException("RentalService cannot be null");
        }
        this.requestRepository = requestRepository;
        this.rentalService = rentalService;
        this.vehicleService = new VehicleService();
    }

    public List<RentalRequest> getAllRequests() {
        return requestRepository.findAll();
    }

    public List<RentalRequest> getPendingRequests() {
        List<RentalRequest> pending = new ArrayList<>(requestRepository.findByStatus(RentalRequestStatus.PENDING));
        pending.sort((a, b) -> {
            if (a.getCreatedAt() == null || b.getCreatedAt() == null) {
                return 0;
            }
            return a.getCreatedAt().compareTo(b.getCreatedAt());
        });
        return pending;
    }

    public List<RentalRequest> getRequestsByCustomer(String customerId) {
        return requestRepository.findByCustomerId(customerId);
    }

    public RentalRequest getRequestById(String requestId) {
        return requestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Rental request not found: " + requestId));
    }

    public RentalRequest createRequest(RentalRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Rental request cannot be null");
        }
        validateRequiredId(request.getCustomerId(), "Customer ID");
        validateRequiredId(request.getVehicleId(), "Vehicle ID");
        validateDates(request.getStartDate(), request.getExpectedReturnDate());

        String customerId = request.getCustomerId().trim();
        String vehicleId = request.getVehicleId().trim();
        LocalDate start = request.getStartDate();
        LocalDate end = request.getExpectedReturnDate();

        if (request.getDailyPrice() < 0) {
            throw new IllegalArgumentException("Daily price cannot be negative");
        }

        checkAvailability(vehicleId, start, end);

        for (RentalRequest existing : requestRepository.findByCustomerId(customerId)) {
            if (existing.getStatus() != RentalRequestStatus.PENDING) {
                continue;
            }
            if (!vehicleId.equals(existing.getVehicleId())) {
                continue;
            }
            boolean overlaps = !start.isAfter(existing.getExpectedReturnDate())
                    && !end.isBefore(existing.getStartDate());
            if (overlaps) {
                throw new IllegalStateException("You already have a pending request for this car for those dates.");
            }
        }

        String id = (request.getId() == null || request.getId().trim().isEmpty())
                ? "REQ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
                : request.getId().trim();

        request.setId(id);
        request.setCustomerId(customerId);
        request.setVehicleId(vehicleId);
        request.setStatus(RentalRequestStatus.PENDING);
        request.setEmployeeId(null);
        request.setCreatedAt(LocalDateTime.now());

        requestRepository.save(request);
        return request;
    }

    public Rental approveRequest(String requestId, String employeeId) {
        RentalRequest request = getRequestById(requestId);
        if (request.getStatus() != RentalRequestStatus.PENDING) {
            throw new IllegalStateException("Only PENDING requests can be approved");
        }

        validateRequiredId(employeeId, "Employee ID");
        checkAvailability(request.getVehicleId(), request.getStartDate(), request.getExpectedReturnDate());

        Rental rental = new Rental(
                null,
                request.getCustomerId(),
                request.getVehicleId(),
                employeeId.trim(),
                request.getStartDate(),
                request.getExpectedReturnDate(),
                null,
                request.getDailyPrice(),
                0.0,
                RentalStatus.ACTIVE
        );

        Rental created = rentalService.createRental(rental);

        request.setStatus(RentalRequestStatus.APPROVED);
        request.setEmployeeId(employeeId.trim());
        requestRepository.update(request);
        return created;
    }

    public RentalRequest rejectRequest(String requestId, String employeeId) {
        RentalRequest request = getRequestById(requestId);
        if (request.getStatus() != RentalRequestStatus.PENDING) {
            throw new IllegalStateException("Only PENDING requests can be rejected");
        }

        validateRequiredId(employeeId, "Employee ID");

        request.setStatus(RentalRequestStatus.REJECTED);
        request.setEmployeeId(employeeId.trim());
        requestRepository.update(request);
        return request;
    }

    private void checkAvailability(String vehicleId, LocalDate start, LocalDate end) {
        try {
            if (!vehicleService.isAvailable(vehicleId, start, end)) {
                throw new IllegalStateException("This car is not available for the selected dates");
            }
        } catch (IOException ex) {
            throw new RuntimeException("Could not check the car availability: " + ex.getMessage(), ex);
        }
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Start date and end date cannot be null");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
    }

    private void validateRequiredId(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty");
        }
    }
}
