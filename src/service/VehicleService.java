package service;

import java.io.IOException;
import model.Vehicle;
import model.VehicleStatus;
import model.VehicleType;
import model.Rental;
import model.RentalStatus;

import repository.VehicleRepository;
import repository.VehicleTypeRepository;
import repository.RentalRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleTypeRepository vehicleTypeRepository;
    private final RentalRepository rentalRepository;

    public VehicleService() {
        vehicleRepository = new VehicleRepository();
        vehicleTypeRepository = new VehicleTypeRepository();
        rentalRepository = new RentalRepository();
    }

    public void addVehicle(Vehicle vehicle) throws IOException {

        validateVehicle(vehicle);

        vehicleRepository.addVehicle(vehicle);
    }

    public void updateVehicle(Vehicle vehicle) throws IOException {

        validateVehicle(vehicle);

        vehicleRepository.updateVehicle(vehicle);
    }

    public boolean deleteVehicle(String id) throws IOException {

        Vehicle vehicle = vehicleRepository.findVehicleById(id);

        if (vehicle == null) {
            return false;
        }

        if (vehicle.getStatus() == VehicleStatus.RENTED) {
            return false;
        }

        List<Rental> rentals = rentalRepository.getAllRentals();

        for (Rental rental : rentals) {

            if (id.equals(rental.getVehicleId())) {
                return false;
            }
        }

        return vehicleRepository.deleteVehicle(id);
    }

    public List<Vehicle> getAllVehicles() throws IOException {

        return vehicleRepository.getAllVehicles();
    }

    public List<Vehicle> searchVehicles(String brand,String typeId,double maxPrice) throws IOException {

        List<Vehicle> vehicles = vehicleRepository.getAllVehicles();
        List<Vehicle> results = new ArrayList<>();

        for (Vehicle vehicle : vehicles) {

            boolean matches = true;

            if (brand != null && !brand.trim().isEmpty()) {

                if (!vehicle.getBrand().toLowerCase().contains(brand.trim().toLowerCase())) {

                    matches = false;
                }
            }

            if (typeId != null && !typeId.trim().isEmpty()) {

                if (!vehicle.getTypeId().equals(typeId)) {
                    matches = false;
                }
            }

            if (maxPrice > 0 && vehicle.getDailyPrice() > maxPrice) {
                matches = false;
            }

            if (matches) {
                results.add(vehicle);
            }
        }

        return results;
    }

    public void updateVehicleStatus(String id, VehicleStatus status) throws IOException {

        Vehicle vehicle = vehicleRepository.findVehicleById(id);

        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle not found.");
        }

        if (status == null) {
            throw new IllegalArgumentException("Status cannot be empty.");
        }

        vehicle.setStatus(status);

        vehicleRepository.updateVehicle(vehicle);
    }

    public boolean isAvailable( String vehicleId,LocalDate start,LocalDate end) throws IOException {

        if (start == null || end == null || start.isAfter(end)) {
            return false;
        }

        Vehicle vehicle = vehicleRepository.findVehicleById(vehicleId);

        if (vehicle == null) {
            return false;
        }

        if (vehicle.getStatus() == VehicleStatus.MAINTENANCE) {
            return false;
        }

        List<Rental> rentals = rentalRepository.getAllRentals();

        for (Rental rental : rentals) {

            if (!vehicleId.equals(rental.getVehicleId())) {
                continue;
            }

            if (rental.getStatus() == RentalStatus.CANCELLED) {
                continue;
            }

            LocalDate rentalStart = rental.getStartDate();
            LocalDate rentalEnd = rental.getExpectedReturnDate();

            if (rental.getStatus() == RentalStatus.COMPLETED && rental.getActualReturnDate() != null) {

                rentalEnd = rental.getActualReturnDate();
            }

            boolean overlap =!start.isAfter(rentalEnd) && !end.isBefore(rentalStart);

            if (overlap) {
                return false;
            }
        }

        return true;
    }

    private void validateVehicle(Vehicle vehicle) throws IOException {

        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle cannot be null.");
        }

        if (vehicle.getId() == null || vehicle.getId().trim().isEmpty()) {
            throw new IllegalArgumentException("Vehicle ID is required.");
        }

        if (vehicle.getBrand() == null|| vehicle.getBrand().trim().isEmpty()) {

            throw new IllegalArgumentException("Brand is required.");
        }

        if (vehicle.getModel() == null || vehicle.getModel().trim().isEmpty()) {throw new IllegalArgumentException("Model is required.");
        }

        if (vehicle.getYear() <= 0) {
            throw new IllegalArgumentException("Invalid vehicle year.");
        }

        if (vehicle.getDailyPrice() <= 0) {
            throw new IllegalArgumentException("Daily price must be greater than zero.");
        }

        if (vehicle.getTypeId() == null || vehicle.getTypeId().trim().isEmpty()) {throw new IllegalArgumentException("Vehicle type is required.");
        }

        VehicleType type =vehicleTypeRepository.findVehicleTypeById(vehicle.getTypeId());

        if (type == null) {throw new IllegalArgumentException("Vehicle type does not exist.");
        }

        if (vehicle.getStatus() == null) {throw new IllegalArgumentException("Vehicle status is required.");
        }
    }
}
