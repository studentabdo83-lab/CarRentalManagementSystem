package gui;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

public class VehicleFrame extends JFrame {

    private VehiclePanel vehiclePanel;
    private VehicleTypePanel vehicleTypePanel;

    public VehicleFrame() {

        setTitle("Vehicle Management");

        setSize(1000, 650);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        vehiclePanel = new VehiclePanel();
        vehicleTypePanel = new VehicleTypePanel();

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Vehicles", vehiclePanel);

        tabs.addTab("Vehicle Types", vehicleTypePanel);

        add(tabs);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            VehicleFrame frame = new VehicleFrame();

            frame.setVisible(true);
        });
    }
}
