
package com.klinik.antrian;

import javax.swing.*;
import java.awt.*;

import com.klinik.antrian.view.pasien.PasienView;

public class Main {

    private static CardLayout cardLayout;
    private static JPanel content;

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Sistem Antrian Klinik");

            frame.setSize(1200, 750);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setLayout(new BorderLayout());

            // =========================
            // HEADER
            // =========================

            JPanel header = new JPanel();
            header.setBackground(new Color(30, 136, 120));
            header.setPreferredSize(new Dimension(1200, 100));
            header.setLayout(new GridLayout(2, 1));

            JLabel title = new JLabel(
                "SISTEM ANTRIAN KLINIK",
                SwingConstants.CENTER
            );

            title.setForeground(Color.WHITE);
            title.setFont(new Font("Arial", Font.BOLD, 28));

            JLabel subtitle = new JLabel(
                "Aplikasi Pelayanan dan Antrian Pasien",
                SwingConstants.CENTER
            );

            subtitle.setForeground(Color.WHITE);
            subtitle.setFont(new Font("Arial", Font.PLAIN, 16));

            header.add(title);
            header.add(subtitle);

            // =========================
            // MENU SAMPING
            // =========================

            JPanel menu = new JPanel();
            menu.setLayout(new GridLayout(4, 1, 10, 10));

            menu.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
            );

            menu.setPreferredSize(new Dimension(220, 0));

            JButton btnDashboard = new JButton("Dashboard");
            JButton btnPasien = new JButton("Data Pasien");
            JButton btnAntrian = new JButton("Antrian");
            JButton btnKeluar = new JButton("Keluar");

            menu.add(btnDashboard);
            menu.add(btnPasien);
            menu.add(btnAntrian);
            menu.add(btnKeluar);

            // =========================
            // KONTEN UTAMA
            // =========================

            cardLayout = new CardLayout();

            content = new JPanel(cardLayout);

            content.setBackground(
                new Color(245, 248, 250)
            );

            // HALAMAN DASHBOARD

            JPanel dashboard = new JPanel(new BorderLayout());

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

            dashboard.add(welcome, BorderLayout.CENTER);

            // HALAMAN DATA PASIEN

            PasienView pasienView = new PasienView();

            // HALAMAN ANTRIAN

            JPanel antrian = new JPanel(new BorderLayout());

            antrian.setBackground(Color.WHITE);

            JLabel judulAntrian = new JLabel(
                "HALAMAN ANTRIAN PASIEN",
                SwingConstants.CENTER
            );

            judulAntrian.setFont(
                new Font("Arial", Font.BOLD, 24)
            );

            antrian.add(judulAntrian, BorderLayout.CENTER);

            // MASUKKAN SEMUA HALAMAN

            content.add(dashboard, "DASHBOARD");
            content.add(pasienView, "PASIEN");
            content.add(antrian, "ANTRIAN");

            // =========================
            // AKSI TOMBOL MENU
            // =========================

            btnDashboard.addActionListener(e -> {
                cardLayout.show(content, "DASHBOARD");
            });

            btnPasien.addActionListener(e -> {
                cardLayout.show(content, "PASIEN");
            });

            btnAntrian.addActionListener(e -> {
                cardLayout.show(content, "ANTRIAN");
            });

            btnKeluar.addActionListener(e -> {

                int pilihan = JOptionPane.showConfirmDialog(
                    frame,
                    "Apakah kamu yakin ingin keluar?",
                    "Konfirmasi",
                    JOptionPane.YES_NO_OPTION
                );

                if (pilihan == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            });

            // =========================
            // TAMPILKAN FRAME
            // =========================

            frame.add(header, BorderLayout.NORTH);
            frame.add(menu, BorderLayout.WEST);
            frame.add(content, BorderLayout.CENTER);

            // Halaman awal
            cardLayout.show(content, "DASHBOARD");

            frame.setVisible(true);

        });
    }
}
