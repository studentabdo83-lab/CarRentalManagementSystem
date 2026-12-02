package repository;

import model.VehicleType;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class VehicleTypeRepository {

    private final Path filePath =
            Paths.get("data", "vehicle_types.txt");

    private void ensureFileExists() throws IOException {

        if (!Files.exists(filePath)) {
            Files.createDirectories(filePath.getParent());
            Files.createFile(filePath);
        }
    }

    public List<VehicleType> getAllVehicleTypes()throws IOException {

        ensureFileExists();

        List<VehicleType> types = new ArrayList<>();

        List<String> lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);

        for (String line : lines) {

            if (line.trim().isEmpty()) {
                continue;
            }

            String[] data = line.split("\\|", -1);

            if (data.length != 3) {
                continue;
            }

            VehicleType type = new VehicleType(
                    data[0],
                    data[1],
                    data[2]
            );

            types.add(type);
        }

        return types;
    }

    public VehicleType findVehicleTypeById(String id)throws IOException {

        List<VehicleType> types = getAllVehicleTypes();

        for (VehicleType type : types) {

            if (type.getId().equalsIgnoreCase(id)) {
                return type;
            }
        }

        return null;
    }

    public void addVehicleType(VehicleType type)throws IOException {

        if (findVehicleTypeById(type.getId()) != null) {

        throw new IllegalArgumentException("Vehicle Type ID already exists.");
        }

        List<VehicleType> types = getAllVehicleTypes();

        types.add(type);

        saveAllVehicleTypes(types);
    }

    public boolean updateVehicleType(VehicleType updatedType)throws IOException {

        List<VehicleType> types = getAllVehicleTypes();

        for (int i = 0; i < types.size(); i++) {

            if (types.get(i).getId().equalsIgnoreCase(updatedType.getId())) {

                types.set(i, updatedType);

                saveAllVehicleTypes(types);

                return true;
            }
        }

        return false;
    }

    public boolean deleteVehicleType(String id)throws IOException {

        List<VehicleType> types = getAllVehicleTypes();

    for (int i = 0; i < types.size(); i++) {
        if (types.get(i).getId().equalsIgnoreCase(id)) {
            types.remove(i);
            saveAllVehicleTypes(types);
            return true;
        }
    }

    return false;
}

    public void saveAllVehicleTypes(List<VehicleType> types)throws IOException {

        ensureFileExists();

        List<String> lines = new ArrayList<>();

        for (VehicleType type : types) {

            String line =
                    type.getId() + "|" +
                    type.getName() + "|" +
                    type.getDescription();

            lines.add(line);
        }

        Files.write(filePath,lines,StandardCharsets.UTF_8);
    }

}
