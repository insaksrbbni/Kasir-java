package view;

import config.Koneksi;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class FormLaporan extends JFrame {
    private JTable tabelLaporan;
    private DefaultTableModel tableModel;
    private JLabel lblTotalPemasukan;
    private JComboBox<String> cbFilter;
    private JTextField txtTglAwal, txtTglAkhir;
    private JButton btnFilterTanggal;
    private JPanel panelTanggalKustom;
    private JButton btnCetakLaporan;

    public FormLaporan() {
        setTitle("Laporan Pemasukan & Penjualan");
        setSize(950, 550); // Kita perlebar sedikit ukurannya agar muat
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // --- 1. KOMPONEN UI ---
        JLabel lblForm = new JLabel("LAPORAN PENDAPATAN TOKO");
        lblForm.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel lblFilter = new JLabel("Filter:");
        String[] pilihanFilter = {"Semua Transaksi", "Hari Ini", "Bulan Ini", "Rentang Tanggal"};
        cbFilter = new JComboBox<>(pilihanFilter);

        // Komponen untuk Rentang Tanggal Kustom
        JLabel lblKe = new JLabel("s/d");
        txtTglAwal = new JTextField(10);
        txtTglAwal.setToolTipText("Format: YYYY-MM-DD");
        txtTglAkhir = new JTextField(10);
        txtTglAkhir.setToolTipText("Format: YYYY-MM-DD");
        btnFilterTanggal = new JButton("Cari");

        // Set default text ke tanggal hari ini sebagai contoh format buat user
        String tglHariIni = new java.text.SimpleDateFormat("dd-MM-yyyy").format(new java.util.Date());
        txtTglAwal.setText(tglHariIni);
        txtTglAkhir.setText(tglHariIni);

        lblTotalPemasukan = new JLabel("TOTAL OMZET: Rp. 0");
        lblTotalPemasukan.setFont(new Font("Arial", Font.BOLD, 18));
        lblTotalPemasukan.setForeground(new Color(40, 167, 69));

        // --- 2. TABEL LAPORAN ---
        String[] kolom = {"ID Transaksi", "Tanggal & Waktu", "Nama Kasir", "Total Bayar"};
        tableModel = new DefaultTableModel(kolom, 0);
        tabelLaporan = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tabelLaporan);

        // --- 3. LAYOUTING ---
        JPanel panelAtas = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 15));
        panelAtas.add(lblForm);
        panelAtas.add(new JSeparator(SwingConstants.VERTICAL));
        panelAtas.add(lblFilter);
        panelAtas.add(cbFilter);

        btnCetakLaporan = new JButton("Cetak Laporan (Print/PDF)");
        btnCetakLaporan.setBackground(new Color(108, 117, 125)); // Warna abu-abu elegan
        btnCetakLaporan.setForeground(Color.WHITE);

        JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        panelBawah.add(btnCetakLaporan); // <---- Masukkan tombol cetak ke panel bawah
        panelBawah.add(lblTotalPemasukan);

        add(panelAtas, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);

        // Panel khusus kustom tanggal (kita kumpulkan jadi satu)
        panelTanggalKustom = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        panelTanggalKustom.add(txtTglAwal);
        panelTanggalKustom.add(lblKe);
        panelTanggalKustom.add(txtTglAkhir);
        panelTanggalKustom.add(btnFilterTanggal);
        panelTanggalKustom.setVisible(false); // Sembunyikan dulu di awal!

        panelAtas.add(panelTanggalKustom);

        JPanel panelBawah1 = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
        panelBawah1.add(lblTotalPemasukan);

        add(panelAtas, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(panelBawah, BorderLayout.SOUTH);

        // --- 4. LOGIKA DATA & EVENT ---
        muatDataLaporan("Semua Transaksi", "", "");

        btnCetakLaporan.addActionListener(e -> aksiCetakLaporan());

        // Event saat combobox diubah
        cbFilter.addActionListener(e -> {
            String filterTerpilih = cbFilter.getSelectedItem().toString();
            if (filterTerpilih.equals("Rentang Tanggal")) {
                panelTanggalKustom.setVisible(true); // Munculkan kotak input tanggal jika dipilih
            } else {
                panelTanggalKustom.setVisible(false); // Sembunyikan jika pilih hari ini / bulan ini
                muatDataLaporan(filterTerpilih, "", "");
            }
            panelAtas.revalidate();
            panelAtas.repaint();
        });

        // Event saat tombol Cari Tanggal diklik
        btnFilterTanggal.addActionListener(e -> {
            String tglAwal = txtTglAwal.getText();
            String tglAkhir = txtTglAkhir.getText();
            muatDataLaporan("Rentang Tanggal", tglAwal, tglAkhir);
        });
    }

    // Ubah parameternya menjadi ada 3 seperti ini
    private void muatDataLaporan(String jenisFilter, String tglAwal, String tglAkhir) {
        tableModel.setRowCount(0);
        int akumulasiOmzet = 0;

        String sql = "SELECT t.id_transaksi, t.tgl_transaksi, p.nama_lengkap, t.total_bayar " +
                "FROM transaksi t JOIN pengguna p ON t.id_pengguna = p.id_pengguna";

        if (jenisFilter.equals("Hari Ini")) {
            sql += " WHERE DATE(t.tgl_transaksi) = CURDATE()";
        } else if (jenisFilter.equals("Bulan Ini")) {
            sql += " WHERE MONTH(t.tgl_transaksi) = MONTH(CURDATE()) AND YEAR(t.tgl_transaksi) = YEAR(CURDATE())";
        } else if (jenisFilter.equals("Rentang Tanggal")) {

            // --- PROSES KONVERSI FORMAT TANGGAL (MANUSIA -> DATABASE) ---
            try {
                // Ambil format Indonesia yang diketik user
                java.text.SimpleDateFormat formatUser = new java.text.SimpleDateFormat("dd-MM-yyyy");
                // Siapkan format standar yang diminta MySQL
                java.text.SimpleDateFormat formatDB = new java.text.SimpleDateFormat("yyyy-MM-dd");

                // Konversi teks tanggal awal dan akhir
                String tglAwalDB = formatDB.format(formatUser.parse(tglAwal));
                String tglAkhirDB = formatDB.format(formatUser.parse(tglAkhir));

                // Masukkan variabel hasil konversi ke dalam query SQL BETWEEN
                sql += " WHERE DATE(t.tgl_transaksi) BETWEEN '" + tglAwalDB + "' AND '" + tglAkhirDB + "'";

            } catch (java.text.ParseException pe) {
                JOptionPane.showMessageDialog(this, "Format tanggal salah! Gunakan format: DD-MM-YYYY\nContoh: 03-06-2026");
                return; // Hentikan proses jika format salah
            }
        }
        // ------------------------------------------------------------

        sql += " ORDER BY t.id_transaksi DESC";

        try {
            java.sql.Connection conn = config.Koneksi.getKoneksi();
            java.sql.Statement st = conn.createStatement();
            java.sql.ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                int totalBayar = rs.getInt("total_bayar");
                akumulasiOmzet += totalBayar;

                Object[] baris = {
                        rs.getInt("id_transaksi"),
                        rs.getTimestamp("tgl_transaksi"),
                        rs.getString("nama_lengkap"),
                        totalBayar
                };
                tableModel.addRow(baris);
            }

            lblTotalPemasukan.setText("TOTAL OMZET: Rp. " + akumulasiOmzet);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan: " + e.getMessage());
        }
    }

    private void aksiCetakLaporan() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada data data yang bisa dicetak!");
            return;
        }

        JTextArea txtPrint = new JTextArea();
        txtPrint.setFont(new Font("Monospaced", Font.PLAIN, 11));
        txtPrint.setEditable(false);

        StringBuilder doc = new StringBuilder();
        doc.append("=======================================================================\n");
        doc.append("                    LAPORAN PENDAPATAN TOKO                  \n");
        doc.append("                       KASIR MARDIRA                         \n");
        doc.append("=======================================================================\n");
        doc.append("* Filter Status : ").append(cbFilter.getSelectedItem().toString()).append("\n");
        if (cbFilter.getSelectedItem().toString().equals("Rentang Tanggal")) {
            doc.append("* Periode       : ").append(txtTglAwal.getText()).append(" s/d ").append(txtTglAkhir.getText()).append("\n");
        }
        doc.append("* Tgl Cetak     : ").append(new java.text.SimpleDateFormat("dd-MM-yyyy HH:mm").format(new java.util.Date())).append("\n");
        doc.append(String.format("%-12s %-25s %-15s %-12s\n", "ID TRANS", "TANGGAL & WAKTU", "KASIR", "TOTAL BAYAR"));
        doc.append("-----------------------------------------------------------------------\n");

        // Looping untuk mengambil data baris per baris langsung dari JTable laporan
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String idTrans = tableModel.getValueAt(i, 0).toString();
            String tanggal = tableModel.getValueAt(i, 1).toString();
            String kasir   = tableModel.getValueAt(i, 2).toString();
            String total   = tableModel.getValueAt(i, 3).toString();

            // Menggunakan String.format agar jarak kolom teks rapi lurus ke bawah
            doc.append(String.format("%-12s %-25s Rp. %-15s Rp. %-12s\n", idTrans, tanggal, kasir, total));
        }

        doc.append("-----------------------------------------------------------------------\n");
        doc.append(String.format("%-35s %s\n", "", lblTotalPemasukan.getText()));
        doc.append("=======================================================================\n");
        doc.append("*     Laporan ini dicetak otomatis oleh Sistem Kasir Mardira     \n");
        doc.append("=======================================================================\n");

        txtPrint.setText(doc.toString());

        // Tampilkan pop-up review laporan sebelum dikirim ke printer/PDF
        JScrollPane scroll = new JScrollPane(txtPrint);
        scroll.setPreferredSize(new Dimension(500, 500));

        int pilihan = JOptionPane.showConfirmDialog(this, scroll, "Preview Cetak Laporan", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (pilihan == JOptionPane.OK_OPTION) {
            try {
                // Membuka dialog printer bawaan OS (Bisa pilih cetak kertas atau Save as PDF)
                txtPrint.print();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal mencetak: " + e.getMessage());
            }
        }
    }
}