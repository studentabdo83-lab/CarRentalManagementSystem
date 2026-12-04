package gui;

import javax.swing.JFrame;

public class ReportsFrame extends JFrame {

    public ReportsFrame() {

        setTitle("Reports");

        setSize(950, 550);

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLocationRelativeTo(null);

        setContentPane(new ReportPanel());
    }
}
