
package com.klinik.antrian.view.auth;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.*;
import java.util.function.Consumer;

import com.klinik.antrian.controller.AuthController;
import com.google.gson.JsonObject;

public class LoginView extends JPanel {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JLabel lblPesan;

    private final AuthController authController;

    // CALLBACK MENGIRIM DATA PENGGUNA KE MAIN.JAVA
    private final Consumer<JsonObject> onLoginSuccess;

    // =================================
    // CONSTRUCTOR
    // =================================

    public LoginView(Consumer<JsonObject> onLoginSuccess) {

        this.authController = new AuthController();
        this.onLoginSuccess = onLoginSuccess;

        setLayout(new GridBagLayout());
        setBackground(new Color(240, 245, 248));

        JPanel panel = new JPanel(new GridBagLayout());

        panel.setBackground(Color.WHITE);

        panel.setBorder(
            new EmptyBorder(35, 45, 35, 45)
        );

        panel.setPreferredSize(
            new Dimension(420, 430)
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);

        // =================================
        // JUDUL
        // =================================

        JLabel title = new JLabel(
            "LOGIN SISTEM ANTRIAN KLINIK",
            SwingConstants.CENTER
        );

        title.setFont(
            new Font("Arial", Font.BOLD, 21)
        );

        title.setForeground(
            new Color(30, 136, 120)
        );

        gbc.gridy = 0;
        panel.add(title, gbc);

        JLabel subtitle = new JLabel(
            "Silakan masuk menggunakan akun Anda",
            SwingConstants.CENTER
        );

        subtitle.setFont(
            new Font("Arial", Font.PLAIN, 13)
        );

        gbc.gridy = 1;
        gbc.insets = new Insets(5, 0, 25, 0);

        panel.add(subtitle, gbc);

        // =================================
        // USERNAME
        // =================================

        gbc.insets = new Insets(8, 0, 5, 0);

        JLabel lblUsername = new JLabel("Username");

        lblUsername.setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        gbc.gridy = 2;
        panel.add(lblUsername, gbc);

        txtUsername = new JTextField();

        txtUsername.setFont(
            new Font("Arial", Font.PLAIN, 15)
        );

        txtUsername.setPreferredSize(
            new Dimension(300, 40)
        );

        gbc.gridy = 3;
        panel.add(txtUsername, gbc);

        // =================================
        // PASSWORD
        // =================================

        JLabel lblPassword = new JLabel("Password");

        lblPassword.setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        gbc.gridy = 4;
        panel.add(lblPassword, gbc);

        txtPassword = new JPasswordField();

        txtPassword.setFont(
            new Font("Arial", Font.PLAIN, 15)
        );

        txtPassword.setPreferredSize(
            new Dimension(300, 40)
        );

        gbc.gridy = 5;
        panel.add(txtPassword, gbc);

        // =================================
        // PESAN LOGIN
        // =================================

        lblPesan = new JLabel(
            " ",
            SwingConstants.CENTER
        );

        lblPesan.setForeground(Color.RED);

        lblPesan.setFont(
            new Font("Arial", Font.PLAIN, 12)
        );

        gbc.gridy = 6;
        gbc.insets = new Insets(10, 0, 5, 0);

        panel.add(lblPesan, gbc);

        // =================================
        // TOMBOL LOGIN
        // =================================

        btnLogin = new JButton("MASUK");

        btnLogin.setFont(
            new Font("Arial", Font.BOLD, 15)
        );

        btnLogin.setForeground(Color.WHITE);

        btnLogin.setBackground(
            new Color(30, 136, 120)
        );

        btnLogin.setFocusPainted(false);

        btnLogin.setPreferredSize(
            new Dimension(300, 45)
        );

        btnLogin.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        gbc.gridy = 7;
        gbc.insets = new Insets(10, 0, 5, 0);

        panel.add(btnLogin, gbc);

        // =================================
        // EVENT TOMBOL
        // =================================

        btnLogin.addActionListener(
            e -> prosesLogin()
        );

        txtPassword.addActionListener(
            e -> prosesLogin()
        );

        txtUsername.addActionListener(
            e -> txtPassword.requestFocusInWindow()
        );

        add(panel);
    }

    // =================================
    // PROSES LOGIN
    // =================================

    private void prosesLogin() {

        String username = txtUsername.getText().trim();

        String password = new String(
            txtPassword.getPassword()
        );

        // =================================
        // VALIDASI INPUT
        // =================================

        if (username.isEmpty() || password.isEmpty()) {

            lblPesan.setForeground(Color.RED);

            lblPesan.setText(
                "Username dan password wajib diisi!"
            );

            return;
        }

        // =================================
        // NONAKTIFKAN TOMBOL
        // =================================

        btnLogin.setEnabled(false);

        btnLogin.setText("Memproses...");

        lblPesan.setForeground(Color.GRAY);

        lblPesan.setText(
            "Sedang menghubungkan ke server..."
        );

        // =================================
        // LOGIN MENGGUNAKAN SWINGWORKER
        // =================================

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground()
                    throws Exception {

                return authController.login(
                    username,
                    password
                );
            }

            @Override
            protected void done() {

                try {

                    JsonObject response = get();

                    // =================================
                    // PERIKSA RESPONSE SERVER
                    // =================================

                    if (response == null
                        || !response.has("success")
                        || response.get("success").isJsonNull()) {

                        lblPesan.setForeground(Color.RED);

                        lblPesan.setText(
                            "Response server tidak valid."
                        );

                        return;
                    }

                    // =================================
                    // LOGIN BERHASIL
                    // =================================

                    if (response.get("success").getAsBoolean()) {

                        // AMBIL DATA PENGGUNA
                        // DARI RESPONSE PHP

                        if (!response.has("data")
                            || response.get("data").isJsonNull()
                            || !response.get("data").isJsonObject()) {

                            lblPesan.setForeground(Color.RED);

                            lblPesan.setText(
                                "Data pengguna tidak ditemukan."
                            );

                            return;
                        }

                        JsonObject user =
                            response.getAsJsonObject("data");

                        // PERIKSA INFORMASI ROLE

                        if (!user.has("nama_role")
                            || user.get("nama_role").isJsonNull()
                            || user.get("nama_role").getAsString().trim().isEmpty()) {

                            lblPesan.setForeground(Color.RED);

                            lblPesan.setText(
                                "Informasi role pengguna tidak ditemukan."
                            );

                            return;
                        }

                        // PERIKSA CALLBACK

                        if (onLoginSuccess == null) {

                            lblPesan.setForeground(Color.RED);

                            lblPesan.setText(
                                "Callback login tidak tersedia."
                            );

                            return;
                        }

                        // TAMPILKAN PESAN BERHASIL

                        JOptionPane.showMessageDialog(
                            LoginView.this,
                            "Login berhasil. Selamat datang!",
                            "Berhasil",
                            JOptionPane.INFORMATION_MESSAGE
                        );

                        // KIRIM DATA PENGGUNA KE MAIN.JAVA

                        onLoginSuccess.accept(user);

                    } else {

                        // =================================
                        // LOGIN GAGAL
                        // =================================

                        String pesan = "Login gagal.";

                        if (response.has("message")
                            && !response.get("message").isJsonNull()) {

                            pesan = response.get("message")
                                .getAsString();
                        }

                        lblPesan.setForeground(Color.RED);

                        lblPesan.setText(pesan);

                        txtPassword.setText("");

                        txtPassword.requestFocusInWindow();
                    }

                } catch (Exception e) {

                    lblPesan.setForeground(Color.RED);

                    String pesan = e.getMessage();

                    if (pesan == null || pesan.isEmpty()) {
                        pesan = "Terjadi kesalahan saat login.";
                    }

                    lblPesan.setText(
                        "Terjadi kesalahan: " + pesan
                    );

                } finally {

                    // =================================
                    // AKTIFKAN KEMBALI TOMBOL
                    // =================================

                    btnLogin.setEnabled(true);

                    btnLogin.setText("MASUK");
                }
            }

        }.execute();
    }

    // =================================
    // GETTER USERNAME
    // =================================

    public String getUsername() {

        return txtUsername.getText().trim();
    }

    // =================================
    // RESET PASSWORD
    // =================================

    public void resetPassword() {

        txtPassword.setText("");

        lblPesan.setText(" ");

        txtUsername.requestFocusInWindow();
    }
}
