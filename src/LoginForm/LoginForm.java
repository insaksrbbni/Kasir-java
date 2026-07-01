package LoginForm;

import config.Koneksi;
import view.FormUtama;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginForm extends JFrame {
    // Komponen UI
    private JPanel mainPanel;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JLabel lblJudul, lblUsername, lblPassword;

    public LoginForm() {
        // 1. Mengatur Jendela Utama (JFrame)
        setTitle("Aplikasi Kasir - Login");
        setSize(350, 250);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Muncul di tengah layar

        // 2. Membuat Panel Utama dengan Layout GridBagLayout
        mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5); // Jarak antar komponen
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 3. Membuat Komponen UI
        lblJudul = new JLabel("LOGIN KASIR", SwingConstants.CENTER);
        lblJudul.setFont(new Font("Arial", Font.BOLD, 18));

        lblUsername = new JLabel("Username:");
        txtUsername = new JTextField(15);
        txtUsername.setPreferredSize(new Dimension(200, 30));

        lblPassword = new JLabel("Password:");
        txtPassword = new JPasswordField(15);
        txtPassword.setPreferredSize(new Dimension(200, 30));

        btnLogin = new JButton("Login");
        btnLogin.setBackground(new Color(6, 122, 255)); // Warna Biru Modern
        btnLogin.setForeground(Color.WHITE); // Teks Putih
        btnLogin.setFont(new Font("Arial", Font.BOLD, 14));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // 4. Menyusun Komponen ke dalam Panel menggunakan GridBagConstraints
        // Judul
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(lblJudul, gbc);

        // Input Username
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(lblUsername, gbc);

        gbc.gridx = 1;
        gbc.gridy = 1;
        mainPanel.add(txtUsername, gbc);

        // Input Password
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(lblPassword, gbc);

        gbc.gridx = 1;
        gbc.gridy = 2;
        mainPanel.add(txtPassword, gbc);

        // Tombol Login
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        mainPanel.add(btnLogin, gbc);

        // 5. Pasang panel utama ke dalam Jendela (JFrame)
        setContentPane(mainPanel);

        // 6. Aksi ketika tombol login diklik
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                prosesLogin();
            }
        });

        // Bikin tombol enter otomatis trigger login
        this.getRootPane().setDefaultButton(btnLogin);
    }

    // 7. Metode Proses Login & Alih Halaman ke Dashboard
    private void prosesLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        // Validasi input kosong
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan Password tidak boleh kosong!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Koneksi ke database
            Connection conn = Koneksi.getKoneksi();

            // Ambil seluruh data termasuk id_pengguna untuk dikirim ke FormUtama
            String sql = "SELECT id_pengguna, nama_lengkap, role FROM pengguna WHERE username=? AND password=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // 1. Ambil data user dari database hasil login
                int idUser = rs.getInt("id_pengguna");
                String nama = rs.getString("nama_lengkap");
                String role = rs.getString("role");

                // 2. Tampilkan notifikasi berhasil
                JOptionPane.showMessageDialog(this, "Selamat Datang, " + nama + " (" + role + ")!");

                // 3. DI SINI KUNCINYA: Membuka FormUtama dan melempar data login
                FormUtama dashboard = new FormUtama(idUser, nama, role);
                dashboard.setVisible(true);

                // 4. Tutup jendela login agar tidak menumpuk di latar belakang
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Username atau Password Salah!", "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error Database: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // 8. Menjalankan Aplikasi
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new LoginForm().setVisible(true);
            }
        });
    }
}