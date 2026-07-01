package view;

import LoginForm.LoginForm;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FormUtama extends JFrame {
    private JLabel lblStatusKasir;
    private int idUserLogin;

    public FormUtama(int idUser, String namaKasir, String role) {
        this.idUserLogin = idUser;
        setTitle("Aplikasi Kasir - Dashboard Utama");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        JMenuBar menuBar = new JMenuBar();

        // Menu File
        JMenu menuFile = new JMenu("File");
        JMenuItem itemLogout = new JMenuItem("Logout");
        JMenuItem itemExit = new JMenuItem("Keluar Aplikasi");
        menuFile.add(itemLogout);
        menuFile.add(itemExit);

        // Menu Master Data
        JMenu menuMaster = new JMenu("Master Data");
        JMenuItem itemKategori = new JMenuItem("Data Kategori");
        JMenuItem itemBarang = new JMenuItem("Data Barang");
        JMenuItem itemPengguna = new JMenuItem("Data Pengguna/User");
        menuMaster.add(itemKategori);
        menuMaster.add(itemBarang);
        menuMaster.add(itemPengguna);

        // Menu Transaksi
        JMenu menuTransaksi = new JMenu("Transaksi");
        JMenuItem itemPenjualan = new JMenuItem("Transaksi Kasir (POS)");
        menuTransaksi.add(itemPenjualan);

        // Menu Laporan
        JMenu menuLaporan = new JMenu("Laporan");
        JMenuItem itemLapPenjualan = new JMenuItem("Laporan Penjualan");
        menuLaporan.add(itemLapPenjualan);

        // Gabungkan semua menu ke MenuBar
        menuBar.add(menuFile);
        menuBar.add(menuMaster);
        menuBar.add(menuTransaksi);
        menuBar.add(menuLaporan);
        setJMenuBar(menuBar);

        // --- 2. MEMBUAT DASHBOARD KONTEN (HALAMAN DEPAN) ---
        PanelBackground kontenUtama = new PanelBackground();
        kontenUtama.setLayout(new BorderLayout());

        JLabel lblWelcome = new JLabel("SELAMAT DATANG DI SISTEM KASIR MARDIRA", SwingConstants.CENTER);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblWelcome.setForeground(Color.BLACK);

        kontenUtama.add(lblWelcome, BorderLayout.CENTER);

        // Status Bar di Bagian Bawah
        JPanel panelStatus = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelStatus.setBorder(BorderFactory.createEtchedBorder());
        lblStatusKasir = new JLabel("User Aktif: " + namaKasir + " | Hak Akses: " + role);
        lblStatusKasir.setFont(new Font("Arial", Font.PLAIN, 12));
        panelStatus.add(lblStatusKasir);

        kontenUtama.add(panelStatus, BorderLayout.SOUTH);
        this.setContentPane(kontenUtama);

        // --- 3. HAK AKSES SECURITY ---
        if (role.equalsIgnoreCase("Kasir")) {
            menuMaster.setEnabled(false);
            menuLaporan.setEnabled(false);
        }

        // --- 4. LOGIKA PERPINDAHAN FORM (EVENT LISTENER) ---

        // ✅ Buka Menu Laporan Penjualan
        itemLapPenjualan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new FormLaporan().setVisible(true);
            }
        });

        // ✅ Buka Menu Transaksi POS
        itemPenjualan.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new FormTransaksi(idUserLogin).setVisible(true);
            }
        });

        // ✅ Buka Master Barang
        itemBarang.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new MasterBarang().setVisible(true);
            }
        });

        // ✅ Buka Master Pengguna
        itemPengguna.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new MasterPengguna().setVisible(true);
            }
        });

        // ✅ Buka Master Kategori
        itemKategori.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                new MasterKategori().setVisible(true);
            }
        });

        // Tombol Keluar Aplikasi
        itemExit.addActionListener(e -> System.exit(0));

        // Tombol Logout
        itemLogout.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int opsi = JOptionPane.showConfirmDialog(FormUtama.this, "Yakin ingin logout?", "Logout", JOptionPane.YES_NO_OPTION);
                if (opsi == JOptionPane.YES_OPTION) {
                    new LoginForm().setVisible(true);
                    dispose();
                }
            }
        });
    }
}