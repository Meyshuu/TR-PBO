package id.tiketbus;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

public class TiketBusFrame extends JFrame {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter
            .ofPattern("uuuu-MM-dd HH:mm").withResolverStyle(ResolverStyle.STRICT);
    private Database database;
    private Database.Member currentMember;
    private boolean adminLoggedIn;
    private String currentAdmin;
    private DefaultTableModel memberBookingModel;
    private DefaultTableModel tripModel;
    private DefaultTableModel adminBookingModel;

    // Konstruktor preview NetBeans tidak membuka database atau mengubah data.
    public TiketBusFrame() {
        initComponents();
        initializeTableModels();
        setSize(1100, 720);
        setLocationRelativeTo(null);
    }

    // Aplikasi menggunakan konstruktor ini untuk menghubungkan database dan alur UI.
    public TiketBusFrame(Database database) {
        this();
        this.database = Objects.requireNonNull(database, "database");
        connectActions();
        refreshMemberTrips();
        refreshTrips();
        refreshBookings();
    }

    private void initializeTableModels() {
        memberBookingModel = model("ID", "Bus", "Rute", "Keberangkatan",
                "Kursi", "Harga (Rp)", "Status", "Dipesan");
        tripModel = model("ID", "Bus", "Asal", "Tujuan",
                "Keberangkatan", "Harga (Rp)", "Kapasitas");
        adminBookingModel = model("ID", "Member", "Telepon", "Bus",
                "Rute", "Keberangkatan", "Kursi", "Harga (Rp)", "Status", "Dipesan");
        capacity.setModel(new SpinnerNumberModel(40, 1, 1000, 1));
        memberBookings.setModel(memberBookingModel);
        tripsTable.setModel(tripModel);
        adminBookings.setModel(adminBookingModel);
    }

    // Listener dipasang setelah initComponents agar kode hasil GUI Builder tetap terpisah.
    private void connectActions() {
        memberLoginButton.addActionListener(event -> registerMember());
        memberSaveButton.addActionListener(event -> updateProfile());
        memberLogoutButton.addActionListener(event -> logoutMember());
        bookButton.addActionListener(event -> bookTicket());
        rescheduleButton.addActionListener(event -> rescheduleTicket());
        cancelButton.addActionListener(event -> cancelTicket());
        refreshTripsButton.addActionListener(event -> refreshMemberTrips());
        createTripButton.addActionListener(event -> createTrip());
        updateTripButton.addActionListener(event -> updateTrip());
        deleteTripButton.addActionListener(event -> deleteTrip());
        clearTripButton.addActionListener(event -> clearTripForm());
        refreshAdminButton.addActionListener(event -> refreshTrips());
        addAdminButton.addActionListener(event -> addAdmin());
        deleteAdminButton.addActionListener(event -> removeAdmin());
        logoutAdminButton.addActionListener(event -> logoutAdmin());
        mainTabs.addChangeListener(event -> {
            if (mainTabs.getSelectedIndex() == 1 && !adminLoggedIn && !loginAdmin()) {
                mainTabs.setSelectedIndex(0);
            }
        });
        tripsTable.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillTripForm();
            }
        });
    }

    // ===== Proses perubahan login admin =====
    private boolean loginAdmin() {
        JTextField username = new JTextField(15);
        JPasswordField password = new JPasswordField(15);
        JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));
        panel.add(new JLabel("Username:"));
        panel.add(username);
        panel.add(new JLabel("Password:"));
        panel.add(password);

        int result = JOptionPane.showConfirmDialog(this, panel, "Login Admin",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return false;
        }

        char[] passwordValue = password.getPassword();
        try {
            boolean valid = database.authenticateAdmin(username.getText().trim(), passwordValue);
            if (valid) {
                adminLoggedIn = true;
                currentAdmin = username.getText().trim();
                message("Login Admin berhasil!");
                return true;
            }
            message("Username atau password salah!");
            return false;
        } catch (SQLException e) {
            message("Gagal melakukan login: " + e.getMessage());
            return false;
        } finally {
            Arrays.fill(passwordValue, '\0');
        }
    }

    // ===== Fitur logout admin =====
    private void logoutAdmin() {
        adminLoggedIn = false;
        currentAdmin = null;
        mainTabs.setSelectedIndex(0);
        message("Admin berhasil logout.");
    }

    private void requireAdmin() {
        if (!adminLoggedIn || currentAdmin == null) {
            throw new IllegalArgumentException("Login admin terlebih dahulu.");
        }
    }

    private void addAdmin() {
        run(() -> {
            requireAdmin();
            JTextField name = new JTextField(15);
            JPasswordField password = new JPasswordField(15);
            JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));
            panel.add(new JLabel("Username baru:"));
            panel.add(name);
            panel.add(new JLabel("Password (min. 8):"));
            panel.add(password);
            if (JOptionPane.showConfirmDialog(this, panel, "Tambah Admin",
                    JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
                return;
            }
            char[] value = password.getPassword();
            try {
                database.createAdmin(required(name.getText(), "Username"), value);
                message("Admin baru berhasil ditambahkan.");
            } finally {
                Arrays.fill(value, '\0');
            }
        });
    }

    private void removeAdmin() {
        run(() -> {
            requireAdmin();
            List<String> names = database.getOtherAdmins(currentAdmin);
            if (names.isEmpty()) {
                message("Tidak ada admin lain untuk dihapus.");
                return;
            }
            String target = (String) JOptionPane.showInputDialog(this, "Pilih akun admin lain:",
                    "Hapus Admin", JOptionPane.PLAIN_MESSAGE, null, names.toArray(), names.get(0));
            if (target == null) {
                return;
            }
            if (JOptionPane.showConfirmDialog(this, "Hapus admin " + target + "?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                database.deleteAdmin(currentAdmin, target);
                message("Admin berhasil dihapus.");
            }
        });
    }

    private Integer chooseSeat(Database.Trip trip, int exceptBookingId) throws SQLException {
        List<Integer> available = database.availableSeats(trip.id(), exceptBookingId);
        if (available.isEmpty()) {
            message("Tidak ada kursi tersedia.");
            return null;
        }
        return (Integer) JOptionPane.showInputDialog(this,
                "Pilih nomor kursi yang tersedia (kapasitas " + trip.capacity() + "):",
                "Pilih Kursi - " + trip.busName(), JOptionPane.PLAIN_MESSAGE,
                null, available.toArray(), available.get(0));
    }

    // Nomor telepon menjadi kunci untuk menemukan atau membuat profil member.
    private void registerMember() {
        run(() -> {
            String name = required(memberName.getText(), "Nama");
            String phone = required(memberPhone.getText(), "Nomor telepon");
            currentMember = database.findOrCreateMember(name, phone);
            memberName.setText(currentMember.name());
            memberPhone.setText(currentMember.phone());
            refreshMemberBookings();
            message("Profil member siap digunakan.");
        });
    }

    // ===== Fitur logout member =====
    private void logoutMember() {
        run(() -> {
            requireMember();
            currentMember = null;
            memberName.setText("");
            memberPhone.setText("");
            refreshMemberBookings();
            message("Member berhasil logout.");
        });
    }

    private void updateProfile() {
        run(() -> {
            requireMember();
            currentMember = new Database.Member(currentMember.id(), required(memberName.getText(), "Nama"),
                    required(memberPhone.getText(), "Nomor telepon"));
            database.updateMember(currentMember);
            refreshMemberBookings();
            message("Profil berhasil diperbarui.");
        });
    }

    // Membuat pesanan baru; data ketersediaan dan tabel diperbarui setelah berhasil.
    private void bookTicket() {
        run(() -> {
            requireMember();
            Database.Trip trip = selectedTrip();
            Integer seat = chooseSeat(trip, 0);
            if (seat == null) {
                return;
            }
            int id = database.book(currentMember.id(), trip.id(), seat);
            refreshMemberTrips();
            refreshMemberBookings();
            refreshBookings();
            message("Tiket berhasil dipesan. Nomor pemesanan: " + id);
        });
    }

    // Jadwal baru diambil dari pilihan perjalanan dan diterapkan ke pesanan aktif.
    private void rescheduleTicket() {
        run(() -> {
            requireMember();
            Database.Booking booking = selectedMemberBooking();
            Database.Trip trip = selectedTrip();
            Integer seat = chooseSeat(trip, booking.id());
            if (seat == null) {
                return;
            }
            database.reschedule(booking.id(), currentMember.id(), trip.id(), seat);
            refreshMemberTrips();
            refreshMemberBookings();
            refreshBookings();
            message("Jadwal pemesanan berhasil diubah.");
        });
    }

    // Konfirmasi ditampilkan sebelum status pesanan diubah menjadi dibatalkan.
    private void cancelTicket() {
        run(() -> {
            requireMember();
            Database.Booking booking = selectedMemberBooking();
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Batalkan pemesanan #" + booking.id() + "? Pembatalan tidak dapat dikembalikan dan tanpa refund.",
                    "Konfirmasi pembatalan", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                database.cancel(booking.id(), currentMember.id());
                refreshMemberTrips();
                refreshMemberBookings();
                refreshBookings();
                message("Pemesanan dibatalkan. Tidak ada refund.");
            }
        });
    }

    // ID nol menandakan data baru; Database menyimpannya sebagai perjalanan baru.
    private void createTrip() {
        run(() -> {
            database.saveTrip(readTripForm(0));
            refreshTrips();
            refreshMemberTrips();
            refreshBookings();
            clearTripForm();
            message("Perjalanan berhasil ditambahkan.");
        });
    }

    // Perjalanan yang sedang dipilih menentukan baris database yang diperbarui.
    private void updateTrip() {
        run(() -> {
            int id = selectedTripId();
            database.saveTrip(readTripForm(id));
            refreshTrips();
            refreshMemberTrips();
            refreshBookings();
            message("Perjalanan berhasil diperbarui.");
        });
    }

    private void deleteTrip() {
        run(() -> {
            int id = selectedTripId();
            int confirm = JOptionPane.showConfirmDialog(this, "Hapus perjalanan terpilih?",
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                database.deleteTrip(id);
                refreshTrips();
                refreshMemberTrips();
                clearTripForm();
                message("Perjalanan berhasil dihapus.");
            }
        });
    }

    // Validasi dan konversi nilai form dilakukan sebelum data dikirim ke database.
    private Database.Trip readTripForm(int id) {
        String bus = required(busName.getText(), "Nama bus");
        String from = required(origin.getText(), "Asal");
        String to = required(destination.getText(), "Tujuan");
        LocalDateTime time;
        try {
            time = parseDeparture(departure.getText());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format keberangkatan harus yyyy-MM-dd HH:mm.");
        }
        long amount;
        try {
            amount = Long.parseLong(required(price.getText(), "Harga"));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Harga harus berupa bilangan bulat.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Harga harus lebih dari 0.");
        }
        return new Database.Trip(id, bus, from, to, time.toString().replace('T', ' '), amount,
                (Integer) capacity.getValue(), (Integer) capacity.getValue());
    }

    static LocalDateTime parseDeparture(String value) {
        return LocalDateTime.parse(required(value, "Waktu keberangkatan"), DATE_FORMAT);
    }

    // Memuat ulang data database ke komponen GUI setelah ada perubahan.
    private void refreshMemberTrips() {
        run(() -> {
            List<Database.Trip> available = database.getTrips();
            memberTrips.removeAllItems();
            for (Database.Trip trip : available) {
                memberTrips.addItem(trip);
            }
        });
    }

    private void refreshTrips() {
        run(() -> {
            tripModel.setRowCount(0);
            for (Database.Trip trip : database.getTrips()) {
                tripModel.addRow(new Object[]{trip.id(), trip.busName(), trip.origin(), trip.destination(),
                    trip.departure(), trip.price(), trip.capacity()});
            }
        });
    }

    private void refreshMemberBookings() {
        run(() -> {
            memberBookingModel.setRowCount(0);
            if (currentMember != null) {
                for (Database.Booking booking : database.getBookings(currentMember.id())) {
                    memberBookingModel.addRow(bookingRow(booking, false));
                }
            }
        });
    }

    private void refreshBookings() {
        run(() -> {
            adminBookingModel.setRowCount(0);
            for (Database.Booking booking : database.getBookings(null)) {
                adminBookingModel.addRow(bookingRow(booking, true));
            }
        });
    }

    private Object[] bookingRow(Database.Booking booking, boolean includeMember) {
        if (includeMember) {
            return new Object[]{booking.id(), booking.memberName(), booking.memberPhone(), booking.busName(),
                booking.route(), booking.departure(), booking.seat(), booking.price(), booking.status(), booking.createdAt()};
        }
        return new Object[]{booking.id(), booking.busName(), booking.route(), booking.departure(),
            booking.seat(), booking.price(), booking.status(), booking.createdAt()};
    }

    // Mengisi form dari baris terpilih agar admin dapat mengedit data perjalanan.
    private void fillTripForm() {
        int row = tripsTable.getSelectedRow();
        if (row < 0) {
            return;
        }
        busName.setText(tripModel.getValueAt(row, 1).toString());
        origin.setText(tripModel.getValueAt(row, 2).toString());
        destination.setText(tripModel.getValueAt(row, 3).toString());
        departure.setText(tripModel.getValueAt(row, 4).toString());
        price.setText(tripModel.getValueAt(row, 5).toString());
        capacity.setValue(tripModel.getValueAt(row, 6));
    }

    private void clearTripForm() {
        busName.setText("");
        origin.setText("");
        destination.setText("");
        departure.setText("");
        price.setText("");
        capacity.setValue(40);
        tripsTable.clearSelection();
    }

    // Menolak operasi yang membutuhkan pilihan jika tabel belum memiliki baris terpilih.
    private int selectedTripId() {
        int row = tripsTable.getSelectedRow();
        if (row < 0) {
            throw new IllegalArgumentException("Pilih perjalanan pada tabel terlebih dahulu.");
        }
        return ((Number) tripModel.getValueAt(row, 0)).intValue();
    }

    // Memastikan pesanan milik member ini masih aktif sebelum diubah atau dibatalkan.
    private Database.Booking selectedMemberBooking() throws SQLException {
        int row = memberBookings.getSelectedRow();
        if (row < 0) {
            throw new IllegalArgumentException("Pilih pemesanan pada tabel terlebih dahulu.");
        }
        int id = ((Number) memberBookingModel.getValueAt(row, 0)).intValue();
        for (Database.Booking booking : database.getBookings(currentMember.id())) {
            if (booking.id() == id) {
                if (!booking.status().equals("AKTIF")) {
                    throw new IllegalArgumentException("Pemesanan yang sudah dibatalkan tidak dapat diubah.");
                }
                return booking;
            }
        }
        throw new IllegalArgumentException("Pemesanan tidak ditemukan.");
    }

    private Database.Trip selectedTrip() {
        Database.Trip trip = (Database.Trip) memberTrips.getSelectedItem();
        if (trip == null) {
            throw new IllegalArgumentException("Belum ada perjalanan yang tersedia.");
        }
        return trip;
    }

    private void requireMember() {
        if (currentMember == null) {
            throw new IllegalArgumentException("Daftar / masuk member terlebih dahulu.");
        }
    }

    private static String required(String value, String label) {
        String result = value.trim();
        if (result.isEmpty()) {
            throw new IllegalArgumentException(label + " wajib diisi.");
        }
        return result;
    }

    // Satu penanganan error untuk operasi GUI yang dapat gagal di database atau validasi.
    private void run(SqlAction action) {
        try {
            action.run();
        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Tidak dapat memproses",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void message(String text) {
        JOptionPane.showMessageDialog(this, text, "Tiket Bus", JOptionPane.INFORMATION_MESSAGE);
    }

    // Model tabel tidak dapat diedit langsung; perubahan harus melalui form dan tombol.
    private static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    @FunctionalInterface
    private interface SqlAction {
        void run() throws SQLException;
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        mainTabs = new javax.swing.JTabbedPane();
        memberPanel = new javax.swing.JPanel();
        memberTopPanel = new javax.swing.JPanel();
        memberProfilePanel = new javax.swing.JPanel();
        memberNameLabel = new javax.swing.JLabel();
        memberName = new javax.swing.JTextField();
        memberPhoneLabel = new javax.swing.JLabel();
        memberPhone = new javax.swing.JTextField();
        memberLoginButton = new javax.swing.JButton();
        memberSaveButton = new javax.swing.JButton();
        memberLogoutButton = new javax.swing.JButton();
        memberBookingActionsPanel = new javax.swing.JPanel();
        memberTripsLabel = new javax.swing.JLabel();
        memberTrips = new javax.swing.JComboBox();
        bookButton = new javax.swing.JButton();
        rescheduleButton = new javax.swing.JButton();
        cancelButton = new javax.swing.JButton();
        refreshTripsButton = new javax.swing.JButton();
        memberBookingsScrollPane = new javax.swing.JScrollPane();
        memberBookings = new javax.swing.JTable();
        memberHelpLabel = new javax.swing.JLabel();
        adminPanel = new javax.swing.JPanel();
        adminHeaderPanel = new javax.swing.JPanel();
        adminFormPanel = new javax.swing.JPanel();
        busNameLabel = new javax.swing.JLabel();
        busName = new javax.swing.JTextField();
        originLabel = new javax.swing.JLabel();
        origin = new javax.swing.JTextField();
        destinationLabel = new javax.swing.JLabel();
        destination = new javax.swing.JTextField();
        departureLabel = new javax.swing.JLabel();
        departure = new javax.swing.JTextField();
        priceLabel = new javax.swing.JLabel();
        price = new javax.swing.JTextField();
        capacityLabel = new javax.swing.JLabel();
        capacity = new javax.swing.JSpinner();
        adminActionsPanel = new javax.swing.JPanel();
        createTripButton = new javax.swing.JButton();
        updateTripButton = new javax.swing.JButton();
        deleteTripButton = new javax.swing.JButton();
        clearTripButton = new javax.swing.JButton();
        refreshAdminButton = new javax.swing.JButton();
        addAdminButton = new javax.swing.JButton();
        deleteAdminButton = new javax.swing.JButton();
        logoutAdminButton = new javax.swing.JButton();
        adminDataTabs = new javax.swing.JTabbedPane();
        tripsScrollPane = new javax.swing.JScrollPane();
        tripsTable = new javax.swing.JTable();
        adminBookingsScrollPane = new javax.swing.JScrollPane();
        adminBookings = new javax.swing.JTable();
        adminHelpLabel = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Tiket Bus - Reservasi Perjalanan");

        memberPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        memberPanel.setLayout(new java.awt.BorderLayout());

        memberTopPanel.setLayout(new java.awt.GridLayout(2, 1));

        memberProfilePanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        memberNameLabel.setText("Nama member:");
        memberProfilePanel.add(memberNameLabel);

        memberName.setColumns(18);
        memberName.setToolTipText("");
        memberProfilePanel.add(memberName);

        memberPhoneLabel.setText("Nomor telepon:");
        memberProfilePanel.add(memberPhoneLabel);
        memberPhone.setColumns(16);
        memberProfilePanel.add(memberPhone);

        memberLoginButton.setText("Daftar / Masuk");
        memberProfilePanel.add(memberLoginButton);

        memberSaveButton.setText("Simpan Profil");
        memberProfilePanel.add(memberSaveButton);

        memberLogoutButton.setText("Logout Member");
        memberProfilePanel.add(memberLogoutButton);


        memberTopPanel.add(memberProfilePanel);

        memberBookingActionsPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        memberTripsLabel.setText("Perjalanan tersedia:");
        memberBookingActionsPanel.add(memberTripsLabel);
        memberBookingActionsPanel.add(memberTrips);

        bookButton.setText("Pesan Tiket");
        memberBookingActionsPanel.add(bookButton);

        rescheduleButton.setText("Ubah Jadwal");
        memberBookingActionsPanel.add(rescheduleButton);

        cancelButton.setText("Batalkan (tanpa refund)");
        memberBookingActionsPanel.add(cancelButton);

        refreshTripsButton.setText("Muat Ulang Perjalanan");
        memberBookingActionsPanel.add(refreshTripsButton);

        memberTopPanel.add(memberBookingActionsPanel);

        memberPanel.add(memberTopPanel, java.awt.BorderLayout.NORTH);

        memberBookingsScrollPane.setViewportView(memberBookings);

        memberPanel.add(memberBookingsScrollPane, java.awt.BorderLayout.CENTER);

        memberHelpLabel.setText("Catatan: pembatalan pesanan tidak mengembalikan dana.");
        memberPanel.add(memberHelpLabel, java.awt.BorderLayout.SOUTH);

        mainTabs.addTab("Member - Pemesanan", memberPanel);

        adminPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 12, 12, 12));
        adminPanel.setLayout(new java.awt.BorderLayout());

        adminHeaderPanel.setLayout(new java.awt.BorderLayout());

        adminFormPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        busNameLabel.setText("Nama bus:");
        adminFormPanel.add(busNameLabel);
        busName.setColumns(16);
        adminFormPanel.add(busName);

        originLabel.setText("Asal:");
        adminFormPanel.add(originLabel);
        origin.setColumns(12);
        adminFormPanel.add(origin);

        destinationLabel.setText("Tujuan:");
        adminFormPanel.add(destinationLabel);
        destination.setColumns(12);
        adminFormPanel.add(destination);

        departureLabel.setText("Berangkat (yyyy-MM-dd HH:mm):");
        adminFormPanel.add(departureLabel);
        departure.setColumns(20);
        adminFormPanel.add(departure);

        priceLabel.setText("Harga (Rp):");
        adminFormPanel.add(priceLabel);
        price.setColumns(14);
        adminFormPanel.add(price);

        capacityLabel.setText("Kapasitas:");
        adminFormPanel.add(capacityLabel);
        adminFormPanel.add(capacity);

        adminHeaderPanel.add(adminFormPanel, java.awt.BorderLayout.NORTH);

        adminActionsPanel.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));

        createTripButton.setText("Tambah Perjalanan");
        adminActionsPanel.add(createTripButton);

        updateTripButton.setText("Simpan Perubahan");
        adminActionsPanel.add(updateTripButton);

        deleteTripButton.setText("Hapus Perjalanan");
        adminActionsPanel.add(deleteTripButton);

        clearTripButton.setText("Bersihkan Form");
        adminActionsPanel.add(clearTripButton);

        refreshAdminButton.setText("Muat Ulang");
        adminActionsPanel.add(refreshAdminButton);

        addAdminButton.setText("Tambah Admin");
        adminActionsPanel.add(addAdminButton);

        deleteAdminButton.setText("Hapus Admin");
        adminActionsPanel.add(deleteAdminButton);

        logoutAdminButton.setText("Logout Admin");
        adminActionsPanel.add(logoutAdminButton);

        adminHeaderPanel.add(adminActionsPanel, java.awt.BorderLayout.SOUTH);

        adminPanel.add(adminHeaderPanel, java.awt.BorderLayout.NORTH);

        tripsScrollPane.setViewportView(tripsTable);

        adminDataTabs.addTab("Daftar Perjalanan", tripsScrollPane);

        adminBookingsScrollPane.setViewportView(adminBookings);

        adminDataTabs.addTab("Rekap Pemesanan Member", adminBookingsScrollPane);

        adminPanel.add(adminDataTabs, java.awt.BorderLayout.CENTER);

        adminHelpLabel.setText("Kapasitas tidak boleh dikurangi hingga menghilangkan kursi aktif; perjalanan dengan riwayat tidak dapat dihapus.");
        adminPanel.add(adminHelpLabel, java.awt.BorderLayout.SOUTH);

        mainTabs.addTab("Admin - Kelola Bus", adminPanel);

        getContentPane().add(mainTabs, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addAdminButton;
    private javax.swing.JPanel adminActionsPanel;
    private javax.swing.JTable adminBookings;
    private javax.swing.JScrollPane adminBookingsScrollPane;
    private javax.swing.JTabbedPane adminDataTabs;
    private javax.swing.JPanel adminFormPanel;
    private javax.swing.JPanel adminHeaderPanel;
    private javax.swing.JLabel adminHelpLabel;
    private javax.swing.JPanel adminPanel;
    private javax.swing.JButton bookButton;
    private javax.swing.JTextField busName;
    private javax.swing.JLabel busNameLabel;
    private javax.swing.JButton cancelButton;
    private javax.swing.JSpinner capacity;
    private javax.swing.JLabel capacityLabel;
    private javax.swing.JButton clearTripButton;
    private javax.swing.JButton createTripButton;
    private javax.swing.JButton deleteAdminButton;
    private javax.swing.JButton deleteTripButton;
    private javax.swing.JTextField departure;
    private javax.swing.JLabel departureLabel;
    private javax.swing.JTextField destination;
    private javax.swing.JLabel destinationLabel;
    private javax.swing.JButton logoutAdminButton;
    private javax.swing.JTabbedPane mainTabs;
    private javax.swing.JPanel memberBookingActionsPanel;
    private javax.swing.JTable memberBookings;
    private javax.swing.JScrollPane memberBookingsScrollPane;
    private javax.swing.JLabel memberHelpLabel;
    private javax.swing.JButton memberLoginButton;
    private javax.swing.JButton memberLogoutButton;
    private javax.swing.JTextField memberName;
    private javax.swing.JLabel memberNameLabel;
    private javax.swing.JPanel memberPanel;
    private javax.swing.JTextField memberPhone;
    private javax.swing.JLabel memberPhoneLabel;
    private javax.swing.JPanel memberProfilePanel;
    private javax.swing.JButton memberSaveButton;
    private javax.swing.JPanel memberTopPanel;
    private javax.swing.JComboBox memberTrips;
    private javax.swing.JLabel memberTripsLabel;
    private javax.swing.JTextField origin;
    private javax.swing.JLabel originLabel;
    private javax.swing.JTextField price;
    private javax.swing.JLabel priceLabel;
    private javax.swing.JButton refreshAdminButton;
    private javax.swing.JButton refreshTripsButton;
    private javax.swing.JButton rescheduleButton;
    private javax.swing.JScrollPane tripsScrollPane;
    private javax.swing.JTable tripsTable;
    private javax.swing.JButton updateTripButton;
    // End of variables declaration//GEN-END:variables
}
