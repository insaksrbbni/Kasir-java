package view;

import config.Koneksi;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class MasterKategori extends JFrame {
    private JTextField txtNamaKategori;
    private JButton btnTambah, btnUbah, btnHapus;
    private JTable tabelKategori;
    private DefaultTableModel tableModel;
    private String idTerpilih = ""; // Untuk menampung ID saat baris tabel diklik

    public MasterKategori() {
        setTitle("Master Data Kategori Barang");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE); // Hanya menutup form ini, bukan seluruh aplikasi
        setLocationRelativeTo(null);

        // --- 1. MEMBUAT KOMPONEN UI ---
        JLabel lblForm = new JLabel("FORM KATEGORI");
        lblForm.setFont(new Font("Arial", Font.BOLD, 14));
        JLabel lblNama = new JLabel("Nama Kategori:");
        txtNamaKategori = new JTextField(20);

        btnTambah = new JButton("Tambah");
        btnUbah = new JButton("Ubah");
        btnHapus = new JButton("Hapus");

        // Desain Tombol (FlatLaf Style)
        btnTambah.setBackground(new Color(40, 167, 69));
        btnTambah.setForeground(Color.WHITE);
        btnUbah.setBackground(new Color(0, 123, 255));
        btnUbah.setForeground(Color.WHITE);
        btnHapus.setBackground(new Color(220, 53, 69));
        btnHapus.setForeground(Color.WHITE);

        // --- 2. MEMBUAT TABEL DATA ---
        String[] kolom = {"ID Kategori", "Nama Kategori"};
        tableModel = new DefaultTableModel(kolom, 0);
        tabelKategori = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tabelKategori);

        // --- 3. MENYUSUN LAYOUT ---
        JPanel panelInput = new JPanel(new GridBagLayout());
        panelInput.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Atur posisi komponen input di sini sesuai kebutuhan layout
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panelInput.add(lblForm, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        panelInput.add(lblNama, gbc);
        gbc.gridx = 1; gbc.gridy = 1;
        panelInput.add(txtNamaKategori, gbc);

        // Panel Khusus Tombol aksi
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        panelInput.add(panelTombol, gbc);

        // Gabungkan ke Frame Utama
        setLayout(new BorderLayout());
        add(panelInput, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // Ambil data dari MySQL saat form dibuka
        muatDataTabel();

        // Aksi Tombol Tambah
        btnTambah.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tambahKategori();
            }
        });

        // Aksi saat baris tabel diklik (Mengambil ID dan Nama)
        tabelKategori.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent evt) {
                int baris = tabelKategori.getSelectedRow();
                if (baris != -1) {
                    idTerpilih = tableModel.getValueAt(baris, 0).toString();
                    txtNamaKategori.setText(tableModel.getValueAt(baris, 1).toString());
                }
            }
        });

        // Aksi Tombol Ubah
        btnUbah.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                ubahKategori();
            }
        });

        // Aksi Tombol Hapus (Tambahkan jika diperlukan di masa mendatang)
        btnHapus.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                hapusKategori();
            }
        });
    }

    // Fungsi Pembantu CRUD (Pastikan kamu melengkapinya sesuai logika database db_kasir)
    private void muatDataTabel() {
        tableModel.setRowCount(0);
        try {
            Connection conn = Koneksi.getKoneksi();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM kategori");
            while (rs.next()) {
                Object[] data = {rs.getInt("id_kategori"), rs.getString("nama_kategori")};
                tableModel.addRow(data);
            }
        } catch (Exception e) {
            System.out.println("Gagal muat data tabel: " + e.getMessage());
        }
    }

    private void tambahKategori() {
        if(txtNamaKategori.getText().isEmpty()) return;
        try {
            Connection conn = Koneksi.getKoneksi();
            String sql = "INSERT INTO kategori (nama_kategori) VALUES (?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, txtNamaKategori.getText());
            ps.executeUpdate();
            txtNamaKategori.setText("");
            muatDataTabel();
        } catch (Exception e) {
            System.out.println("Gagal tambah data: " + e.getMessage());
        }
    }

    private void ubahKategori() {
        if(idTerpilih.isEmpty() || txtNamaKategori.getText().isEmpty()) return;
        try {
            Connection conn = Koneksi.getKoneksi();
            String sql = "UPDATE kategori SET nama_kategori = ? WHERE id_kategori = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, txtNamaKategori.getText());
            ps.setString(2, idTerpilih);
            ps.executeUpdate();
            txtNamaKategori.setText("");
            idTerpilih = "";
            muatDataTabel();
        } catch (Exception e) {
            System.out.println("Gagal ubah data: " + e.getMessage());
        }
    }

    private void hapusKategori() {
        if(idTerpilih.isEmpty()) return;
        try {
            Connection conn = Koneksi.getKoneksi();
            String sql = "DELETE FROM kategori WHERE id_kategori = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, idTerpilih);
            ps.executeUpdate();
            txtNamaKategori.setText("");
            idTerpilih = "";
            muatDataTabel();
        } catch (Exception e) {
            System.out.println("Gagal hapus data: " + e.getMessage());
        }
    }
}