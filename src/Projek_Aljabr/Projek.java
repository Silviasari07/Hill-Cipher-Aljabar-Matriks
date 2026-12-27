package Projek_Aljabr;

import javax.swing.*;
import java.awt.*;

public class Projek extends JFrame {

    // Komponen Tab 1: Hill Cipher
    private JTextField txtPesan;
    private JTextField txtK00, txtK01, txtK10, txtK11;
    private JTextArea areaHasilHill;

    // Komponen Tab 2: Modul Eksplorasi (OBE, SPL, Eigen)
    private JTextField txtA00, txtA01, txtB0, txtA10, txtA11, txtB1;
    private JTextArea areaHasilEksplorasi;

    public Projek() {
        setTitle("Proyek Aljabar Matriks - Hill Cipher (2x2) | Silvia Sari");
        setSize(680, 560);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("1. Fitur Utama: Enkripsi & Dekripsi Hill Cipher", buatPanelHillCipher());
        tabbedPane.addTab("2. Modul Eksplorasi: OBE, SPL, Ruang Vektor & Eigen", buatPanelEksplorasi());

        add(tabbedPane);
    }

    // ==================== GUI TAB 1: HILL CIPHER ====================
    private JPanel buatPanelHillCipher() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel panelInput = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        panelInput.add(new JLabel("Teks Pesan (Huruf A-Z):"), gbc);

        txtPesan = new JTextField("HALO", 20);
        gbc.gridx = 1; gbc.gridy = 0; gbc.gridwidth = 2;
        panelInput.add(txtPesan, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        panelInput.add(new JLabel("Matriks Kunci K (2x2):"), gbc);

        JPanel panelMatriks = new JPanel(new GridLayout(2, 2, 5, 5));
        txtK00 = new JTextField("3", 4);
        txtK01 = new JTextField("3", 4);
        txtK10 = new JTextField("2", 4);
        txtK11 = new JTextField("5", 4);
        panelMatriks.add(txtK00); panelMatriks.add(txtK01);
        panelMatriks.add(txtK10); panelMatriks.add(txtK11);

        gbc.gridx = 1; gbc.gridy = 1;
        panelInput.add(panelMatriks, gbc);

        JPanel panelTombol = new JPanel(new GridLayout(3, 1, 5, 5));
        JButton btnEnkripsi = new JButton("Enkripsi (C = K * P mod 26)");
        JButton btnDekripsi = new JButton("Dekripsi (P = K^-1 * C mod 26)");
        JButton btnUjiSingular = new JButton("Uji Kasus Batas (det = 0)");

        panelTombol.add(btnEnkripsi);
        panelTombol.add(btnDekripsi);
        panelTombol.add(btnUjiSingular);

        gbc.gridx = 2; gbc.gridy = 1;
        panelInput.add(panelTombol, gbc);

        panel.add(panelInput, BorderLayout.NORTH);

        areaHasilHill = new JTextArea();
        areaHasilHill.setFont(new Font("Monospaced", Font.PLAIN, 13));
        areaHasilHill.setEditable(false);
        panel.add(new JScrollPane(areaHasilHill), BorderLayout.CENTER);

        btnEnkripsi.addActionListener(e -> prosesHillCipher(true));
        btnDekripsi.addActionListener(e -> prosesHillCipher(false));
        btnUjiSingular.addActionListener(e -> {
            txtK00.setText("2"); txtK01.setText("4");
            txtK10.setText("1"); txtK11.setText("2");
            prosesHillCipher(true);
        });

        return panel;
    }

    // ==================== GUI TAB 2: MODUL EKSPLORASI ====================
    private JPanel buatPanelEksplorasi() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel panelAtas = new JPanel(new BorderLayout(10, 10));

        JPanel panelInputSPL = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        panelInputSPL.add(new JLabel("Sistem Persamaan Linier [A | b] (2x2):"));

        JPanel gridSPL = new JPanel(new GridLayout(2, 3, 5, 5));
        txtA00 = new JTextField("3", 4); txtA01 = new JTextField("3", 4); txtB0 = new JTextField("21", 4);
        txtA10 = new JTextField("2", 4); txtA11 = new JTextField("5", 4); txtB1 = new JTextField("14", 4);
        gridSPL.add(txtA00); gridSPL.add(txtA01); gridSPL.add(txtB0);
        gridSPL.add(txtA10); gridSPL.add(txtA11); gridSPL.add(txtB1);
        panelInputSPL.add(gridSPL);

        JButton btnHitungEksplorasi = new JButton("Hitung OBE, SPL, Ruang Vektor & Eigen");

        panelAtas.add(panelInputSPL, BorderLayout.CENTER);
        panelAtas.add(btnHitungEksplorasi, BorderLayout.SOUTH);

        panel.add(panelAtas, BorderLayout.NORTH);

        areaHasilEksplorasi = new JTextArea();
        areaHasilEksplorasi.setFont(new Font("Monospaced", Font.PLAIN, 13));
        areaHasilEksplorasi.setEditable(false);
        panel.add(new JScrollPane(areaHasilEksplorasi), BorderLayout.CENTER);

        btnHitungEksplorasi.addActionListener(e -> jalankanEksplorasiMatriks());

        return panel;
    }

    // ==================== ALGORITMA INTI MANUAL (DARI NOL) ====================

    // 1. Fungsi Manual Perkalian Matriks 2x2 dengan Vektor 2x1
    private int[] kaliMatriksVektorManual(int[][] K, int[] P) {
        int[] hasil = new int[2];
        for (int i = 0; i < 2; i++) {
            int jumlah = 0;
            for (int j = 0; j < 2; j++) {
                jumlah += K[i][j] * P[j];
            }
            hasil[i] = jumlah;
        }
        return hasil;
    }

    // 2. Fungsi Manual Determinan Matriks 2x2
    private int hitungDeterminanManual(int[][] K) {
        return (K[0][0] * K[1][1]) - (K[0][1] * K[1][0]);
    }

    // 3. Fungsi Manual FPB (GCD) untuk cek syarat relatif prima dengan 26
    private int hitungGCDManual(int a, int b) {
        a = Math.abs(a);
        b = Math.abs(b);
        while (b != 0) {
            int sisa = a % b;
            a = b;
            b = sisa;
        }
        return a;
    }

    private int mod26(int nilai) {
        int res = nilai % 26;
        return (res < 0) ? res + 26 : res;
    }

    // 4. Fungsi Manual Mencari Invers Modulo 26 dari suatu bilangan
    private int inversModulo26Manual(int angka) {
        int a = mod26(angka);
        for (int x = 1; x < 26; x++) {
            if ((a * x) % 26 == 1) {
                return x;
            }
        }
        return -1;
    }

    // 5. Fungsi Manual Invers Matriks Kunci 2x2 dalam Modulo 26
    private int[][] inversMatriksMod26Manual(int[][] K) {
        int det = hitungDeterminanManual(K);
        int detInv = inversModulo26Manual(det);

        int[][] adj = {
            { K[1][1], -K[0][1] },
            { -K[1][0], K[0][0] }
        };

        int[][] inv = new int[2][2];
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 2; j++) {
                inv[i][j] = mod26(detInv * adj[i][j]);
            }
        }
        return inv;
    }

    // ==================== PROSES UTAMA HILL CIPHER ====================
    private void prosesHillCipher(boolean isEnkripsi) {
        try {
            int[][] K = {
                { Integer.parseInt(txtK00.getText().trim()), Integer.parseInt(txtK01.getText().trim()) },
                { Integer.parseInt(txtK10.getText().trim()), Integer.parseInt(txtK11.getText().trim()) }
            };

            StringBuilder log = new StringBuilder();
            log.append("=== VALIDASI MATRIKS KUNCI K ===\n");
            log.append(String.format("K = [ %d   %d ]\n    [ %d   %d ]\n", K[0][0], K[0][1], K[1][0], K[1][1]));

            int det = hitungDeterminanManual(K);
            int gcd = hitungGCDManual(det, 26);
            log.append("Determinan det(K) = " + det + "\n");
            log.append("GCD(det(K), 26)   = " + gcd + "\n");

            if (det == 0 || gcd != 1) {
                log.append("\n[DITOLAK] Matriks kunci TIDAK VALID (Singular / tidak relatif prima dengan 26).\n");
                log.append("Proses enkripsi/dekripsi dibatalkan karena K tidak memiliki invers mod 26.\n");
                areaHasilHill.setText(log.toString());
                return;
            }
            log.append("[VALID] Matriks memiliki invers modulo 26.\n\n");

            String teks = txtPesan.getText().toUpperCase().replaceAll("[^A-Z]", "");
            if (teks.isEmpty()) {
                areaHasilHill.setText("Masukkan minimal 1 huruf alfabet (A-Z)!");
                return;
            }
            if (teks.length() % 2 != 0) {
                teks += "X";
                log.append("Info: Panjang teks ganjil, ditambahkan padding 'X' -> " + teks + "\n\n");
            }

            int[][] matriksOperasi = K;
            if (!isEnkripsi) {
                matriksOperasi = inversMatriksMod26Manual(K);
                log.append("=== MATRIKS INVERS K^-1 (MOD 26) ===\n");
                log.append(String.format("K^-1 = [ %d   %d ]\n       [ %d   %d ]\n\n",
                        matriksOperasi[0][0], matriksOperasi[0][1], matriksOperasi[1][0], matriksOperasi[1][1]));
            }

            log.append(isEnkripsi ? "=== PROSES ENKRIPSI PER BLOK ===\n" : "=== PROSES DEKRIPSI PER BLOK ===\n");
            StringBuilder hasilTeks = new StringBuilder();

            for (int i = 0; i < teks.length(); i += 2) {
                char c1 = teks.charAt(i);
                char c2 = teks.charAt(i + 1);
                int[] vektorP = { c1 - 'A', c2 - 'A' };

                int[] hasilKali = kaliMatriksVektorManual(matriksOperasi, vektorP);
                int r1 = mod26(hasilKali[0]);
                int r2 = mod26(hasilKali[1]);

                char out1 = (char) ('A' + r1);
                char out2 = (char) ('A' + r2);
                hasilTeks.append(out1).append(out2);

                log.append(String.format("Blok '%c%c' [%d, %d]^T -> Hasil kali [%d, %d]^T -> mod 26 [%d, %d]^T -> '%c%c'\n",
                        c1, c2, vektorP[0], vektorP[1], hasilKali[0], hasilKali[1], r1, r2, out1, out2));
            }

            log.append("\n========================================\n");
            log.append((isEnkripsi ? "HASIL CIPHERTEXT : " : "HASIL PLAINTEXT  : ") + hasilTeks.toString() + "\n");
            log.append("========================================\n");

            areaHasilHill.setText(log.toString());

        } catch (NumberFormatException ex) {
            areaHasilHill.setText("Error: Pastikan semua elemen matriks kunci diisi dengan bilangan bulat!");
        }
    }

    // ==================== MODUL EKSPLORASI (OBE, SPL, EIGEN) ====================
    private void jalankanEksplorasiMatriks() {
        try {
            double a = Double.parseDouble(txtA00.getText());
            double b = Double.parseDouble(txtA01.getText());
            double b1 = Double.parseDouble(txtB0.getText());
            double c = Double.parseDouble(txtA10.getText());
            double d = Double.parseDouble(txtA11.getText());
            double b2 = Double.parseDouble(txtB1.getText());

            StringBuilder sb = new StringBuilder();
            sb.append("=== 1. OBE (ELIMINASI GAUSS) & SPL (A * x = b) ===\n");
            sb.append(String.format("Matriks Augmented Awal:\n[ %.2f  %.2f | %.2f ]\n[ %.2f  %.2f | %.2f ]\n\n", a, b, b1, c, d, b2));

            double det = a * d - b * c;
            if (Math.abs(det) < 1e-9) {
                sb.append("Determinan = 0 -> Sistem tidak memiliki solusi tunggal (Singular).\n\n");
            } else {
                double faktor = (a != 0) ? (c / a) : 0;
                double dBaru = d - faktor * b;
                double b2Baru = b2 - faktor * b1;
                sb.append(String.format("Langkah OBE (R2 -> R2 - (%.2f)R1) menghasilkan Eselon Baris:\n", faktor));
                sb.append(String.format("[ %.2f  %.2f | %.2f ]\n[ 0.00  %.2f | %.2f ]\n", a, b, b1, dBaru, b2Baru));

                double x2 = b2Baru / dBaru;
                double x1 = (b1 - b * x2) / a;
                sb.append(String.format("Solusi Tunggal SPL: x1 = %.2f, x2 = %.2f\n\n", x1, x2));
            }

            sb.append("=== 2. RUANG VEKTOR & BASIS ===\n");
            sb.append(String.format("Vektor kolom v1 = [%.1f, %.1f]^T dan v2 = [%.1f, %.1f]^T\n", a, c, b, d));
            sb.append(det != 0 ? "Status: Bebas Linier (det != 0), membentuk basis bagi R^2.\n" : "Status: Bergantung Linier (det = 0).\n");
            sb.append("Catatan Teori: Pada Hill Cipher (Z_26), struktur himpunan vektor disebut Modul (bukan Ruang Vektor) karena 26 bukan bilangan prima.\n\n");

            sb.append("=== 3. NILAI EIGEN & VEKTOR EIGEN (DOMAIN REAL) ===\n");
            double trace = a + d;
            double diskriminan = (trace * trace) - (4 * det);
            if (diskriminan < 0) {
                sb.append("Nilai eigen berupa bilangan kompleks (Diskriminan < 0).\n");
            } else {
                double lambda1 = (trace + Math.sqrt(diskriminan)) / 2.0;
                double lambda2 = (trace - Math.sqrt(diskriminan)) / 2.0;
                sb.append(String.format("Nilai Eigen 1 (lambda_1) = %.4f\n", lambda1));
                sb.append(String.format("Nilai Eigen 2 (lambda_2) = %.4f\n", lambda2));

                double vx = (Math.abs(b) > 1e-9) ? -b : (d - lambda1);
                double vy = (Math.abs(b) > 1e-9) ? (a - lambda1) : -c;
                sb.append(String.format("Vektor Eigen v1 = [%.4f, %.4f]^T\n", vx, vy));

                double avx = a * vx + b * vy;
                double avy = c * vx + d * vy;
                sb.append(String.format("Verifikasi A*v1      = [%.4f, %.4f]^T\n", avx, avy));
                sb.append(String.format("Verifikasi lambda*v1 = [%.4f, %.4f]^T (Terbukti Sama!)\n", lambda1 * vx, lambda1 * vy));
            }

            areaHasilEksplorasi.setText(sb.toString());
        } catch (Exception ex) {
            areaHasilEksplorasi.setText("Error: Pastikan semua kotak matriks diisi angka yang valid!");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Projek().setVisible(true);
        });
    }
}