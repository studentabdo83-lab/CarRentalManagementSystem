package service;

import model.Vehicle;
import model.VehicleType;

import repository.VehicleRepository;
import repository.VehicleTypeRepository;

import java.io.IOException;
import java.util.List;

public class VehicleTypeService {

    private final VehicleTypeRepository vehicleTypeRepository;
    private final VehicleRepository vehicleRepository;

    public VehicleTypeService() {

        vehicleTypeRepository = new VehicleTypeRepository();
        vehicleRepository = new VehicleRepository();
    }

    public void addVehicleType(VehicleType type)throws IOException {

        validateType(type);

        vehicleTypeRepository.addVehicleType(type);
    }

    public boolean updateVehicleType(VehicleType type)throws IOException {

        validateType(type);

        return vehicleTypeRepository.updateVehicleType(type);
    }

    public List<VehicleType> getAllVehicleTypes()throws IOException {

        return vehicleTypeRepository.getAllVehicleTypes();
    }

    public VehicleType findVehicleTypeById(String id)throws IOException {

        return vehicleTypeRepository.findVehicleTypeById(id);
    }

    public boolean deleteVehicleType(String id)throws IOException {

        VehicleType type =vehicleTypeRepository.findVehicleTypeById(id);

        if (type == null) {
            return false;
        }

        List<Vehicle> vehicles =vehicleRepository.getAllVehicles();

        for (Vehicle vehicle : vehicles) {

            if (vehicle.getTypeId().equalsIgnoreCase(id)) {

                throw new IllegalArgumentException("Cannot delete a type used by a vehicle.");
            }
        }

        return vehicleTypeRepository.deleteVehicleType(id);
    }

    private void validateType(VehicleType type) {

        if (type == null) {
            throw new IllegalArgumentException("Vehicle type cannot be null.");
        }

        if (type.getId() == null ||type.getId().trim().isEmpty()) {

            throw new IllegalArgumentException("Type ID is required.");
        }

        if (type.getName() == null ||type.getName().trim().isEmpty()) {

            throw new IllegalArgumentException("Type name is required.");
        }
    }

}
