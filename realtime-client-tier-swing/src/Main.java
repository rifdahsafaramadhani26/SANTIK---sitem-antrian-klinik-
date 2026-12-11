import view.dokter.DokterView;
import view.poli.PoliView;
import controller.PoliController;
import view.jadwal_praktik.JadwalPraktikView;
import controller.JadwalPraktikController;
import view.kunjungan.KunjunganView;
import controller.KunjunganController;

// IMPORT MODUL 5
import view.antrean.AntreanView;
import controller.AntreanController;

// IMPORT MODUL 6
import api.PemeriksaanApi;
import controller.PemeriksaanController;
import view.pemeriksaan.PemeriksaanView;
import javax.swing.*;
import java.awt.*;

import view.auth.LoginView;
import view.auth.PenggunaView;
import view.auth.HakAksesView;
import view.pasien.PasienView;

import controller.AuthController;
import controller.PasienController;
import controller.PenggunaController;
import controller.DokterController;

import com.google.gson.JsonObject;
import com.formdev.flatlaf.FlatLightLaf;
import ui.SantikUI;


public class Main {

    private static CardLayout cardLayout;
    private static JPanel content;
    private static JFrame frame;

    private static CardLayout layoutKonten;
    private static JPanel panelKonten;

    private static AuthController authController;
    private static LoginView loginView;
    private static PenggunaView penggunaView;
    private static HakAksesView hakAksesView;
    private static DokterView dokterView;
    private static PoliView poliView;
    private static JadwalPraktikView jadwalPraktikView;
    private static KunjunganView kunjunganView;

    // =========================================
    // MODUL 5 - ANTREAN
    // =========================================

    private static AntreanView antreanView;
    private static AntreanController antreanController;

    // =========================================
    // MODUL 6 - PEMERIKSAAN
    // =========================================

    private static PemeriksaanView pemeriksaanView;
    private static PemeriksaanController pemeriksaanController;
    private static JButton btnPemeriksaan;

    // =========================================
    // DATA PENGGUNA DAN KOMPONEN MENU
    // =========================================

    private static JsonObject penggunaLogin;
    private static JLabel lblSapaanDashboard;

    private static JPanel menu;

    private static JButton btnDashboard;
    private static JButton btnPasien;
    private static JButton btnAntrian;
    private static JButton btnDokter;
    private static JButton btnPoli;
    private static JButton btnJadwalPraktik;
    private static JButton btnKunjungan;
    private static JButton btnPengguna;
    private static JButton btnHakAkses;
    private static JButton btnKeluar;

    // =========================================
    // MAIN
    // =========================================

   public static void main(String[] args) {

    // Gunakan FlatLaf sebagai Look and Feel dasar,
    // lalu terapkan tema visual bersama SANTIK.
    FlatLightLaf.setup();
    SantikUI.install();

    // Jalankan aplikasi
    SwingUtilities.invokeLater(() -> {

            frame = new JFrame("Sistem Antrian Klinik");

            frame.setSize(1200, 750);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setLayout(new BorderLayout());
            frame.getContentPane().setBackground(SantikUI.PAGE);

            authController = new AuthController();

            cardLayout = new CardLayout();
            content = new JPanel(cardLayout);

            content.setBackground(
                new Color(245, 248, 250)
            );

            // =================================
            // HALAMAN LOGIN
            // =================================

            loginView = new LoginView(user -> {

                if (user == null) {

                    JOptionPane.showMessageDialog(
                        frame,
                        "Data pengguna tidak valid.",
                        "Login Gagal",
                        JOptionPane.ERROR_MESSAGE
                    );

                    return;
                }

                penggunaLogin = user;

                // Kirim identitas pengguna ke Modul 4.

                if (kunjunganView != null) {
                    kunjunganView.setPenggunaLogin(user);
                }

                // Perbarui sapaan Dashboard.

                if (lblSapaanDashboard != null) {

                    lblSapaanDashboard.setText(
                        getSapaanPengguna()
                    );
                }

                // Terapkan menu berdasarkan role.

                terapkanHakAkses();

                // Setiap login kembali ke Dashboard.

                tampilkanDashboard();

                cardLayout.show(content, "APP");

                frame.setTitle(
                    "Sistem Antrian Klinik - Dashboard"
                );

                frame.revalidate();
                frame.repaint();
            });

             SantikUI.apply(loginView);
            content.add(loginView, "LOGIN");

            // =================================
            // HALAMAN UTAMA
            // =================================

            JPanel appPanel = buatHalamanUtama();

            SantikUI.apply(appPanel);

            content.add(appPanel, "APP");

            frame.add(content, BorderLayout.CENTER);

            cardLayout.show(content, "LOGIN");

            frame.setVisible(true);
        });
    }

    // =========================================
    // MENDAPATKAN ROLE PENGGUNA
    // =========================================

    private static String getRole() {

        if (penggunaLogin == null) {
            return "";
        }

        if (!penggunaLogin.has("nama_role")
            || penggunaLogin.get("nama_role").isJsonNull()) {

            return "";
        }

        return penggunaLogin
            .get("nama_role")
            .getAsString()
            .trim()
            .toUpperCase();
    }

    // =========================================
    // CEK ROLE PENGGUNA
    // =========================================

    private static boolean isAdmin() {
        return "ADMIN".equals(getRole());
    }

    private static boolean isPetugas() {

        String role = getRole();

        return role.equals("PETUGAS")
            || role.equals("PETUGAS KLINIK");
    }

    private static boolean isDokter() {
        return "DOKTER".equals(getRole());
    }

    private static boolean isPasien() {
        return "PASIEN".equals(getRole());
    }

    // =========================================
    // TERAPKAN HAK AKSES MENU
    // =========================================

    private static void terapkanHakAkses() {

        if (menu == null) {
            return;
        }

        // Kembalikan posisi menu antrean.

        if (btnAntrian.getParent() != menu) {
            menu.add(btnAntrian, 2);
        }

        // Bersihkan menu khusus.

        menu.remove(btnDokter);
        menu.remove(btnPoli);
        menu.remove(btnJadwalPraktik);
        menu.remove(btnKunjungan);
        menu.remove(btnPengguna);
        menu.remove(btnHakAkses);
        menu.remove(btnPemeriksaan);

        // Admin, Petugas, dan Dokter
        // boleh melihat Data Dokter.

        if (isAdmin() || isPetugas() || isDokter()) {

            menu.add(btnDokter, 3);
        }

        // =========================================
        // HAK AKSES ADMIN
        // =========================================

        if (isAdmin()) {

            menu.add(btnPoli, 4);
            menu.add(btnJadwalPraktik, 5);
            menu.add(btnPengguna, 6);
            menu.add(btnHakAkses, 7);

        } else if (isPetugas() || isDokter()) {

            menu.add(btnJadwalPraktik, 4);
        }

        // =========================================
        // HAK AKSES MODUL 4 - KUNJUNGAN
        // =========================================

        if (isPetugas()) {

            menu.add(
                btnKunjungan,
                menu.getComponentCount() - 1
            );
        }

        // Hak akses CRUD Data Dokter.

        if (dokterView != null) {

            dokterView.aturHakAkses(isAdmin());
        }

        // =========================================
        // HAK AKSES MODUL 5 - ANTREAN
        // =========================================

        // ADMIN boleh melihat.
        // PETUGAS boleh mengelola.

        if (!isAdmin() && !isPetugas()) {

            menu.remove(btnAntrian);
        }

        if (antreanController != null) {

            antreanController.setPenggunaLogin(
                getRole()
            );
        }

        // =========================================
        // HAK AKSES MODUL 6 - PEMERIKSAAN
        // =========================================

        // Menu Pemeriksaan khusus Dokter.

        if (isDokter()) {

            menu.add(
                btnPemeriksaan,
                menu.getComponentCount() - 1
            );
        }

        menu.revalidate();
        menu.repaint();
    }

    // =========================================
    // TAMPILKAN DASHBOARD
    // =========================================

    private static void tampilkanDashboard() {

        if (layoutKonten != null && panelKonten != null) {

            layoutKonten.show(
                panelKonten,
                "DASHBOARD"
            );

            panelKonten.revalidate();
            panelKonten.repaint();
        }
    }

    // =========================================
    // MEMBUAT HALAMAN UTAMA
    // =========================================

    private static JPanel buatHalamanUtama() {

        JPanel halaman = new JPanel(
            new BorderLayout()
        );

        // =================================
        // HEADER
        // =================================

        
// =================================
        // HEADER MODERN SANTIK
        // =================================

        JPanel header = new GradientPanel(
            new Color(17, 96, 91),
            new Color(31, 151, 132)
        );
        header.setLayout(new BorderLayout());
        header.setBorder(
            BorderFactory.createEmptyBorder(12, 24, 12, 24)
        );
        header.setPreferredSize(new Dimension(1200, 128));
        header.setMinimumSize(new Dimension(600, 128));

        // Judul aplikasi berada tepat di tengah header.
        JPanel headerTengah = new JPanel();
        headerTengah.setOpaque(false);
        headerTengah.setLayout(
            new BoxLayout(headerTengah, BoxLayout.Y_AXIS)
        );
        headerTengah.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("SISTEM ANTRIAN KLINIK");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 32));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Aplikasi Pelayanan dan Antrean Pasien");
        subtitle.setForeground(new Color(222, 248, 242));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerTengah.add(title);
        headerTengah.add(Box.createVerticalStrut(8));
        headerTengah.add(subtitle);
        header.add(headerTengah, BorderLayout.CENTER);

        // =================================
        // MENU SAMPING
        // =================================

       menu = new JPanel(
    new GridLayout(0, 1, 8, 8)
);

menu.setOpaque(false);
menu.setBackground(new Color(0, 0, 0, 0));
menu.setBorder(
    BorderFactory.createEmptyBorder(18, 13, 18, 13)
);

menu.setPreferredSize(
    new Dimension(235, 0)
);


        btnDashboard = new JButton("Dashboard");

        btnPasien = new JButton("Data Pasien");

        btnDokter = new JButton("Data Dokter");

        btnPoli = new JButton("Kelola Data Poli");

        btnJadwalPraktik =
            new JButton("Jadwal Praktik");

        btnKunjungan =
            new JButton("Pendaftaran Kunjungan");

        btnAntrian =
            new JButton("Antrian");

        // TOMBOL MODUL 6

        btnPemeriksaan =
            new JButton("Pemeriksaan");

        btnPengguna =
            new JButton("Manajemen Akun");

        btnHakAkses =
            new JButton("Kelola Hak Akses");

        btnKeluar =
            new JButton("Keluar");

            // =====================================
// STYLING TOMBOL SIDEBAR
// =====================================

aturTombolMenu(btnDashboard);
aturTombolMenu(btnPasien);
aturTombolMenu(btnDokter);
aturTombolMenu(btnPoli);
aturTombolMenu(btnJadwalPraktik);
aturTombolMenu(btnKunjungan);
aturTombolMenu(btnAntrian);
aturTombolMenu(btnPemeriksaan);
aturTombolMenu(btnPengguna);
aturTombolMenu(btnHakAkses);
aturTombolMenu(btnKeluar);

        // Menu umum.

        menu.add(btnDashboard);
        menu.add(btnPasien);
        menu.add(btnAntrian);
        menu.add(btnKeluar);

        // =================================
        // KONTEN UTAMA
        // =================================

        layoutKonten = new CardLayout();

        panelKonten = new JPanel(layoutKonten);

        panelKonten.setBackground(SantikUI.PAGE);
        // =================================
        // DASHBOARD SANTIK
        // =================================

        JPanel dashboard = buatDashboard();

        // =================================
        // DATA PASIEN
        // =================================

        PasienView pasienView =
            new PasienView();

        PasienController pasienController =
            new PasienController(pasienView);

        // =================================
        // DATA DOKTER
        // =================================

        dokterView = new DokterView();

        // =================================
        // KELOLA DATA POLI
        // =================================

        poliView = new PoliView();

        PoliController poliController =
            new PoliController(poliView);

        // =================================
        // JADWAL PRAKTIK
        // =================================

        jadwalPraktikView =
            new JadwalPraktikView();

        JadwalPraktikController jadwalController =
            new JadwalPraktikController(
                jadwalPraktikView
            );

        // =================================
        // MODUL 4 - KUNJUNGAN
        // =================================

        kunjunganView =
            new KunjunganView();

        KunjunganController kunjunganController =
            new KunjunganController(
                kunjunganView
            );

        // =================================
        // MODUL 5 - ANTREAN
        // =================================

        antreanView =
            new AntreanView();

        antreanController =
            new AntreanController(
                antreanView
            );

        // =================================
        // MODUL 6 - PEMERIKSAAN
        // =================================

        pemeriksaanView =
            new PemeriksaanView();

        pemeriksaanController =
            new PemeriksaanController(
                pemeriksaanView
            );

        // =================================
        // MANAJEMEN AKUN
        // =================================

        PenggunaController penggunaController =
            new PenggunaController();

        penggunaView =
            new PenggunaView(
                penggunaController
            );

        // =================================
        // KELOLA HAK AKSES
        // =================================

        hakAksesView =
            new HakAksesView();

        // =================================
        // DAFTARKAN SEMUA HALAMAN
        // =================================

        panelKonten.add(
            dashboard,
            "DASHBOARD"
        );

        panelKonten.add(
            pasienView,
            "PASIEN"
        );

        panelKonten.add(
            dokterView,
            "DOKTER"
        );

        panelKonten.add(
            poliView,
            "POLI"
        );

        panelKonten.add(
            jadwalPraktikView,
            "JADWAL_PRAKTIK"
        );

        panelKonten.add(
            kunjunganView,
            "KUNJUNGAN"
        );

        panelKonten.add(
            antreanView,
            "ANTRIAN"
        );

        // DAFTARKAN HALAMAN MODUL 6

        panelKonten.add(
            pemeriksaanView,
            "PEMERIKSAAN"
        );

        panelKonten.add(
            penggunaView,
            "PENGGUNA"
        );

        panelKonten.add(
            hakAksesView,
            "HAK_AKSES"
        );

        // =================================
        // EVENT DASHBOARD
        // =================================

        btnDashboard.addActionListener(e -> {

            tampilkanDashboard();
        });

        // =================================
        // EVENT DATA DOKTER
        // =================================

        btnDokter.addActionListener(e -> {

            if (!isAdmin()
                && !isPetugas()
                && !isDokter()) {

                JOptionPane.showMessageDialog(
                    frame,
                    "Anda tidak memiliki hak akses.",
                    "Akses Ditolak",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            dokterView.aturHakAkses(
                isAdmin()
            );

            dokterView.muatDataDokter("");

            layoutKonten.show(
                panelKonten,
                "DOKTER"
            );
        });

        // =================================
        // EVENT KELOLA DATA POLI
        // =================================

        btnPoli.addActionListener(e -> {

            if (!isAdmin()) {

                JOptionPane.showMessageDialog(
                    frame,
                    "Anda tidak memiliki hak akses.",
                    "Akses Ditolak",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            poliView.aturHakAkses(
                isAdmin()
            );

            poliView.muatDataPoli("");

            layoutKonten.show(
                panelKonten,
                "POLI"
            );
        });

        // =================================
        // EVENT JADWAL PRAKTIK
        // =================================

        btnJadwalPraktik.addActionListener(e -> {

            if (!isAdmin()
                && !isPetugas()
                && !isDokter()) {

                JOptionPane.showMessageDialog(
                    frame,
                    "Anda tidak memiliki hak akses.",
                    "Akses Ditolak",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            jadwalPraktikView.muatDataJadwal("");

            jadwalPraktikView.aturHakAkses(
                isAdmin()
            );

            layoutKonten.show(
                panelKonten,
                "JADWAL_PRAKTIK"
            );
        });

        // =================================
        // EVENT PENDAFTARAN KUNJUNGAN
        // MODUL 4
        // =================================

        btnKunjungan.addActionListener(e -> {

            if (!isPetugas()) {

                JOptionPane.showMessageDialog(
                    frame,
                    "Anda tidak memiliki hak akses.",
                    "Akses Ditolak",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            layoutKonten.show(
                panelKonten,
                "KUNJUNGAN"
            );

            if (isPasien()) {

                kunjunganView.aksiRiwayat();
            }
        });

        // =================================
        // EVENT DATA PASIEN
        // =================================

        btnPasien.addActionListener(e -> {

            layoutKonten.show(
                panelKonten,
                "PASIEN"
            );
        });

        // =================================
        // EVENT ANTREAN - MODUL 5
        // =================================

        btnAntrian.addActionListener(e -> {

            if (!isAdmin() && !isPetugas()) {

                return;
            }

            // Cegah akses selama logout.

            if (!btnKeluar.isEnabled()) {

                return;
            }

            antreanController.setPenggunaLogin(
                getRole()
            );

            layoutKonten.show(
                panelKonten,
                "ANTRIAN"
            );

            antreanController.muatAwal();
        });

        // =================================
        // EVENT PEMERIKSAAN - MODUL 6
        // =================================

        btnPemeriksaan.addActionListener(e -> {

            bukaPemeriksaan();
        });

        // =================================
        // EVENT MANAJEMEN AKUN
        // =================================

        btnPengguna.addActionListener(e -> {

            if (!isAdmin()) {

                JOptionPane.showMessageDialog(
                    frame,
                    "Anda tidak memiliki hak akses.",
                    "Akses Ditolak",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            penggunaView.muatData();

            layoutKonten.show(
                panelKonten,
                "PENGGUNA"
            );
        });

        // =================================
        // EVENT KELOLA HAK AKSES
        // =================================

        btnHakAkses.addActionListener(e -> {

            if (!isAdmin()) {

                JOptionPane.showMessageDialog(
                    frame,
                    "Anda tidak memiliki hak akses.",
                    "Akses Ditolak",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }

            layoutKonten.show(
                panelKonten,
                "HAK_AKSES"
            );
        });

        // =================================
        // EVENT LOGOUT
        // =================================

        btnKeluar.addActionListener(e -> {

            // Jangan logout saat pemeriksaan
            // masih memproses permintaan.

            if (pemeriksaanView.isSedangMemuat()) {

                JOptionPane.showMessageDialog(
                    frame,
                    "Tunggu proses pemeriksaan selesai sebelum logout.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE
                );

                return;
            }

            // Jangan logout saat API antrean
            // masih memproses permintaan.

            if (antreanView != null
                && antreanView.isSedangMemuat()) {

                JOptionPane.showMessageDialog(
                    frame,
                    "Tunggu proses antrean selesai sebelum logout.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE
                );

                return;
            }

            int pilihan =
                JOptionPane.showConfirmDialog(
                    frame,
                    "Apakah kamu yakin ingin logout?",
                    "Konfirmasi Logout",
                    JOptionPane.YES_NO_OPTION
                );

            if (pilihan != JOptionPane.YES_OPTION) {

                return;
            }

            // Periksa ulang apabila ada pembaruan
            // realtime saat dialog konfirmasi terbuka.

            if (pemeriksaanView.isSedangMemuat()
                || (antreanView != null
                    && antreanView.isSedangMemuat())) {

                JOptionPane.showMessageDialog(
                    frame,
                    "Masih ada proses yang berjalan. Silakan coba logout kembali.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE
                );

                return;
            }

            btnKeluar.setEnabled(false);
            btnAntrian.setEnabled(false);
            btnPemeriksaan.setEnabled(false);

            // Cegah aksi baru selama logout.

            if ((antreanView != null
                    && antreanView.isShowing())
                || pemeriksaanView.isShowing()) {

                tampilkanDashboard();
            }

            new SwingWorker<JsonObject, Void>() {

                @Override
                protected JsonObject doInBackground()
                    throws Exception {

                    return authController.logout();
                }

                @Override
                protected void done() {

                    try {

                        JsonObject response = get();

                        if (
                            response != null
                            && response.has("success")
                            && !response.get("success").isJsonNull()
                            && response.get("success").getAsBoolean()
                        ) {

                            // Hapus identitas pengguna.

                            penggunaLogin = null;

                            // =================================
                            // RESET MODUL 6
                            // =================================

                            pemeriksaanController
                                .nonaktifkan();

                            // =================================
                            // RESET MODUL 4
                            // =================================

                            if (kunjunganView != null) {

                                kunjunganView
                                    .setPenggunaLogin(null);
                            }

                            // =================================
                            // RESET MODUL 5
                            // =================================

                            if (antreanView != null) {

                                panelKonten.remove(
                                    antreanView
                                );

                                antreanView =
                                    new AntreanView();

                                antreanController =
                                    new AntreanController(
                                        antreanView
                                    );

                                panelKonten.add(
                                    antreanView,
                                    "ANTRIAN"
                                );
                            }

                            // Reset sapaan Dashboard.

                            if (lblSapaanDashboard != null) {

                                lblSapaanDashboard.setText(
                                    getSapaanPengguna()
                                );
                            }

                            // Reset hak akses.

                            terapkanHakAkses();

                            tampilkanDashboard();

                            loginView.resetPassword();

                            cardLayout.show(
                                content,
                                "LOGIN"
                            );

                            frame.setTitle(
                                "Sistem Antrian Klinik - Login"
                            );

                            frame.revalidate();
                            frame.repaint();

                        } else {

                            String pesan =
                                "Logout gagal.";

                            if (
                                response != null
                                && response.has("message")
                                && !response.get("message").isJsonNull()
                            ) {

                                pesan = response
                                    .get("message")
                                    .getAsString();
                            }

                            JOptionPane.showMessageDialog(
                                frame,
                                pesan,
                                "Kesalahan",
                                JOptionPane.ERROR_MESSAGE
                            );
                        }

                    } catch (Exception ex) {

                        JOptionPane.showMessageDialog(
                            frame,
                            "Gagal melakukan logout:\n"
                                + ex.getMessage(),
                            "Kesalahan",
                            JOptionPane.ERROR_MESSAGE
                        );

                    } finally {

                        btnKeluar.setEnabled(true);
                        btnAntrian.setEnabled(true);
                        btnPemeriksaan.setEnabled(true);
                    }
                }

            }.execute();
        });

        // =================================
        // SUSUN HALAMAN
        // =================================

        halaman.add(
            header,
            BorderLayout.NORTH
        );

        // Sidebar gradasi dengan identitas SANTIK.
        JPanel sidebar = new GradientPanel(
            new Color(17, 96, 91),
            new Color(31, 151, 132)
        );
        sidebar.setLayout(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(250, 0));

        JPanel sidebarBrand = new JPanel();
        sidebarBrand.setOpaque(false);
        sidebarBrand.setLayout(new BoxLayout(sidebarBrand, BoxLayout.Y_AXIS));
        // Jarak brand sidebar dibuat lega agar caption di bawah logo utuh.
        sidebarBrand.setBorder(
            BorderFactory.createEmptyBorder(28, 22, 22, 18)
        );

        JLabel sidebarLogo = new JLabel("SANTIK");
        sidebarLogo.setForeground(Color.WHITE);
        sidebarLogo.setFont(new Font("Segoe UI", Font.BOLD, 29));

        JLabel sidebarCaption = new JLabel("HEALTHCARE SYSTEM");
        sidebarCaption.setForeground(new Color(210, 241, 234));
        sidebarCaption.setFont(new Font("Segoe UI", Font.BOLD, 11));

        sidebarBrand.add(sidebarLogo);
        sidebarBrand.add(Box.createVerticalStrut(4));
        sidebarBrand.add(sidebarCaption);

        sidebar.add(sidebarBrand, BorderLayout.NORTH);
        sidebar.add(menu, BorderLayout.CENTER);

        halaman.add(sidebar, BorderLayout.WEST);

        halaman.add(
            panelKonten,
            BorderLayout.CENTER
        );

        tampilkanDashboard();

        return halaman;
    }

    // =========================================
    // MEMBUKA HALAMAN PEMERIKSAAN
    // MODUL 6
    // =========================================

    private static void bukaPemeriksaan() {

        // Hanya dokter yang boleh mengakses.

        if (!isDokter()
            || !btnKeluar.isEnabled()) {

            return;
        }

        // Tampilkan halaman pemeriksaan.

        layoutKonten.show(
            panelKonten,
            "PEMERIKSAAN"
        );

        if (pemeriksaanView.isSedangMemuat()) {

            return;
        }

        final JsonObject akun = penggunaLogin;

        pemeriksaanView.setSedangMemuat(true);

        // Ambil identitas dokter dari API.

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground()
                throws Exception {

                PemeriksaanApi api =
                    new PemeriksaanApi();

                return api.getDokterLogin();
            }

            @Override
            protected void done() {

                if (penggunaLogin != akun
                    || !isDokter()) {

                    return;
                }

                pemeriksaanView.setSedangMemuat(false);

                try {

                    JsonObject response = get();

                    int idDokter = response
                        .getAsJsonObject("data")
                        .get("id_dokter")
                        .getAsInt();

                    if (idDokter <= 0) {

                        throw new IllegalStateException(
                            "Identitas dokter tidak valid."
                        );
                    }

                    // Kirim identitas dokter ke Controller.

                    pemeriksaanController
                        .setPenggunaLogin(
                            getRole(),
                            idDokter
                        );

                    // Muat daftar pasien dan riwayat.

                    if (pemeriksaanView.isShowing()) {

                        pemeriksaanController
                            .muatAwal();
                    }

                } catch (Exception ex) {

                    pemeriksaanController
                        .nonaktifkan();

                    Throwable penyebab =
                        ex.getCause();

                    pemeriksaanView.tampilkanError(

                        penyebab instanceof Exception

                            ? (Exception) penyebab

                            : ex
                    );
                }
            }

        }.execute();
    }


/**
     * Panel gradasi ringan untuk header dan sidebar.
     * Tidak mengubah layout atau event komponen di dalamnya.
     */
    private static class GradientPanel extends JPanel {

        private final Color startColor;
        private final Color endColor;

        GradientPanel(Color startColor, Color endColor) {
            this.startColor = startColor;
            this.endColor = endColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );
            g2.setPaint(
                new GradientPaint(
                    0, 0, startColor,
                    getWidth(), getHeight(), endColor
                )
            );
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static void aturTombolMenu(JButton tombol) {

        Color normal = new Color(21, 112, 104);
        Color hover = new Color(53, 157, 139);

        tombol.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tombol.setForeground(Color.WHITE);
        tombol.setBackground(normal);
        tombol.setHorizontalAlignment(SwingConstants.LEFT);
        tombol.setFocusPainted(false);
        tombol.setBorderPainted(false);
        tombol.setContentAreaFilled(true);
        tombol.setOpaque(true);
        tombol.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tombol.setPreferredSize(new Dimension(215, 44));
        tombol.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(255, 255, 255, 28), 1, true
                ),
                BorderFactory.createEmptyBorder(0, 15, 0, 10)
            )
        );

        tombol.addMouseListener(
            new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    if (tombol.isEnabled()) {
                        tombol.setBackground(hover);
                        tombol.setForeground(Color.WHITE);
                    }
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    if (tombol.isEnabled()) {
                        tombol.setBackground(normal);
                        tombol.setForeground(Color.WHITE);
                    }
                }
            }
        );
    }

    // =========================================
    // MEMBUAT DASHBOARD SANTIK
    // =========================================

    private static JPanel buatDashboard() {

        Color hijauUtama =
            new Color(30, 136, 120);

        Color hijauGelap =
            new Color(21, 105, 92);

        Color latar =
            new Color(245, 248, 250);

        Color teks =
            new Color(48, 60, 66);

        JPanel dashboard =
            new JPanel(new BorderLayout());

        dashboard.setBackground(latar);

        dashboard.setBorder(
            BorderFactory.createEmptyBorder(
                6, 14, 6, 14
            )
        );

        JPanel isi = new JPanel();

        isi.setLayout(
            new BoxLayout(
                isi,
                BoxLayout.Y_AXIS
            )
        );

        isi.setBackground(latar);

        isi.setBorder(
            BorderFactory.createEmptyBorder(
                0, 0, 2, 0
            )
        );

        // =================================
        // BANNER SANTIK
        // =================================

        JPanel banner = new GradientPanel(
            new Color(17, 111, 101),
            new Color(38, 158, 137)
        );

        banner.setLayout(
            new BoxLayout(
                banner,
                BoxLayout.Y_AXIS
            )
        );

        banner.setOpaque(false);

        banner.setBorder(
            BorderFactory.createCompoundBorder(

                BorderFactory.createLineBorder(
                    hijauGelap, 1
                ),

                BorderFactory.createEmptyBorder(
                    9, 20, 9, 20
                )
            )
        );

        banner.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        // Tinggi banner dibuat cukup agar seluruh teks sapaan tampil utuh.
        banner.setMaximumSize(
            new Dimension(
                Integer.MAX_VALUE,
                160
            )
        );

        JLabel lblNamaAplikasi =
            new JLabel("SANTIK");

        lblNamaAplikasi.setForeground(
            Color.WHITE
        );

        lblNamaAplikasi.setFont(
            new Font("Arial", Font.BOLD, 27)
        );

        lblNamaAplikasi.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        JLabel lblKepanjangan = new JLabel(
            "Sistem Klinik Layanan Praktik"
        );

        lblKepanjangan.setForeground(
            Color.WHITE
        );

        lblKepanjangan.setFont(
            new Font("Arial", Font.BOLD, 17)
        );

        lblKepanjangan.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        JLabel lblStudiKasus = new JLabel(
            "Sistem Antrean Pasien pada Layanan Praktik Dokter di Puskesmas Sindang"
        );

        lblStudiKasus.setForeground(
            new Color(230, 250, 246)
        );

        lblStudiKasus.setFont(
            new Font("Arial", Font.PLAIN, 12)
        );

        lblStudiKasus.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        lblSapaanDashboard = new JLabel(
            getSapaanPengguna()
        );

        lblSapaanDashboard.setForeground(
            Color.WHITE
        );

        lblSapaanDashboard.setFont(
            new Font("Arial", Font.BOLD, 19)
        );

        lblSapaanDashboard.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        JLabel lblKeterangan = new JLabel(
            "Selamat beraktivitas. Semoga pelayanan pasien hari ini berjalan lancar."
        );

        lblKeterangan.setForeground(
            new Color(230, 250, 246)
        );

        lblKeterangan.setFont(
            new Font("Arial", Font.PLAIN, 12)
        );

        lblKeterangan.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        banner.add(lblNamaAplikasi);

        banner.add(Box.createVerticalStrut(1));

        banner.add(lblKepanjangan);

        banner.add(Box.createVerticalStrut(3));

        banner.add(lblStudiKasus);

        banner.add(Box.createVerticalStrut(6));

        banner.add(lblSapaanDashboard);

        banner.add(Box.createVerticalStrut(3));

        banner.add(lblKeterangan);

        isi.add(banner);

        isi.add(Box.createVerticalStrut(6));

        // =================================
        // PROFIL PUSKESMAS DAN ALAMAT
        // =================================

        JPanel profil = new JPanel(
            new BorderLayout(8, 6)
        );

        profil.setBackground(new Color(235, 248, 244));

        profil.setBorder(
            BorderFactory.createCompoundBorder(

                BorderFactory.createLineBorder(
                    new Color(194, 226, 216)
                ),

                BorderFactory.createEmptyBorder(
                    8, 15, 8, 15
                )
            )
        );

        profil.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        profil.setMaximumSize(
            new Dimension(
                Integer.MAX_VALUE,
                94
            )
        );

        JLabel lblProfilJudul = new JLabel(
            "PROFIL PUSKESMAS SINDANG"
        );

        lblProfilJudul.setForeground(
            hijauGelap
        );

        lblProfilJudul.setFont(
            new Font("Arial", Font.BOLD, 16)
        );

        JLabel lblProfilIsi = new JLabel(

            "<html><div style='width:100%'>"

            + "Puskesmas Sindang menjadi lokasi studi kasus pengembangan SANTIK, "

            + "yaitu aplikasi untuk membantu pengelolaan antrean pasien pada layanan praktik dokter. "

            + "Melalui sistem ini, proses pelayanan diharapkan menjadi lebih tertata dan informasinya "

            + "lebih mudah dikelola.<br>"

            + "<b>Alamat:</b> Jl. Raya Rambatan Wetan, Desa Rambatan Wetan, "

            + "Kecamatan Sindang, Kabupaten Indramayu, Jawa Barat 45221"

            + "</div></html>"
        );

        lblProfilIsi.setForeground(teks);

        lblProfilIsi.setFont(
            new Font("Arial", Font.PLAIN, 12)
        );

        profil.add(
            lblProfilJudul,
            BorderLayout.NORTH
        );

        profil.add(
            lblProfilIsi,
            BorderLayout.CENTER
        );

        isi.add(profil);

        isi.add(Box.createVerticalStrut(6));

        // =================================
        // INFORMASI LAYANAN SANTIK
        // =================================

        JLabel lblFitur = new JLabel(
            "INFORMASI LAYANAN SANTIK"
        );

        lblFitur.setForeground(teks);

        lblFitur.setFont(
            new Font("Arial", Font.BOLD, 16)
        );

        lblFitur.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        isi.add(lblFitur);

        isi.add(Box.createVerticalStrut(7));

        // =================================
        // KARTU INFORMASI
        // =================================

        JPanel kartuPanel = new JPanel(
            new GridLayout(1, 3, 10, 0)
        );

        kartuPanel.setBackground(latar);

        kartuPanel.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        kartuPanel.setPreferredSize(
            new Dimension(900, 122)
        );

        kartuPanel.setMinimumSize(
            new Dimension(0, 122)
        );

        kartuPanel.setMaximumSize(
            new Dimension(
                Integer.MAX_VALUE,
                122
            )
        );

        kartuPanel.add(

            buatKartuInfo(

                "DATA PASIEN",

                "Pencatatan dan pengelolaan informasi pasien agar data tersimpan lebih rapi dan mudah ditelusuri."
            )
        );

        kartuPanel.add(

            buatKartuInfo(

                "ANTREAN PASIEN",

                "Mendukung pengelolaan antrean pasien pada layanan praktik dokter agar alur pelayanan lebih teratur."
            )
        );

        kartuPanel.add(

            buatKartuInfo(

                "AKUN & HAK AKSES",

                "Pengelolaan akun pengguna serta pengaturan akses berdasarkan peran Admin, Petugas, dan Dokter."
            )
        );

        isi.add(kartuPanel);

        isi.add(Box.createVerticalStrut(6));

        // =================================
        // CATATAN DASHBOARD
        // =================================

        JPanel catatan = new JPanel(
            new BorderLayout()
        );

        catatan.setBackground(
            new Color(224, 244, 237)
        );

        catatan.setBorder(
            BorderFactory.createCompoundBorder(

                BorderFactory.createLineBorder(
                    new Color(190, 220, 212)
                ),

                BorderFactory.createEmptyBorder(
                    7, 13, 7, 13
                )
            )
        );

        catatan.setAlignmentX(
            Component.LEFT_ALIGNMENT
        );

        catatan.setMaximumSize(
            new Dimension(
                Integer.MAX_VALUE,
                52
            )
        );

        JLabel lblCatatan = new JLabel(

            "<html><b>LAYANAN LEBIH TERTATA, ANTREAN LEBIH TERKELOLA</b><br>"

            + "SANTIK dikembangkan sebagai sistem pendukung administrasi antrean pasien "

            + "pada layanan praktik dokter di Puskesmas Sindang.</html>"
        );

        lblCatatan.setForeground(
            hijauGelap
        );

        lblCatatan.setFont(
            new Font("Arial", Font.PLAIN, 12)
        );

        catatan.add(
            lblCatatan,
            BorderLayout.CENTER
        );

        isi.add(catatan);

        // =================================
        // SCROLL DASHBOARD
        // =================================

        JScrollPane scroll =
            new JScrollPane(isi);

        scroll.setBorder(
            BorderFactory.createEmptyBorder()
        );

        scroll.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scroll.setVerticalScrollBarPolicy(
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        scroll.getViewport().setBackground(
            latar
        );

        scroll.getVerticalScrollBar()
            .setUnitIncrement(14);

        scroll.getViewport().addComponentListener(

            new java.awt.event.ComponentAdapter() {

                @Override
                public void componentResized(
                    java.awt.event.ComponentEvent e
                ) {

                    int lebar =
                        scroll.getViewport().getWidth();

                    if (lebar > 0) {

                        isi.setPreferredSize(

                            new Dimension(

                                lebar,

                                isi.getPreferredSize().height
                            )
                        );

                        isi.revalidate();
                    }
                }
            }
        );

        dashboard.add(
            scroll,
            BorderLayout.CENTER
        );

        return dashboard;
    }

    // =========================================
    // KARTU INFORMASI DASHBOARD
    // =========================================

    
private static JPanel buatKartuInfo(
    String judul,
    String deskripsi
) {

    JPanel kartu = new JPanel(
        new BorderLayout(8, 13)
    ) {

        @Override
        protected void paintComponent(Graphics g) {

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            // SHADOW CARD

            g2.setColor(
                new Color(20, 68, 65, 30)
            );

            g2.fillRoundRect(
                3, 5,
                getWidth() - 9,
                getHeight() - 9,
                22, 22
            );

            // BACKGROUND CARD: variasi mint lembut agar tidak monoton.
            Color cardColor;
            if (judul.contains("ANTREAN")) {
                cardColor = new Color(229, 246, 242);
            } else if (judul.contains("AKUN")) {
                cardColor = new Color(235, 241, 253);
            } else {
                cardColor = new Color(255, 255, 255);
            }

            g2.setColor(cardColor);

            g2.fillRoundRect(
                0, 0,
                getWidth() - 9,
                getHeight() - 10,
                22, 22
            );

            // GARIS TEPI

            g2.setColor(
                new Color(211, 231, 225)
            );

            g2.drawRoundRect(
                0, 0,
                getWidth() - 9,
                getHeight() - 10,
                22, 22
            );

            g2.dispose();

            super.paintComponent(g);
        }
    };

    kartu.setOpaque(false);

    kartu.setBorder(
        BorderFactory.createEmptyBorder(
            19, 18, 19, 23
        )
    );

    // JUDUL CARD

    JLabel lblJudul = new JLabel(judul);

    lblJudul.setForeground(
        new Color(20, 125, 115)
    );

    lblJudul.setFont(
        new Font(
            "Segoe UI",
            Font.BOLD,
            15
        )
    );

    // DESKRIPSI CARD

    JLabel lblDeskripsi = new JLabel(
        "<html><div style='width:100%'>"
        + deskripsi
        + "</div></html>"
    );

    lblDeskripsi.setForeground(
        new Color(85, 101, 110)
    );

    lblDeskripsi.setFont(
        new Font(
            "Segoe UI",
            Font.PLAIN,
            12
        )
    );

    kartu.add(
        lblJudul,
        BorderLayout.NORTH
    );

    kartu.add(
        lblDeskripsi,
        BorderLayout.CENTER
    );

    return kartu;
}


    // =========================================
    // SAPAAN DINAMIS BERDASARKAN AKUN LOGIN
    // =========================================

    private static String getSapaanPengguna() {

        String role = getRole();

        String nama = ambilDataPengguna(
            "nama_lengkap"
        );

        if (nama.isEmpty()) {

            nama = ambilDataPengguna("nama");
        }

        if (nama.isEmpty()) {

            nama = ambilDataPengguna("username");
        }

        if (nama.isEmpty()) {

            nama = "Pengguna SANTIK";
        }

        if ("ADMIN".equals(role)) {

            return "Selamat Datang, Admin "
                + nama;

        } else if (
            "PETUGAS".equals(role)
            || "PETUGAS KLINIK".equals(role)
        ) {

            return "Selamat Datang, Petugas Klinik "
                + nama;

        } else if ("DOKTER".equals(role)) {

            String namaDokter =
                nama.trim();

            if (!namaDokter.toLowerCase()
                .startsWith("dr.")) {

                namaDokter =
                    "dr. " + namaDokter;
            }

            return "Selamat Datang, "
                + namaDokter;
        }

        return "Selamat Datang, " + nama;
    }

    // =========================================
    // MEMBACA DATA PENGGUNA DENGAN AMAN
    // =========================================

    private static String ambilDataPengguna(
        String key
    ) {

        if (penggunaLogin == null
            || !penggunaLogin.has(key)
            || penggunaLogin.get(key).isJsonNull()) {

            return "";
        }

        try {

            return penggunaLogin
                .get(key)
                .getAsString()
                .trim();

        } catch (Exception ex) {

            return "";
        }
    }
}