package view;

import config.Koneksi;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.HashMap;

public class FormTransaksi extends JFrame {
    private JComboBox<String> cbBarang;
    private JTextField txtHarga, txtJumlah, txtTotalBelanja, txtBayar, txtKembalian;
    private JButton btnTambahKeranjang, btnHapusKeranjang, btnSelesaiTransaksi;
    private JTable tabelKeranjang;
    private DefaultTableModel tableModel;

    private HashMap<String, Integer> mapBarangHarga = new HashMap<>();
    private HashMap<String, Integer> mapBarangId = new HashMap<>();
    private int totalBelanja = 0;
    private int idUser; // Variabel baru untuk menyimpan ID Kasir

    public FormTransaksi(int idUser) {
        this.idUser = idUser; // Simpan ID ke variabel lokal
        setTitle("Transaksi Kasir (Point of Sale)");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // --- 1. MEMBUAT KOMPONEN UI ---
        JLabel lblForm = new JLabel("MENU TRANSAKSI UTAMA (POS)");
        lblForm.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel lblBarang = new JLabel("Pilih Barang:");
        JLabel lblHarga = new JLabel("Harga Satuan:");
        JLabel lblJumlah = new JLabel("Jumlah Beli:");
        JLabel lblTotal = new JLabel("TOTAL BELANJA (Rp):");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 14));

        JLabel lblBayar = new JLabel("Bayar (Rp):");
        JLabel lblKembalian = new JLabel("Kembalian (Rp):");

        cbBarang = new JComboBox<>();
        txtHarga = new JTextField(15);
        txtHarga.setEditable(false); // Tidak boleh diedit manual
        txtJumlah = new JTextField(15);

        txtTotalBelanja = new JTextField("0", 15);
        txtTotalBelanja.setEditable(false);
        txtTotalBelanja.setFont(new Font("Arial", Font.BOLD, 18));
        txtTotalBelanja.setForeground(Color.RED);

        txtBayar = new JTextField(15);
        txtKembalian = new JTextField("0", 15);
        txtKembalian.setEditable(false);

        btnTambahKeranjang = new JButton("Tambah ke Keranjang");
        btnHapusKeranjang = new JButton("Hapus dari Keranjang");
        btnSelesaiTransaksi = new JButton("Selesai & Cetak Transaksi");

        // Styling
        btnTambahKeranjang.setBackground(new Color(6, 123, 255)); btnTambahKeranjang.setForeground(Color.WHITE);
        btnHapusKeranjang.setBackground(new Color(220, 53, 69)); btnHapusKeranjang.setForeground(Color.WHITE);
        btnSelesaiTransaksi.setBackground(new Color(40, 167, 69)); btnSelesaiTransaksi.setForeground(Color.WHITE);
        btnSelesaiTransaksi.setFont(new Font("Arial", Font.BOLD, 14));

        // --- 2. MEMBUAT TABEL KERANJANG BELANJA ---
        String[] kolom = {"ID Barang", "Nama Barang", "Harga Satuan", "Jumlah", "Subtotal"};
        tableModel = new DefaultTableModel(kolom, 0);
        tabelKeranjang = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tabelKeranjang);

        // --- 3. MENYUSUN LAYOUT (GridBagLayout untuk Atas) ---
        JPanel panelAtas = new JPanel(new GridBagLayout());
        panelAtas.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 4;
        panelAtas.add(lblForm, gbc);

        // Input Barang & Jumlah (Kiri)
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; panelAtas.add(lblBarang, gbc);
        gbc.gridx = 1; gbc.gridy = 1; panelAtas.add(cbBarang, gbc);
        gbc.gridx = 0; gbc.gridy = 2; panelAtas.add(lblHarga, gbc);
        gbc.gridx = 1; gbc.gridy = 2; panelAtas.add(txtHarga, gbc);
        gbc.gridx = 0; gbc.gridy = 3; panelAtas.add(lblJumlah, gbc);
        gbc.gridx = 1; gbc.gridy = 3; panelAtas.add(txtJumlah, gbc);

        // Bagian Total Belanja & Pembayaran (Kanan)
        gbc.gridx = 2; gbc.gridy = 1; panelAtas.add(lblTotal, gbc);
        gbc.gridx = 3; gbc.gridy = 1; panelAtas.add(txtTotalBelanja, gbc);
        gbc.gridx = 2; gbc.gridy = 2; panelAtas.add(lblBayar, gbc);
        gbc.gridx = 3; gbc.gridy = 2; panelAtas.add(txtBayar, gbc);
        gbc.gridx = 2; gbc.gridy = 3; panelAtas.add(lblKembalian, gbc);
        gbc.gridx = 3; gbc.gridy = 3; panelAtas.add(txtKembalian, gbc);

        // Panel Tombol Keranjang
        JPanel panelTombolKeranjang = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelTombolKeranjang.add(btnTambahKeranjang);
        panelTombolKeranjang.add(btnHapusKeranjang);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        panelAtas.add(panelTombolKeranjang, gbc);

        // Panel Tombol Selesai (Bawah Kanan)
        gbc.gridx = 2; gbc.gridy = 4; gbc.gridwidth = 2;
        panelAtas.add(btnSelesaiTransaksi, gbc);

        // Satukan ke Frame
        add(panelAtas, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // --- 4. PRE-RUN METHOD ---
        muatDataBarang();

        // --- 5. LOGIKA EVENT LISTENER ---

        // Saat pilihan barang diubah, harga otomatis berubah mengikuti barangnya
        cbBarang.addActionListener(e -> {
            String namaBarang = (String) cbBarang.getSelectedItem();
            if (namaBarang != null) {
                txtHarga.setText(String.valueOf(mapBarangHarga.get(namaBarang)));
            }
        });

        // Logika tambah barang ke keranjang belanja (Tabel Swing)
        btnTambahKeranjang.addActionListener(e -> tambahKeKeranjang());

        // Logika hapus item dari keranjang
        btnHapusKeranjang.addActionListener(e -> hapusDariKeranjang());

        // Logika hitung kembalian otomatis saat mengetik uang bayar
        txtBayar.addKeyListener((KeyAdapter) new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) { hitungKembalian(); }
        });

        // Logika Simpan Transaksi Akhir ke MySQL
        btnSelesaiTransaksi.addActionListener(e -> simpanTransaksiKeDatabase());
    }

    // --- 6. KUMPULAN FUNGSI CORE POS ---

    private void muatDataBarang() {
        cbBarang.removeAllItems();
        mapBarangHarga.clear();
        mapBarangId.clear();
        try {
            Connection conn = Koneksi.getKoneksi();
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM barang WHERE stok > 0");
            while (rs.next()) {
                String nama = rs.getString("nama_barang");
                mapBarangHarga.put(nama, rs.getInt("harga"));
                mapBarangId.put(nama, rs.getInt("id_barang"));
                cbBarang.addItem(nama);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat barang: " + e.getMessage());
        }
    }

    private void tambahKeKeranjang() {
        String namaBarang = (String) cbBarang.getSelectedItem();
        String jumlahStr = txtJumlah.getText();

        if (namaBarang == null || jumlahStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan jumlah beli terlebih dahulu!");
            return;
        }

        try {
            int idBarang = mapBarangId.get(namaBarang);
            int harga = mapBarangHarga.get(namaBarang);
            int jumlahBeli = Integer.parseInt(jumlahStr);

            if (jumlahBeli <= 0) {
                JOptionPane.showMessageDialog(this, "Jumlah beli harus lebih dari 0!");
                return;
            }

            // --- VALIDASI STOK DARI DATABASE ---
            java.sql.Connection conn = config.Koneksi.getKoneksi();
            String sqlCekStok = "SELECT stok FROM barang WHERE id_barang = ?";
            java.sql.PreparedStatement psCek = conn.prepareStatement(sqlCekStok);
            psCek.setInt(1, idBarang);
            java.sql.ResultSet rsCek = psCek.executeQuery();

            if (rsCek.next()) {
                int stokGudang = rsCek.getInt("stok");

                // Hitung juga apakah barang yang sama sudah ada di keranjang saat ini
                int totalJumlahDiKeranjang = 0;
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    int idDiKeranjang = (int) tableModel.getValueAt(i, 0);
                    if (idDiKeranjang == idBarang) {
                        totalJumlahDiKeranjang += (int) tableModel.getValueAt(i, 3);
                    }
                }

                // Validasi: Total beli + yang sudah di keranjang tidak boleh melebihi stok gudang
                if ((jumlahBeli + totalJumlahDiKeranjang) > stokGudang) {
                    JOptionPane.showMessageDialog(this,
                            "Stok tidak mencukupi!\nStok tersedia di gudang: " + stokGudang +
                                    "\nJumlah di keranjang saat ini: " + totalJumlahDiKeranjang,
                            "Peringatan Stok", JOptionPane.WARNING_MESSAGE);
                    return; // Batalkan proses tambah ke keranjang
                }
            }

            // ----------------------------------

            int subtotal = harga * jumlahBeli;

            // Masukkan data ke baris tabel Swing jika lolos pengecekan stok
            Object[] barisBaru = {idBarang, namaBarang, harga, jumlahBeli, subtotal};
            tableModel.addRow(barisBaru);

            // Hitung ulang akumulasi total belanja
            totalBelanja += subtotal;
            txtTotalBelanja.setText(String.valueOf(totalBelanja));

            // Reset form input jumlah
            txtJumlah.setText("");
        } catch (NumberFormatException nfe) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mengecek stok: " + e.getMessage());
        }
    }

    private void sampleCariIDKeranjang() {} // Penanda logika pencarian

    private void hapusDariKeranjang() {
        int barsTerpilih = tabelKeranjang.getSelectedRow();
        if (barsTerpilih == -1) {
            JOptionPane.showMessageDialog(this, "Pilih barang di tabel keranjang yang mau didelete!");
            return;
        }

        // Kurangi total belanja dengan subtotal barang yang dihapus
        int subtotalDihapus = (int) tableModel.getValueAt(barsTerpilih, 4);
        totalBelanja -= subtotalDihapus;
        txtTotalBelanja.setText(String.valueOf(totalBelanja));

        // Hapus baris dari tabel
        tableModel.removeRow(barsTerpilih);
        hitungKembalian();
    }

    private void hitungKembalian() {
        try {
            String bayarStr = txtBayar.getText();
            if (bayarStr.isEmpty()) {
                txtKembalian.setText("0");
                return;
            }
            int bayar = Integer.parseInt(bayarStr);
            int kembalian = bayar - totalBelanja;
            txtKembalian.setText(String.valueOf(kembalian));
        } catch (NumberFormatException e) {
            txtKembalian.setText("Angka tidak valid!");
        }
    }

    private void simpanTransaksiKeDatabase() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong!");
            return;
        }
        String bayarStr = txtBayar.getText();
        if (bayarStr.isEmpty() || Integer.parseInt(bayarStr) < totalBelanja) {
            JOptionPane.showMessageDialog(this, "Uang pembayaran kurang / belum diisi!");
            return;
        }

        try {
            Connection conn = Koneksi.getKoneksi();
            // Matikan AutoCommit agar jika salah satu detail error, seluruh data dibatalkan (Transaction Safety)
            conn.setAutoCommit(false);

            // 1. Simpan ke tabel induk: transaksi
            String sqlTransaksi = "INSERT INTO transaksi (id_pengguna, total_bayar) VALUES (?, ?)";
            PreparedStatement psTrans = conn.prepareStatement(sqlTransaksi, Statement.RETURN_GENERATED_KEYS);
            psTrans.setInt(1, idUser); // Isi parameter ke-1 dengan ID Kasir yang aktif
            psTrans.setInt(2, totalBelanja);    // Isi parameter ke-2 dengan Total Belanja
            psTrans.executeUpdate();

            // Mengambil ID Transaksi yang baru saja digenerate otomatis oleh MySQL
            ResultSet rsKey = psTrans.getGeneratedKeys();
            int idTransaksiBaru = 0;
            if (rsKey.next()) {
                idTransaksiBaru = rsKey.getInt(1);
            }

            // 2. Looping isi JTable untuk dimasukkan ke detail_transaksi & Potong Stok
            String sqlDetail = "INSERT INTO detail_transaksi (id_transaksi, id_barang, jumlah, subtotal) VALUES (?, ?, ?, ?)";
            String sqlUpdateStok = "UPDATE barang SET stok = stok - ? WHERE id_barang = ?";

            PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
            PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok);

            for (int i = 0; i < tableModel.getRowCount(); i++) {
                int idBarang = (int) tableModel.getValueAt(i, 0);
                int hargaSatuan = (int) tableModel.getValueAt(i, 2);
                int jumlah = (int) tableModel.getValueAt(i, 3);
                int subtotal = (int) tableModel.getValueAt(i, 4);

                // Isi prepared statement detail_transaksi
                psDetail.setInt(1, idTransaksiBaru);
                psDetail.setInt(2, idBarang);
                psDetail.setInt(3, jumlah);
                psDetail.setInt(4, subtotal);
                psDetail.addBatch(); // Kumpulkan antrian data

                // Isi prepared statement potong stok barang
                psStok.setInt(1, jumlah);
                psStok.setInt(2, idBarang);
                psStok.addBatch();
            }

            // Eksekusi semua antrian data secara bersamaan (Batch Execution)
            psDetail.executeBatch();
            psStok.executeBatch();

            // Jika semua aman tanpa hambatan, sahkan ke MySQL
            conn.commit();
            // Panggil fungsi cetak struk tepat setelah transaksi sukses di-commit
            cetakStrukNota(idTransaksiBaru, totalBelanja, Integer.parseInt(bayarStr), Integer.parseInt(txtKembalian.getText()));
            conn.setAutoCommit(true);

            JOptionPane.showMessageDialog(this, "Transaksi Sukses! Data tersimpan dan stok otomatis berkurang.");

            // Bersihkan Keranjang
            tableModel.setRowCount(0);
            totalBelanja = 0;
            txtTotalBelanja.setText("0");
            txtBayar.setText("");
            txtKembalian.setText("0");

            muatDataBarang(); // Refresh drop-down stok barang terbaru

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Transaksi Gagal: " + e.getMessage());
        }
    }

    private void cetakStrukNota(int idTransaksi, int total, int bayar, int kembalian) {
        JTextArea txtStruk = new JTextArea();
        txtStruk.setFont(new Font("Monospaced", Font.PLAIN, 12));
        txtStruk.setEditable(false);

        // Desain Teks Struk Kasir
        StringBuilder struk = new StringBuilder();
        struk.append("========================================\n");
        struk.append("*          KASIR MARDIRA          *\n");
        struk.append("*    Politeknik Mardira Indonesia    *\n");
        struk.append("========================================\n");
        struk.append("* ID Transaksi : #").append(idTransaksi).append("\n");
        struk.append("* Tanggal      : ").append(new java.util.Date()).append("\n");
        struk.append("------------------------------------------\n");

        // Ambil data barang dari JTable keranjang
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String nama = tableModel.getValueAt(i, 1).toString();
            String qty  = tableModel.getValueAt(i, 3).toString();
            String sub  = tableModel.getValueAt(i, 4).toString();

            struk.append(nama).append("\n");
            struk.append("  ").append(qty).append(" x @...  \t\tRp. ").append(sub).append("\n");
        }

        struk.append("------------------------------------------\n");
        struk.append("* TOTAL BELANJA : \t\tRp. ").append(total).append("\n");
        struk.append("* TUNAI         : \t\tRp. ").append(bayar).append("\n");
        struk.append("* KEMBALIAN     : \t\tRp. ").append(kembalian).append("\n");
        struk.append("========================================\n");
        struk.append("*    Terima Kasih Atas Kunjungan Anda     \n");
        struk.append("========================================\n");

        txtStruk.setText(struk.toString());

        // Tampilkan nota dalam bentuk pop-up dialog yang bisa di-print
        JScrollPane scroll = new JScrollPane(txtStruk);
        scroll.setPreferredSize(new Dimension(350, 450));
        JOptionPane.showMessageDialog(this, scroll, "Cetak Struk Nota Belanja", JOptionPane.PLAIN_MESSAGE);

        try {
            txtStruk.print(); // Trik sakti untuk langsung menembak ke mesin printer asli/PDF!
        } catch (Exception e) {
            System.out.println("Printer tidak ditemukan: " + e.getMessage());
        }
    }
}