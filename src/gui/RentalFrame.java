package gui;

import repository.RentalRepository;
import service.RentalService;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class RentalFrame extends JFrame {

    public RentalFrame(RentalService rentalService) {
        if (rentalService == null) {
            throw new IllegalArgumentException("RentalService cannot be null");
        }

        setTitle("Rental Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(950, 550);
        setLocationRelativeTo(null);
        setContentPane(new RentalPanel(rentalService));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RentalRepository repository = new RentalRepository("rentals.txt");
            RentalService service = new RentalService(repository);

            RentalFrame frame = new RentalFrame(service);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setVisible(true);
        });
    }
}
