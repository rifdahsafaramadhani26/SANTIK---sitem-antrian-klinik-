package view.auth;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.*;
import java.util.function.Consumer;

import controller.AuthController;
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

        final Color teal = new Color(20, 125, 115);
        final Color tealDark = new Color(17, 91, 88);
        final Color text = new Color(42, 57, 65);
        final Color muted = new Color(105, 122, 131);

        setLayout(new GridBagLayout());
        setBackground(new Color(243, 248, 248));
        setBorder(new EmptyBorder(28, 32, 28, 32));

        JPanel card = new JPanel(new GridLayout(1, 2));
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(960, 560));
        card.setMaximumSize(new Dimension(1100, 650));

        // Panel identitas SANTIK di sisi kiri.
        JPanel brand = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0,
                    new Color(23, 139, 126), getWidth(), getHeight(), tealDark));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        brand.setOpaque(false);
        brand.setLayout(new BoxLayout(brand, BoxLayout.Y_AXIS));
        brand.setBorder(new EmptyBorder(55, 48, 42, 42));

        JLabel logo = new JLabel("SANTIK");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 38));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tagline = new JLabel("Sistem Antrian Klinik");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        tagline.setForeground(new Color(220, 245, 240));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel headline = new JLabel("<html>Pelayanan kesehatan<br>yang lebih tertata<br>dan terintegrasi.</html>");
        headline.setFont(new Font("Segoe UI", Font.BOLD, 27));
        headline.setForeground(Color.WHITE);
        headline.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = new JLabel(
            "<html><div style='width:300px;line-height:1.5'>"
            + "Kelola pendaftaran kunjungan, antrean pasien, dan pemeriksaan "
            + "dalam satu sistem yang mudah digunakan dan terorganisasi."
            + "</div></html>");
        description.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        description.setForeground(new Color(225, 244, 240));
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel footer = new JLabel("PUSKESMAS SINDANG");
        footer.setFont(new Font("Segoe UI", Font.BOLD, 11));
        footer.setForeground(new Color(205, 235, 228));
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);

        brand.add(Box.createVerticalStrut(12));
        brand.add(logo);
        brand.add(Box.createVerticalStrut(7));
        brand.add(tagline);
        brand.add(Box.createVerticalStrut(58));
        brand.add(headline);
        brand.add(Box.createVerticalStrut(18));
        brand.add(description);
        brand.add(Box.createVerticalGlue());
        brand.add(footer);

        // Panel form login di sisi kanan.
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(48, 52, 42, 52));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);

        JLabel title = new JLabel("Selamat Datang");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(text);
        gbc.gridy = 0;
        form.add(title, gbc);

        JLabel subtitle = new JLabel("Silakan masuk menggunakan akun SANTIK Anda.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(muted);
        gbc.gridy = 1;
        gbc.insets = new Insets(5, 0, 30, 0);
        form.add(subtitle, gbc);

        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblUsername.setForeground(text);
        gbc.gridy = 2;
        gbc.insets = new Insets(7, 0, 7, 0);
        form.add(lblUsername, gbc);

        txtUsername = new JTextField();
        styleInput(txtUsername);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 18, 0);
        form.add(txtUsername, gbc);

        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPassword.setForeground(text);
        gbc.gridy = 4;
        gbc.insets = new Insets(7, 0, 7, 0);
        form.add(lblPassword, gbc);

        txtPassword = new JPasswordField();
        styleInput(txtPassword);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 10, 0);
        form.add(txtPassword, gbc);

        lblPesan = new JLabel(" ", SwingConstants.CENTER);
        lblPesan.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblPesan.setForeground(new Color(190, 65, 65));
        gbc.gridy = 6;
        gbc.insets = new Insets(3, 0, 10, 0);
        form.add(lblPesan, gbc);

        btnLogin = new JButton("MASUK");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setBackground(teal);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setOpaque(true);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setPreferredSize(new Dimension(300, 46));
        btnLogin.setBorder(new EmptyBorder(10, 15, 10, 15));
        btnLogin.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                if (btnLogin.isEnabled()) btnLogin.setBackground(tealDark);
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                if (btnLogin.isEnabled()) btnLogin.setBackground(teal);
            }
        });
        gbc.gridy = 7;
        gbc.insets = new Insets(5, 0, 12, 0);
        form.add(btnLogin, gbc);

        JLabel helper = new JLabel("Gunakan username dan password yang terdaftar.", SwingConstants.CENTER);
        helper.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        helper.setForeground(muted);
        gbc.gridy = 8;
        gbc.insets = new Insets(10, 0, 0, 0);
        form.add(helper, gbc);

        card.add(brand);
        card.add(form);

        GridBagConstraints outer = new GridBagConstraints();
        outer.gridx = 0;
        outer.gridy = 0;
        outer.weightx = 1;
        outer.weighty = 1;
        outer.fill = GridBagConstraints.BOTH;
        outer.anchor = GridBagConstraints.CENTER;
        add(card, outer);

        // Event login tetap menggunakan prosesLogin() yang lama.
        btnLogin.addActionListener(e -> prosesLogin());
        txtPassword.addActionListener(e -> prosesLogin());
        txtUsername.addActionListener(e -> txtPassword.requestFocusInWindow());
    }

    private void styleInput(JTextField input) {
        input.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        input.setForeground(new Color(42, 57, 65));
        input.setBackground(Color.WHITE);
        input.setPreferredSize(new Dimension(320, 46));
        input.setBorder(BorderFactory.createCompoundBorder(
            new javax.swing.border.LineBorder(new Color(222, 232, 233), 1, true),
            new EmptyBorder(10, 13, 10, 13)));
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

    // PERIKSA CALLBACK
    if (onLoginSuccess == null) {
        lblPesan.setForeground(Color.RED);
        lblPesan.setText(
            "Callback login tidak tersedia."
        );
        return;
    }

    // PERIKSA DATA PENGGUNA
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

    // PERIKSA ROLE
    if (!user.has("nama_role")
        || user.get("nama_role").isJsonNull()
        || user.get("nama_role").getAsString()
            .trim().isEmpty()) {

        lblPesan.setForeground(Color.RED);
        lblPesan.setText(
            "Informasi role pengguna tidak ditemukan."
        );
        return;
    }

    // KIRIM DATA PENGGUNA SATU KALI
    onLoginSuccess.accept(user);

    // TAMPILKAN PESAN BERHASIL
    JOptionPane.showMessageDialog(
        LoginView.this,
        "Login berhasil. Selamat datang!",
        "Berhasil",
        JOptionPane.INFORMATION_MESSAGE
    );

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
