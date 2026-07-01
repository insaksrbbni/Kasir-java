package view;

import config.Koneksi;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class MasterPengguna extends JFrame {
    private JTextField txtUsername, txtNamaLengkap;
    private JPasswordField txtPassword;
    private JComboBox<String> cbRole;
    private JButton btnTambah, btnUbah, btnHapus;
    private JTable tabelPengguna;
    private DefaultTableModel tableModel;
    private String idTerpilih = ""; // Menampung ID saat baris tabel diklik

    public MasterPengguna() {
        setTitle("Master Data Pengguna / User");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // --- 1. MEMBUAT KOMPONEN UI ---
        JLabel lblForm = new JLabel("FORM KELOLA USER KASIR");
        lblForm.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel lblUsername = new JLabel("Username:");
        JLabel lblPassword = new JLabel("Password:");
        JLabel lblNama = new JLabel("Nama Lengkap:");
        JLabel lblRole = new JLabel("Hak Akses / Role:");

        txtUsername = new JTextField(20);
        txtPassword = new JPasswordField(20);
        txtNamaLengkap = new JTextField(20);

        // JComboBox untuk pilihan Role
        String[] pilihanRole = {"Admin", "Kasir"};
        cbRole = new JComboBox<>(pilihanRole);

        btnTambah = new JButton("Tambah");
        btnUbah = new JButton("Ubah");
        btnHapus = new JButton("Hapus");

        // Style Tombol ala FlatLaf
        btnTambah.setBackground(new Color(40, 167, 69));  btnTambah.setForeground(Color.WHITE);
        btnUbah.setBackground(new Color(0, 123, 255));    btnUbah.setForeground(Color.WHITE);
        btnHapus.setBackground(new Color(220, 53, 69));   btnHapus.setForeground(Color.WHITE);

        // --- 2. MEMBUAT TABEL DATA ---
        // Kolom password sengaja tidak ditampilkan di tabel demi keamanan
        String[] kolom = {"ID User", "Username", "Nama Lengkap", "Role"};
        tableModel = new DefaultTableModel(kolom, 0);
        tabelPengguna = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tabelPengguna);

        // --- 3. MENYUSUN LAYOUT (GridBagLayout) ---
        JPanel panelInput = new JPanel(new GridBagLayout());
        panelInput.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Judul Form
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panelInput.add(lblForm, gbc);

        // Baris Inputan
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; panelInput.add(lblUsername, gbc);
        gbc.gridx = 1; gbc.gridy = 1; panelInput.add(txtUsername, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panelInput.add(lblPassword, gbc);
        gbc.gridx = 1; gbc.gridy = 2; panelInput.add(txtPassword, gbc);

        gbc.gridx = 0; gbc.gridy = 3; panelInput.add(lblNama, gbc);
        gbc.gridx = 1; gbc.gridy = 3; panelInput.add(txtNamaLengkap, gbc);

        gbc.gridx = 0; gbc.gridy = 4; panelInput.add(lblRole, gbc);
        gbc.gridx = 1; gbc.gridy = 4; panelInput.add(cbRole, gbc);

        // Panel Tombol Aksi
        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        panelInput.add(panelTombol, gbc);

        // Satukan ke Frame Utama
        add(panelInput, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // --- 4. LOGIKA & EVENT LISTENER ---
        muatDataTabel();

        // Tombol Tambah Data
        btnTambah.addActionListener(e -> tambahPengguna());

        // Klik Baris Tabel untuk Ambil Data
        tabelPengguna.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int baris = tabelPengguna.getSelectedRow();
                idTerpilih = tableModel.getValueAt(baris, 0).toString();
                txtUsername.setText(tableModel.getValueAt(baris, 1).toString());
                txtNamaLengkap.setText(tableModel.getValueAt(baris, 2).toString());
                cbRole.setSelectedItem(tableModel.getValueAt(baris, 3).toString());
                txtPassword.setText(""); // Kosongkan password demi keamanan saat edit
            }
        });

        // Tombol Ubah Data
        btnUbah.addActionListener(e -> ubahPengguna());

        // Tombol Hapus Data
        btnHapus.addActionListener(e -> hapusPengguna());
    }

    // --- 5. FUNGSI DATABASE (CRUD) ---

    private void muatDataTabel() {
        tableModel.setRowCount(0);
        try {
            Connection conn = Koneksi.getKoneksi();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT id_pengguna, username, nama_lengkap, role FROM pengguna");
            while (rs.next()) {
                Object[] data = {
                        rs.getInt("id_pengguna"),
                        rs.getString("username"),
                        rs.getString("nama_lengkap"),
                        rs.getString("role")
                };
                tableModel.addRow(data);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat tabel: " + e.getMessage());
        }
    }

    private void tambahPengguna() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());
        String nama = txtNamaLengkap.getText();
        String role = cbRole.getSelectedItem().toString();

        if (username.isEmpty() || password.isEmpty() || nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua data wajib diisi!");
            return;
        }

        try {
            Connection conn = Koneksi.getKoneksi();
            String sql = "INSERT INTO pengguna (username, password, nama_lengkap, role) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, nama);
            ps.setString(4, role);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "User baru berhasil didaftarkan!");
            bersihkanForm();
            muatDataTabel();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal tambah user: " + e.getMessage());
        }
    }

    private void ubahPengguna() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());
        String nama = txtNamaLengkap.getText();
        String role = cbRole.getSelectedItem().toString();

        if (idTerpilih.isEmpty() || username.isEmpty() || nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel yang ingin diubah!");
            return;
        }

        try {
            Connection conn = Koneksi.getKoneksi();
            String sql;
            PreparedStatement ps;

            // Jika kolom password diisi, ganti password lama. Jika kosong, pertahankan password lama.
            if (!password.isEmpty()) {
                sql = "UPDATE pengguna SET username=?, password=?, nama_lengkap=?, role=? WHERE id_pengguna=?";
                ps = conn.prepareStatement(sql);
                ps.setString(1, username);
                ps.setString(2, password);
                ps.setString(3, nama);
                ps.setString(4, role);
                ps.setString(5, idTerpilih);
            } else {
                sql = "UPDATE pengguna SET username=?, nama_lengkap=?, role=? WHERE id_pengguna=?";
                ps = conn.prepareStatement(sql);
                ps.setString(1, username);
                ps.setString(2, nama);
                ps.setString(3, role);
                ps.setString(4, idTerpilih);
            }

            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data user berhasil diperbarui!");
            bersihkanForm();
            muatDataTabel();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal ubah user: " + e.getMessage());
        }
    }

    private void hapusPengguna() {
        if (idTerpilih.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel yang ingin dihapus!");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(this, "Hapus user ini?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                Connection conn = Koneksi.getKoneksi();
                String sql = "DELETE FROM pengguna WHERE id_pengguna=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, idTerpilih);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "User berhasil dihapus!");
                bersihkanForm();
                muatDataTabel();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal hapus user: " + e.getMessage());
            }
        }
    }

    private void bersihkanForm() {
        txtUsername.setText("");
        txtPassword.setText("");
        txtNamaLengkap.setText("");
        cbRole.setSelectedIndex(0);
        idTerpilih = "";
    }
}