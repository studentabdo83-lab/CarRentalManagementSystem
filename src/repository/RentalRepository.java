package repository;
import model.Rental;
import model.RentalStatus;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
public class RentalRepository {

public List<Rental> getAllRentals() throws IOException {

    List<Rental> rentals = new ArrayList<>();

    Path filePath = Paths.get("data", "rentals.txt");

    if (!Files.exists(filePath)) {
        Files.createDirectories(filePath.getParent());
        Files.createFile(filePath);
        return rentals;
    }

    List<String> lines = Files.readAllLines(
            filePath,
            StandardCharsets.UTF_8
    );

    for (String line : lines) {

        if (line.trim().isEmpty()) {
            continue;
        }

        String[] parts = line.split("\\|", -1);

        if (parts.length != 10) {
            continue;
        }

        Rental rental = new Rental(
                parts[0],
                parts[1],
                parts[2],
                parts[3],
                LocalDate.parse(parts[4]),
                LocalDate.parse(parts[5]),
                parts[6].isEmpty() ? null : LocalDate.parse(parts[6]),
                Double.parseDouble(parts[7]),
                Double.parseDouble(parts[8]),
                RentalStatus.valueOf(parts[9])
        );

        rentals.add(rental);
    }

    return rentals;
}

}
