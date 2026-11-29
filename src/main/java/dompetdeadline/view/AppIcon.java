package dompetdeadline.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/** Ikon aplikasi (dompet + jam) yang digambar lewat kode, sehingga tidak butuh berkas gambar. */
final class AppIcon {
    private AppIcon() {
    }

    static BufferedImage buat(int u) {
        BufferedImage gambar = new BufferedImage(u, u, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = gambar.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(0x1F3A5F));
            g.fill(new RoundRectangle2D.Double(0, 0, u, u, u * 0.28, u * 0.28));

            g.setColor(Color.WHITE);
            g.fill(new RoundRectangle2D.Double(u * 0.14, u * 0.36, u * 0.72, u * 0.46, u * 0.12, u * 0.12));
            g.setColor(new Color(0x1F3A5F));
            g.fill(new Ellipse2D.Double(u * 0.64, u * 0.51, u * 0.14, u * 0.14));

            // jam di sudut kanan atas
            double d = u * 0.40;
            double x = u * 0.52;
            double y = u * 0.10;
            g.setColor(new Color(0xF59E0B));
            g.fill(new Ellipse2D.Double(x, y, d, d));
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(Math.max(1f, u * 0.045f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            double cx = x + d / 2;
            double cy = y + d / 2;
            g.drawLine((int) Math.round(cx), (int) Math.round(cy), (int) Math.round(cx), (int) Math.round(cy - d * 0.30));
            g.drawLine((int) Math.round(cx), (int) Math.round(cy), (int) Math.round(cx + d * 0.22), (int) Math.round(cy));
        } finally {
            g.dispose();
        }
        return gambar;
    }
}
