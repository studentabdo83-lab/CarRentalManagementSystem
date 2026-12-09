package repository;

import model.Vehicle;
import model.VehicleStatus;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class VehicleRepository {

    private final Path filePath = Paths.get("data", "vehicles.txt");

    private void ensureFileExists() throws IOException {

        if (!Files.exists(filePath)) {
            Files.createDirectories(filePath.getParent());
            Files.createFile(filePath);
        }
    }

    public List<Vehicle> getAllVehicles() throws IOException {

        ensureFileExists();

        List<Vehicle> vehicles = new ArrayList<>();
        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);

        for (String line : lines) {

            if (line.trim().isEmpty()) {
                continue;
            }

            String[] data = line.split("\\|", -1);

            if (data.length < 7) {
                continue;
            }

            Vehicle vehicle = new Vehicle(
                    data[0],
                    data[1],
                    data[2],
                    Integer.parseInt(data[3]),
                    Double.parseDouble(data[4]),
                    data[5],
                    VehicleStatus.valueOf(data[6])
            );

            if (data.length > 7 && !data[7].trim().isEmpty()) {
                vehicle.setImage(data[7].trim());
            }

            vehicles.add(vehicle);
        }

        return vehicles;
    }

    public Vehicle findVehicleById(String id) throws IOException {

        List<Vehicle> vehicles = getAllVehicles();

        for (int i = 0; i < vehicles.size(); i++) {
    if (vehicles.get(i).getId().equalsIgnoreCase(id)) {
        return vehicles.get(i);

            }
        }

        return null;
    }

    public void addVehicle(Vehicle vehicle) throws IOException {

        if (findVehicleById(vehicle.getId()) != null) {

            throw new IllegalArgumentException("Vehicle ID already exists.");

        }

        List<Vehicle> vehicles = getAllVehicles();

        vehicles.add(vehicle);

        saveAllVehicles(vehicles);
    }

    public boolean updateVehicle(Vehicle updatedVehicle)throws IOException {

        List<Vehicle> vehicles = getAllVehicles();

        for (int i = 0; i < vehicles.size(); i++) {

            if (vehicles.get(i).getId().equalsIgnoreCase(updatedVehicle.getId())) {

                if (updatedVehicle.getImage() == null || updatedVehicle.getImage().trim().isEmpty()) {
                    updatedVehicle.setImage(vehicles.get(i).getImage());
                }

                vehicles.set(i, updatedVehicle);

                saveAllVehicles(vehicles);

                return true;
            }
        }

        return false;
    }

public boolean deleteVehicle(String id) throws IOException {
    List<Vehicle> vehicles = getAllVehicles();

    for (int i = 0; i < vehicles.size(); i++) {
        if (vehicles.get(i).getId().equalsIgnoreCase(id)) {
            vehicles.remove(i);
            saveAllVehicles(vehicles);
            return true;
        }
    }

    return false;
}

    public void saveAllVehicles(List<Vehicle> vehicles)throws IOException {

        ensureFileExists();

        List<String> lines = new ArrayList<>();

        for (Vehicle vehicle : vehicles) {

            String line =
                    vehicle.getId() + "|" +
                    vehicle.getBrand() + "|" +
                    vehicle.getModel() + "|" +
                    vehicle.getYear() + "|" +
                    vehicle.getDailyPrice() + "|" +
                    vehicle.getTypeId() + "|" +
                    vehicle.getStatus();

            if (vehicle.getImage() != null && !vehicle.getImage().trim().isEmpty()) {
                line = line + "|" + vehicle.getImage().trim();
            }

            lines.add(line);
        }

        Files.write(filePath,lines,StandardCharsets.UTF_8
        );
    }

}
