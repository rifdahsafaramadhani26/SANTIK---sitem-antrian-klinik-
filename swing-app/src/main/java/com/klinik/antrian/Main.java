
package com.klinik.antrian;

import javax.swing.*;
import java.awt.*;

import com.klinik.antrian.view.auth.LoginView;
import com.klinik.antrian.view.auth.PenggunaView;
import com.klinik.antrian.view.auth.HakAksesView;
import com.klinik.antrian.view.pasien.PasienView;

import com.klinik.antrian.controller.AuthController;
import com.klinik.antrian.controller.PasienController;
import com.klinik.antrian.controller.PenggunaController;

import com.google.gson.JsonObject;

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

    private static JsonObject penggunaLogin;

    private static JPanel menu;

    private static JButton btnDashboard;
    private static JButton btnPasien;
    private static JButton btnAntrian;
    private static JButton btnPengguna;
    private static JButton btnHakAkses;
    private static JButton btnKeluar;

    // =========================================
    // MAIN
    // =========================================

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            frame = new JFrame("Sistem Antrian Klinik");

            frame.setSize(1200, 750);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setLayout(new BorderLayout());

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

                // Terapkan menu berdasarkan role
                terapkanHakAkses();

                // PENTING:
                // Setiap login selalu kembali ke Dashboard
                tampilkanDashboard();

                // Tampilkan aplikasi
                cardLayout.show(content, "APP");

                frame.setTitle(
                    "Sistem Antrian Klinik - Dashboard"
                );

                frame.revalidate();
                frame.repaint();
            });

            content.add(loginView, "LOGIN");

            // =================================
            // HALAMAN UTAMA
            // =================================

            JPanel appPanel = buatHalamanUtama();

            content.add(appPanel, "APP");

            // =================================
            // FRAME
            // =================================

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
    // CEK ADMIN
    // =========================================

    private static boolean isAdmin() {
        return "ADMIN".equals(getRole());
    }

    // =========================================
    // TERAPKAN HAK AKSES MENU
    // =========================================

    private static void terapkanHakAkses() {

        if (menu == null) {
            return;
        }

        // Hapus dahulu menu khusus admin
        menu.remove(btnPengguna);
        menu.remove(btnHakAkses);

        // ADMIN mendapatkan kedua menu
        if (isAdmin()) {

            menu.add(btnPengguna);
            menu.add(btnHakAkses);
        }

        // Role selain ADMIN tidak mendapatkan
        // menu Manajemen Akun dan Kelola Hak Akses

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

        JPanel header = new JPanel(
            new GridLayout(2, 1)
        );

        header.setBackground(
            new Color(30, 136, 120)
        );

        header.setPreferredSize(
            new Dimension(1200, 100)
        );

        JLabel title = new JLabel(
            "SISTEM ANTRIAN KLINIK",
            SwingConstants.CENTER
        );

        title.setForeground(Color.WHITE);

        title.setFont(
            new Font("Arial", Font.BOLD, 28)
        );

        JLabel subtitle = new JLabel(
            "Aplikasi Pelayanan dan Antrian Pasien",
            SwingConstants.CENTER
        );

        subtitle.setForeground(Color.WHITE);

        subtitle.setFont(
            new Font("Arial", Font.PLAIN, 16)
        );

        header.add(title);
        header.add(subtitle);

        // =================================
        // MENU SAMPING
        // =================================

        menu = new JPanel(
            new GridLayout(0, 1, 10, 10)
        );

        menu.setBackground(Color.WHITE);

        menu.setBorder(
            BorderFactory.createEmptyBorder(
                20, 20, 20, 20
            )
        );

        menu.setPreferredSize(
            new Dimension(220, 0)
        );

        btnDashboard = new JButton("Dashboard");
        btnPasien = new JButton("Data Pasien");
        btnAntrian = new JButton("Antrian");
        btnPengguna = new JButton("Manajemen Akun");
        btnHakAkses = new JButton("Kelola Hak Akses");
        btnKeluar = new JButton("Keluar");

        // Menu umum
        menu.add(btnDashboard);
        menu.add(btnPasien);
        menu.add(btnAntrian);

        // Menu khusus admin ditambahkan
        // melalui terapkanHakAkses()

        menu.add(btnKeluar);

        // =================================
        // KONTEN UTAMA
        // =================================

        layoutKonten = new CardLayout();

        panelKonten = new JPanel(layoutKonten);

        panelKonten.setBackground(
            new Color(245, 248, 250)
        );

        // =================================
        // DASHBOARD
        // =================================

        JPanel dashboard = new JPanel(
            new BorderLayout()
        );

        dashboard.setBackground(
            new Color(245, 248, 250)
        );

        JLabel welcome = new JLabel(
            "Selamat Datang di Sistem Antrian Klinik",
            SwingConstants.CENTER
        );

        welcome.setFont(
            new Font("Arial", Font.BOLD, 23)
        );

        dashboard.add(
            welcome,
            BorderLayout.CENTER
        );

        // =================================
        // DATA PASIEN
        // =================================

        PasienView pasienView = new PasienView();

        PasienController pasienController =
            new PasienController(pasienView);

        // =================================
        // HALAMAN ANTRIAN
        // =================================

        JPanel antrian = new JPanel(
            new BorderLayout()
        );

        antrian.setBackground(Color.WHITE);

        JLabel judulAntrian = new JLabel(
            "HALAMAN ANTRIAN PASIEN",
            SwingConstants.CENTER
        );

        judulAntrian.setFont(
            new Font("Arial", Font.BOLD, 24)
        );

        antrian.add(
            judulAntrian,
            BorderLayout.CENTER
        );

        // =================================
        // MANAJEMEN AKUN
        // =================================

        PenggunaController penggunaController =
            new PenggunaController();

        penggunaView = new PenggunaView(
            penggunaController
        );

        // =================================
        // KELOLA HAK AKSES
        // =================================

        hakAksesView = new HakAksesView();

        // =================================
        // DAFTARKAN HALAMAN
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
            antrian,
            "ANTRIAN"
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
        // EVENT DATA PASIEN
        // =================================

        btnPasien.addActionListener(e -> {

            layoutKonten.show(
                panelKonten,
                "PASIEN"
            );

        });

        // =================================
        // EVENT ANTRIAN
        // =================================

        btnAntrian.addActionListener(e -> {

            layoutKonten.show(
                panelKonten,
                "ANTRIAN"
            );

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

            int pilihan = JOptionPane.showConfirmDialog(
                frame,
                "Apakah kamu yakin ingin logout?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION
            );

            if (pilihan != JOptionPane.YES_OPTION) {
                return;
            }

            btnKeluar.setEnabled(false);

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

                        if (response != null
                            && response.has("success")
                            && !response.get("success").isJsonNull()
                            && response.get("success").getAsBoolean()) {

                            // Hapus data pengguna
                            penggunaLogin = null;

                            // Sembunyikan menu khusus admin
                            terapkanHakAkses();

                            // Reset halaman ke Dashboard
                            tampilkanDashboard();

                            // Reset password
                            loginView.resetPassword();

                            // Kembali ke Login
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

                            String pesan = "Logout gagal.";

                            if (response != null
                                && response.has("message")
                                && !response.get("message").isJsonNull()) {

                                pesan = response.get(
                                    "message"
                                ).getAsString();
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

        halaman.add(
            menu,
            BorderLayout.WEST
        );

        halaman.add(
            panelKonten,
            BorderLayout.CENTER
        );

        // Halaman awal aplikasi
        tampilkanDashboard();

        return halaman;
    }
}
