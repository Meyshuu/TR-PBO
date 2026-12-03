package id.tiketbus;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class App {

    private App() {
    }

    public static void main(String[] args) {
        // Pembuatan komponen Swing dan koneksi database berjalan pada thread GUI.
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                new TiketBusFrame(new Database()).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Gagal menjalankan aplikasi",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
