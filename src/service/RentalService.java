package service;

import model.Rental;
import model.RentalStatus;
import model.Vehicle;
import model.VehicleStatus;
import repository.RentalRepository;
import repository.VehicleRepository;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

public class RentalService {
    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;

    public RentalService(RentalRepository rentalRepository) {
        this(rentalRepository, new VehicleRepository());
    }

    public RentalService(RentalRepository rentalRepository, VehicleRepository vehicleRepository) {
        if (rentalRepository == null) {
            throw new IllegalArgumentException("RentalRepository cannot be null");
        }
        if (vehicleRepository == null) {
            throw new IllegalArgumentException("VehicleRepository cannot be null");
        }
        this.rentalRepository = rentalRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public List<Rental> getAllRentals() {
        return rentalRepository.findAll();
    }

    public Rental getRentalById(String rentalId) {
        return rentalRepository.findById(rentalId)
                .orElseThrow(() -> new IllegalArgumentException("Rental not found: " + rentalId));
    }

    public double calculateCost(LocalDate start, LocalDate end, double dailyPrice) {
        validateDates(start, end);
        if (dailyPrice < 0) {
            throw new IllegalArgumentException("Daily price cannot be negative");
        }
        long days = ChronoUnit.DAYS.between(start, end);
        long billableDays = Math.max(1L, days);
        return billableDays * dailyPrice;
    }

    public boolean checkAvailability(String vehicleId, LocalDate start, LocalDate end) {
        return checkAvailability(vehicleId, start, end, null);
    }

    private boolean checkAvailability(String vehicleId,
                                      LocalDate start,
                                      LocalDate end,
                                      String excludeRentalId) {
        if (vehicleId == null || vehicleId.trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle ID cannot be empty");
        }
        validateDates(start, end);

        List<Rental> rentals = rentalRepository.findAll();
        for (Rental r : rentals) {
            if (r.getStatus() != RentalStatus.ACTIVE) {
                continue;
            }
            if (excludeRentalId != null && excludeRentalId.equals(r.getId())) {
                continue;
            }
            if (!vehicleId.equals(r.getVehicleId())) {
                continue;
            }
            boolean overlaps = !start.isAfter(r.getExpectedReturnDate())
                    && !end.isBefore(r.getStartDate());
            if (overlaps) {
                return false;
            }
        }
        return true;
    }

    public Rental createRental(Rental rental) {
        if (rental == null) {
            throw new IllegalArgumentException("Rental cannot be null");
        }
        validateRequiredId(rental.getCustomerId(), "Customer ID");
        validateRequiredId(rental.getVehicleId(), "Vehicle ID");
        validateDates(rental.getStartDate(), rental.getExpectedReturnDate());

        String vehicleId = rental.getVehicleId().trim();
        if (!checkAvailability(vehicleId, rental.getStartDate(), rental.getExpectedReturnDate())) {
            throw new IllegalStateException("Vehicle is not available for the selected dates");
        }

        String id = (rental.getId() == null || rental.getId().trim().isEmpty())
                ? "RNT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase()
                : rental.getId().trim();

        String employeeId = (rental.getEmployeeId() == null || rental.getEmployeeId().trim().isEmpty())
                ? "EMP-DEFAULT"
                : rental.getEmployeeId().trim();

        double computedCost = calculateCost(
                rental.getStartDate(),
                rental.getExpectedReturnDate(),
                rental.getDailyPrice()
        );

        rental.setId(id);
        rental.setCustomerId(rental.getCustomerId().trim());
        rental.setVehicleId(vehicleId);
        rental.setEmployeeId(employeeId);
        rental.setActualReturnDate(null);
        rental.setTotalCost(computedCost);
        rental.setStatus(RentalStatus.ACTIVE);

        rentalRepository.save(rental);
        markVehicleRented(vehicleId);
        return rental;
    }

    public Rental updateRental(Rental rental) {
        if (rental == null || rental.getId() == null || rental.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("Rental or Rental ID cannot be null");
        }

        Rental existing = getRentalById(rental.getId().trim());
        if (existing.getStatus() != RentalStatus.ACTIVE) {
            throw new IllegalStateException("Only ACTIVE rentals can be updated");
        }

        validateDates(rental.getStartDate(), rental.getExpectedReturnDate());

        if (!checkAvailability(rental.getVehicleId(), rental.getStartDate(), rental.getExpectedReturnDate(), existing.getId())) {
            throw new IllegalStateException("Vehicle is not available for the updated dates");
        }

        double updatedCost = calculateCost(
                rental.getStartDate(),
                rental.getExpectedReturnDate(),
                rental.getDailyPrice()
        );

        existing.setCustomerId(rental.getCustomerId() != null && !rental.getCustomerId().trim().isEmpty()
                ? rental.getCustomerId().trim()
                : existing.getCustomerId());
        existing.setVehicleId(rental.getVehicleId().trim());
        existing.setEmployeeId(rental.getEmployeeId() != null && !rental.getEmployeeId().trim().isEmpty()
                ? rental.getEmployeeId().trim()
                : existing.getEmployeeId());
        existing.setStartDate(rental.getStartDate());
        existing.setExpectedReturnDate(rental.getExpectedReturnDate());
        existing.setDailyPrice(rental.getDailyPrice());
        existing.setTotalCost(updatedCost);

        rentalRepository.update(existing);
        return existing;
    }

    public Rental cancelRental(String rentalId) {
        Rental existing = getRentalById(rentalId);
        if (existing.getStatus() != RentalStatus.ACTIVE) {
            throw new IllegalStateException("Only ACTIVE rentals can be cancelled");
        }

        existing.setStatus(RentalStatus.CANCELLED);
        rentalRepository.update(existing);
        releaseVehicle(existing.getVehicleId());
        return existing;
    }

    public Rental returnVehicle(String rentalId, LocalDate actualReturnDate) {
        Rental existing = getRentalById(rentalId);
        if (existing.getStatus() != RentalStatus.ACTIVE) {
            throw new IllegalStateException("Only ACTIVE rentals can be returned");
        }
        if (actualReturnDate == null) {
            throw new IllegalArgumentException("Actual return date cannot be null");
        }
        if (actualReturnDate.isBefore(existing.getStartDate())) {
            throw new IllegalArgumentException("Actual return date cannot be before start date");
        }

        long days = ChronoUnit.DAYS.between(existing.getStartDate(), actualReturnDate);
        long billableDays = Math.max(1L, days);
        double finalCost = billableDays * existing.getDailyPrice();

        existing.setActualReturnDate(actualReturnDate);
        existing.setTotalCost(finalCost);
        existing.setStatus(RentalStatus.COMPLETED);

        rentalRepository.update(existing);
        releaseVehicle(existing.getVehicleId());
        return existing;
    }

    private void markVehicleRented(String vehicleId) {
        try {
            Vehicle vehicle = vehicleRepository.findVehicleById(vehicleId);
            if (vehicle == null || vehicle.getStatus() == VehicleStatus.RENTED) {
                return;
            }
            vehicle.setStatus(VehicleStatus.RENTED);
            vehicleRepository.updateVehicle(vehicle);
        } catch (IOException ex) {
            throw new RuntimeException("The rental was saved but the vehicle status could not be updated: " + ex.getMessage(), ex);
        }
    }

    private void releaseVehicle(String vehicleId) {
        try {
            Vehicle vehicle = vehicleRepository.findVehicleById(vehicleId);
            if (vehicle == null || vehicle.getStatus() != VehicleStatus.RENTED) {
                return;
            }
            for (Rental other : rentalRepository.findAll()) {
                if (other.getStatus() == RentalStatus.ACTIVE && vehicleId.equals(other.getVehicleId())) {
                    return;
                }
            }
            vehicle.setStatus(VehicleStatus.AVAILABLE);
            vehicleRepository.updateVehicle(vehicle);
        } catch (IOException ex) {
            throw new RuntimeException("The rental was saved but the vehicle status could not be updated: " + ex.getMessage(), ex);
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
