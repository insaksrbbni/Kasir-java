package view;

import javax.swing.*;
import java.awt.*;

public class PanelBackground extends JPanel {
    private Image gambarBackground;

    public PanelBackground() {
        try {
            // Membaca file gambar yang sudah kamu siapkan di folder assets
            java.net.URL url = getClass().getResource("/assets/Background.png");
            if (url != null) {
                gambarBackground = new ImageIcon(url).getImage();
            }
        } catch (Exception e) {
            System.out.println("Gambar background gagal dimuat: " + e.getMessage());
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (gambarBackground != null) {
            Graphics2D g2d = (Graphics2D) g.create();

            // Mengatur transparansi (Opacity 40% atau 0.4f) agar gambar agak redup/soft
            // Efek ini penting supaya tulisan Menu & Tombol di atasnya tetap kelihatan jelas
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));

            // Menggambar objek gambar mengikuti ukuran frame secara dinamis
            g2d.drawImage(gambarBackground, 0, 0, getWidth(), getHeight(), this);
            g2d.dispose();
        }
    }
}