package dompetdeadline.view;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import java.awt.Window;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

/** Tema terang/gelap (FlatLaf) dengan pilihan yang tersimpan, serta warna semantik yang ikut tema. */
public final class Tema {
    private static final String KUNCI_GELAP = "tema_gelap";

    private Tema() {
    }

    private static Preferences preferensi() {
        return Preferences.userNodeForPackage(Tema.class);
    }

    public static boolean gelapTersimpan() {
        try {
            return preferensi().getBoolean(KUNCI_GELAP, false);
        } catch (RuntimeException e) {
            return false;
        }
    }

    /** Menerapkan tema yang tersimpan; dipanggil sekali sebelum jendela dibuat. */
    public static void terapkanTersimpan() {
        terapkan(gelapTersimpan(), false);
    }

    public static void terapkan(boolean gelap, boolean simpan) {
        try {
            UIManager.setLookAndFeel(gelap ? new FlatDarkLaf() : new FlatLightLaf());
        } catch (UnsupportedLookAndFeelException e) {
            return;
        }
        if (Window.getWindows().length > 0) {
            FlatLaf.updateUI();
        }
        if (simpan) {
            try {
                Preferences p = preferensi();
                p.putBoolean(KUNCI_GELAP, gelap);
                p.flush();
            } catch (BackingStoreException | RuntimeException e) {
                // gagal menyimpan pilihan tema tidak boleh mengganggu aplikasi
            }
        }
    }

    public static boolean isGelap() {
        return FlatLaf.isLafDark();
    }

    public static Color warnaPemasukan() {
        return isGelap() ? new Color(0x66BB6A) : new Color(0x2E7D32);
    }

    public static Color warnaPengeluaran() {
        return isGelap() ? new Color(0xFF8A80) : new Color(0xC62828);
    }

    public static Color warnaPeringatan() {
        return isGelap() ? new Color(0xFFB74D) : new Color(0xB45309);
    }

    /** Warna teks sekunder yang tetap terbaca di kedua tema. */
    public static Color warnaRedup() {
        // Dipilih manual agar rasio kontras terhadap latar >= 4,5:1 di kedua tema.
        return isGelap() ? new Color(0xB4B8BD) : new Color(0x5F6368);
    }

    public static Color warnaTeks() {
        Color c = UIManager.getColor("Label.foreground");
        return c != null ? c : Color.BLACK;
    }
}
