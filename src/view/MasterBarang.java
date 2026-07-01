package view;

import config.Koneksi;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;

public class MasterBarang extends JFrame {
    private JTextField txtNamaBarang, txtHarga, txtStok;
    private JComboBox<String> cbKategori;
    private JButton btnTambah, btnUbah, btnHapus;
    private JTable tabelBarang;
    private DefaultTableModel tableModel;
    private String idTerpilih = "";
    private HashMap<String, Integer> mapKategori = new HashMap<>();

    public MasterBarang() {
        setTitle("Master Data Barang / Produk");
        setSize(700, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // 1. MEMBUAT KOMPONEN UI
        JLabel lblForm = new JLabel("FORM KELOLA DATA BARANG");
        lblForm.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel lblNama = new JLabel("Nama Barang:");
        JLabel lblKategori = new JLabel("Kategori:");
        JLabel lblHarga = new JLabel("Harga Jual (Rp):");
        JLabel lblStok = new JLabel("Stok Awal:");

        txtNamaBarang = new JTextField(20);
        cbKategori = new JComboBox<>();
        txtHarga = new JTextField(20);
        txtStok = new JTextField(20);

        btnTambah = new JButton("Tambah");
        btnUbah = new JButton("Ubah");
        btnHapus = new JButton("Hapus");

        // Style Tombol ala Flat UI
        btnTambah.setBackground(new Color(40, 167, 69));
        btnTambah.setForeground(Color.WHITE);
        btnUbah.setBackground(new Color(0, 123, 255));
        btnUbah.setForeground(Color.WHITE);
        btnHapus.setBackground(new Color(220, 53, 69));
        btnHapus.setForeground(Color.WHITE);

        // 2. MEMBUAT TABEL DATA
        String[] kolom = {"ID Barang", "Nama Barang", "Kategori", "Harga", "Stok"};
        tableModel = new DefaultTableModel(kolom, 0);
        tabelBarang = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tabelBarang);

        // 3. MENYUSUN LAYOUT (GridBagLayout)
        JPanel panelInput = new JPanel(new GridBagLayout());
        panelInput.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panelInput.add(lblForm, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; panelInput.add(lblNama, gbc);
        gbc.gridx = 1; gbc.gridy = 1; panelInput.add(txtNamaBarang, gbc);

        gbc.gridx = 0; gbc.gridy = 2; panelInput.add(lblKategori, gbc);
        gbc.gridx = 1; gbc.gridy = 2; panelInput.add(cbKategori, gbc);

        gbc.gridx = 0; gbc.gridy = 3; panelInput.add(lblHarga, gbc);
        gbc.gridx = 1; gbc.gridy = 3; panelInput.add(txtHarga, gbc);

        gbc.gridx = 0; gbc.gridy = 4; panelInput.add(lblStok, gbc);
        gbc.gridx = 1; gbc.gridy = 4; panelInput.add(txtStok, gbc);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        panelInput.add(panelTombol, gbc);

        add(panelInput, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // 4. METHOD UTAMA
        muatPilihanKategori();
        muatDataTabel();

        // 5. EVENT LISTENER
        btnTambah.addActionListener(e -> tambahBarang());
        btnUbah.addActionListener(e -> ubahBarang());
        btnHapus.addActionListener(e -> hapusBarang());

        tabelBarang.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int baris = tabelBarang.getSelectedRow();
                if (baris != -1) {
                    idTerpilih = tableModel.getValueAt(baris, 0).toString();
                    txtNamaBarang.setText(tableModel.getValueAt(baris, 1).toString());
                    cbKategori.setSelectedItem(tableModel.getValueAt(baris, 2).toString());
                    txtHarga.setText(tableModel.getValueAt(baris, 3).toString());
                    txtStok.setText(tableModel.getValueAt(baris, 4).toString());
                }
            }
        });
    }

    private void muatPilihanKategori() {
        cbKategori.removeAllItems();
        mapKategori.clear();
        try {
            Connection conn = Koneksi.getKoneksi();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM kategori");
            while (rs.next()) {
                String namaKat = rs.getString("nama_kategori");
                int idKat = rs.getInt("id_kategori");
                cbKategori.addItem(namaKat);
                mapKategori.put(namaKat, idKat);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat Kategori: " + e.getMessage());
        }
    }

    private void muatDataTabel() {
        tableModel.setRowCount(0);
        try {
            Connection conn = Koneksi.getKoneksi();
            String sql = "SELECT b.id_barang, b.nama_barang, k.nama_kategori, b.harga, b.stok " +
                    "FROM barang b JOIN kategori k ON b.id_kategori = k.id_kategori";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                Object[] data = {
                        rs.getInt("id_barang"),
                        rs.getString("nama_barang"),
                        rs.getString("nama_kategori"),
                        rs.getInt("harga"),
                        rs.getInt("stok")
                };
                tableModel.addRow(data);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat tabel barang: " + e.getMessage());
        }
    }

    private void tambahBarang() {
        String nama = txtNamaBarang.getText();
        String namaKat = (String) cbKategori.getSelectedItem();
        String hargaStr = txtHarga.getText();
        String stokStr = txtStok.getText();

        if (nama.isEmpty() || namaKat == null || hargaStr.isEmpty() || stokStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Mohon lengkapi semua data!");
            return;
        }

        try {
            int idKategori = mapKategori.get(namaKat);
            int harga = Integer.parseInt(hargaStr);
            int stok = Integer.parseInt(stokStr);

            Connection conn = Koneksi.getKoneksi();
            String sql = "INSERT INTO barang (nama_barang, id_kategori, harga, stok) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nama);
            ps.setInt(2, idKategori);
            ps.setInt(3, harga);
            ps.setInt(4, stok);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Barang berhasil disimpan");
            bersihkanForm();
            muatDataTabel();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Harga dan Stok harus berupa angka!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void ubahBarang() {
        String nama = txtNamaBarang.getText();
        String namaKat = (String) cbKategori.getSelectedItem();
        String hargaStr = txtHarga.getText();
        String stokStr = txtStok.getText();

        if (idTerpilih.isEmpty() || nama.isEmpty() || hargaStr.isEmpty() || stokStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel yang ingin diubah!");
            return;
        }

        try {
            int idKategori = mapKategori.get(namaKat);
            int harga = Integer.parseInt(hargaStr);
            int stok = Integer.parseInt(stokStr);

            Connection conn = Koneksi.getKoneksi();
            String sql = "UPDATE barang SET nama_barang=?, id_kategori=?, harga=?, stok=? WHERE id_barang=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nama);
            ps.setInt(2, idKategori);
            ps.setInt(3, harga);
            ps.setInt(4, stok);
            ps.setString(5, idTerpilih);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Data barang berhasil diperbarui");
            bersihkanForm();
            muatDataTabel();
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Harga dan Stok harus berupa angka!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void hapusBarang() {
        if (idTerpilih.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data di tabel yang ingin dihapus!");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(this, "Apakah Anda yakin ingin menghapus data ini?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                Connection conn = Koneksi.getKoneksi();
                String sql = "DELETE FROM barang WHERE id_barang=?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, idTerpilih);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Barang berhasil dihapus");
                bersihkanForm();
                muatDataTabel();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }

    private void bersihkanForm() {
        idTerpilih = "";
        txtNamaBarang.setText("");
        if (cbKategori.getItemCount() > 0) cbKategori.setSelectedIndex(0);
        txtHarga.setText("");
        txtStok.setText("");
    }
}