package service;

import model.Rental;
import model.Vehicle;
import model.RentalStatus;
import model.VehicleStatus;
import repository.RentalRepository;
import repository.VehicleRepository;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportService {

    private RentalRepository rentalRepository;
    private VehicleRepository vehicleRepository;

    public ReportService() {
        rentalRepository = new RentalRepository();
        vehicleRepository = new VehicleRepository();
    }


    public List<Rental> getRentalsByDate(LocalDate start, LocalDate end) throws IOException {
        List<Rental> result = new ArrayList<>();
        List<Rental> rentals = rentalRepository.getAllRentals();
        for (Rental rental : rentals) {
            if (!rental.getStartDate().isBefore(start) && !rental.getStartDate().isAfter(end)) {
                result.add(rental);
            }
        }
        return result;
    }

    public List<Rental> getRentalsByCustomer(String customerId) throws IOException {
        List<Rental> result = new ArrayList<>();
        List<Rental> rentals = rentalRepository.getAllRentals();
        for (Rental rental : rentals) {
            if (rental.getCustomerId().equals(customerId)) {
                result.add(rental);
            }
        }
        return result;
    }

    public List<Rental> getRentalsByVehicle(String vehicleId) throws IOException {
        List<Rental> result = new ArrayList<>();
        List<Rental> rentals = rentalRepository.getAllRentals();
        for (Rental rental : rentals) {
            if (rental.getVehicleId().equals(vehicleId)) {
                result.add(rental);
            }
        }
        return result;
    }

    public List<Vehicle> getVehiclesByStatus(VehicleStatus status) throws IOException {
        List<Vehicle> result = new ArrayList<>();
        List<Vehicle> vehicles = vehicleRepository.getAllVehicles();
        for (Vehicle vehicle : vehicles) {
            if (vehicle.getStatus() == status) {
                result.add(vehicle);
            }
        }
        return result;
    }

    public double getRevenueReport(LocalDate start, LocalDate end) throws IOException {
        double totalRevenue = 0;
        List<Rental> rentals = rentalRepository.getAllRentals();
        for (Rental rental : rentals) {
            if (rental.getStatus() == RentalStatus.COMPLETED && rental.getActualReturnDate() != null && !rental.getActualReturnDate().isBefore(start) && !rental.getActualReturnDate().isAfter(end)) {
                totalRevenue += rental.getTotalCost();
            }
        }
        return totalRevenue;
    }
}
