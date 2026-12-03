
package com.klinik.antrian;

import javax.swing.*;
import java.awt.*;

import com.klinik.antrian.view.auth.LoginView;
import com.klinik.antrian.view.pasien.PasienView;

import com.klinik.antrian.controller.AuthController;
import com.klinik.antrian.controller.PasienController;

import com.google.gson.JsonObject;

public class Main {

    private static CardLayout cardLayout;
    private static JPanel content;

    private static JFrame frame;

    private static AuthController authController;

    private static LoginView loginView;

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // =================================
            // FRAME UTAMA
            // =================================

            frame = new JFrame("Sistem Antrian Klinik");

            frame.setSize(1200, 750);

            frame.setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
            );

            frame.setLocationRelativeTo(null);

            frame.setLayout(new BorderLayout());

            authController = new AuthController();

            // =================================
            // CARD LAYOUT UTAMA
            // =================================

            cardLayout = new CardLayout();

            content = new JPanel(cardLayout);

            content.setBackground(
                new Color(245, 248, 250)
            );

            // =================================
            // HALAMAN LOGIN
            // =================================

            loginView = new LoginView(() -> {

                // Login berhasil

                cardLayout.show(
                    content,
                    "APP"
                );

                frame.setTitle(
                    "Sistem Antrian Klinik - Dashboard"
                );

                frame.revalidate();
                frame.repaint();
            });

            content.add(
                loginView,
                "LOGIN"
            );

            // =================================
            // HALAMAN UTAMA APLIKASI
            // =================================

            JPanel appPanel = buatHalamanUtama();

            content.add(
                appPanel,
                "APP"
            );

            // =================================
            // TAMPILKAN FRAME
            // =================================

            frame.add(
                content,
                BorderLayout.CENTER
            );

            // Halaman awal selalu LOGIN

            cardLayout.show(
                content,
                "LOGIN"
            );

            frame.setVisible(true);

        });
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

        JPanel header = new JPanel();

        header.setBackground(
            new Color(30, 136, 120)
        );

        header.setPreferredSize(
            new Dimension(1200, 100)
        );

        header.setLayout(
            new GridLayout(2, 1)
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

        JPanel menu = new JPanel();

        menu.setLayout(
            new GridLayout(4, 1, 10, 10)
        );

        menu.setBorder(
            BorderFactory.createEmptyBorder(
                20, 20, 20, 20
            )
        );

        menu.setPreferredSize(
            new Dimension(220, 0)
        );

        JButton btnDashboard =
            new JButton("Dashboard");

        JButton btnPasien =
            new JButton("Data Pasien");

        JButton btnAntrian =
            new JButton("Antrian");

        JButton btnKeluar =
            new JButton("Keluar");

        menu.add(btnDashboard);
        menu.add(btnPasien);
        menu.add(btnAntrian);
        menu.add(btnKeluar);

        // =================================
        // KONTEN UTAMA
        // =================================

        CardLayout layoutKonten = new CardLayout();

        JPanel panelKonten = new JPanel(
            layoutKonten
        );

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
        // MODUL 2 - TETAP DIPERTAHANKAN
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
        // MASUKKAN HALAMAN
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

        // =================================
        // EVENT DASHBOARD
        // =================================

        btnDashboard.addActionListener(e -> {

            layoutKonten.show(
                panelKonten,
                "DASHBOARD"
            );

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
        // EVENT LOGOUT
        // =================================

        btnKeluar.addActionListener(e -> {

            int pilihan = JOptionPane.showConfirmDialog(
                frame,
                "Apakah kamu yakin ingin logout?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION
            );

            if (pilihan == JOptionPane.YES_OPTION) {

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
                                && response.get("success").getAsBoolean()) {

                                // Bersihkan data password

                                loginView.resetPassword();

                                // Kembali ke halaman login

                                cardLayout.show(
                                    content,
                                    "LOGIN"
                                );

                                frame.setTitle(
                                    "Sistem Antrian Klinik - Login"
                                );

                            } else {

                                String pesan = "Logout gagal.";

                                if (response != null
                                    && response.has("message")) {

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
                                "Gagal melakukan logout: "
                                    + ex.getMessage(),
                                "Kesalahan",
                                JOptionPane.ERROR_MESSAGE
                            );

                        } finally {

                            btnKeluar.setEnabled(true);

                        }
                    }

                }.execute();
            }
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

        // Halaman awal setelah login

        layoutKonten.show(
            panelKonten,
            "DASHBOARD"
        );

        return halaman;
    }
}
