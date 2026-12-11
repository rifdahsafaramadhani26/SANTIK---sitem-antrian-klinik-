package view.auth;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.regex.Pattern;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import controller.PenggunaController;

public class PenggunaView extends JPanel {

    private final PenggunaController controller;

    private JTable tabel;
    private DefaultTableModel model;
    private JTextField txtCari;

    private final List<RoleItem> daftarRole =
        new ArrayList<>();

    private final Color HIJAU =
        new Color(30, 136, 120);

    public PenggunaView(PenggunaController controller) {

        this.controller = controller;

        setLayout(new BorderLayout());
        setBackground(new Color(245, 248, 250));

        buatTampilan();
    }

    // =====================================
    // TAMPILAN UTAMA
    // =====================================

    private void buatTampilan() {

        setLayout(new BorderLayout(0, 16));
        setBackground(new Color(241, 247, 246));
        setBorder(BorderFactory.createEmptyBorder(22, 24, 20, 24));

        // HEADER HALAMAN
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel judulPanel = new JPanel();
        judulPanel.setOpaque(false);
        judulPanel.setLayout(new BoxLayout(judulPanel, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Manajemen Akun Pengguna");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 27));
        judul.setForeground(new Color(27, 69, 72));

        JLabel subjudul = new JLabel(
            "Kelola akun, identitas pengguna, peran, dan status akses aplikasi SANTIK."
        );
        subjudul.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subjudul.setForeground(new Color(105, 126, 132));

        judulPanel.add(judul);
        judulPanel.add(Box.createVerticalStrut(4));
        judulPanel.add(subjudul);
        header.add(judulPanel, BorderLayout.WEST);

        JLabel penanda = new JLabel("  MANAJEMEN AKUN  ");
        penanda.setFont(new Font("Segoe UI", Font.BOLD, 11));
        penanda.setForeground(new Color(17, 105, 96));
        penanda.setOpaque(true);
        penanda.setBackground(new Color(218, 241, 235));
        penanda.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(190, 225, 216), 1, true),
            BorderFactory.createEmptyBorder(7, 9, 7, 9)
        ));
        header.add(penanda, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // AREA UTAMA
        JPanel utama = new JPanel(new BorderLayout(0, 13));
        utama.setOpaque(false);

        // PANEL PENCARIAN
        JPanel pencarian = buatKartuUI(new BorderLayout(12, 0));
        JPanel infoCari = new JPanel();
        infoCari.setOpaque(false);
        infoCari.setLayout(new BoxLayout(infoCari, BoxLayout.Y_AXIS));

        JLabel labelCari = new JLabel("Cari akun pengguna");
        labelCari.setFont(new Font("Segoe UI", Font.BOLD, 13));
        labelCari.setForeground(new Color(48, 70, 75));

        JLabel petunjukCari = new JLabel(
            "Cari berdasarkan username, nama lengkap, role, atau status akun."
        );
        petunjukCari.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        petunjukCari.setForeground(new Color(120, 137, 142));

        infoCari.add(labelCari);
        infoCari.add(Box.createVerticalStrut(3));
        infoCari.add(petunjukCari);

        JPanel kontrolCari = new JPanel(new BorderLayout(8, 0));
        kontrolCari.setOpaque(false);

        txtCari = new JTextField(23);
        txtCari.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtCari.setForeground(new Color(42, 57, 65));
        txtCari.setBackground(Color.WHITE);
        txtCari.setPreferredSize(new Dimension(260, 40));
        txtCari.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 226, 226), 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JButton btnCari = new JButton("Cari");
        JButton btnRefresh = new JButton("Refresh");
        aturTombolUI(btnCari, new Color(20, 125, 115), Color.WHITE);
        aturTombolUI(btnRefresh, new Color(239, 244, 246), new Color(72, 91, 99));

        JPanel tombolCari = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        tombolCari.setOpaque(false);
        tombolCari.add(btnCari);
        tombolCari.add(btnRefresh);

        kontrolCari.add(txtCari, BorderLayout.CENTER);
        kontrolCari.add(tombolCari, BorderLayout.EAST);
        pencarian.add(infoCari, BorderLayout.CENTER);
        pencarian.add(kontrolCari, BorderLayout.EAST);

        // TABEL - MODEL DAN KOLOM TETAP DIPERTAHANKAN
        model = new DefaultTableModel(
            new String[] {
                "ID Pengguna", "Username", "Nama Lengkap", "Role",
                "Status", "Tanggal Dibuat", "ID Role"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(model);
        tabel.setRowHeight(42);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabel.setForeground(new Color(48, 65, 70));
        tabel.setBackground(Color.WHITE);
        tabel.setSelectionBackground(new Color(218, 241, 235));
        tabel.setSelectionForeground(new Color(27, 69, 72));
        tabel.setGridColor(new Color(231, 238, 238));
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);
        tabel.setFillsViewportHeight(true);
        tabel.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader headerTabel = tabel.getTableHeader();
        headerTabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        headerTabel.setForeground(new Color(45, 76, 78));
        headerTabel.setBackground(new Color(229, 243, 240));
        headerTabel.setPreferredSize(new Dimension(0, 44));
        headerTabel.setReorderingAllowed(false);

        // ID Role tetap berada di model untuk proses ubah akun,
        // tetapi kolomnya tidak ditampilkan kepada pengguna.
        tabel.removeColumn(tabel.getColumnModel().getColumn(6));

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel panelTabel = buatKartuUI(new BorderLayout());
        panelTabel.add(scroll, BorderLayout.CENTER);

        // TOMBOL AKSI
        JPanel aksi = buatKartuUI(
            new FlowLayout(FlowLayout.RIGHT, 9, 8)
        );

        JButton btnTambah = new JButton("Tambah Akun");
        JButton btnDetail = new JButton("Detail");
        JButton btnUbah = new JButton("Ubah Akun");
        JButton btnStatus = new JButton("Nonaktifkan / Aktifkan");

        aturTombolUI(btnTambah, new Color(20, 125, 115), Color.WHITE);
        aturTombolUI(btnDetail, new Color(229, 242, 240), new Color(35, 91, 86));
        aturTombolUI(btnUbah, new Color(226, 237, 250), new Color(45, 91, 150));
        aturTombolUI(btnStatus, new Color(255, 245, 224), new Color(153, 103, 30));

        aksi.add(btnTambah);
        aksi.add(btnDetail);
        aksi.add(btnUbah);
        aksi.add(btnStatus);

        JPanel areaTabel = new JPanel(new BorderLayout(0, 8));
        areaTabel.setOpaque(false);
        areaTabel.add(panelTabel, BorderLayout.CENTER);
        areaTabel.add(aksi, BorderLayout.SOUTH);

        utama.add(pencarian, BorderLayout.NORTH);
        utama.add(areaTabel, BorderLayout.CENTER);
        add(utama, BorderLayout.CENTER);

        // EVENT ASLI - TIDAK DIUBAH
        btnCari.addActionListener(e -> cariAkun());
        txtCari.addActionListener(e -> cariAkun());
        btnRefresh.addActionListener(e -> muatData());
        btnTambah.addActionListener(e -> tambahAkun());
        btnDetail.addActionListener(e -> detailAkun());
        btnUbah.addActionListener(e -> ubahAkun());
        btnStatus.addActionListener(e -> ubahStatusAkun());
    }

    // Card putih dengan sudut membulat dan bayangan lembut.
    private JPanel buatKartuUI(java.awt.LayoutManager layout) {
        JPanel panel = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );
                g2.setColor(new Color(34, 78, 79, 20));
                g2.fillRoundRect(3, 5, getWidth() - 7, getHeight() - 7, 18, 18);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 8, getHeight() - 10, 18, 18);
                g2.setColor(new Color(224, 235, 234));
                g2.drawRoundRect(0, 0, getWidth() - 8, getHeight() - 10, 18, 18);
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(13, 16, 13, 16));
        return panel;
    }

    private void aturTombolUI(JButton tombol, Color latar, Color teks) {
        tombol.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tombol.setForeground(teks);
        tombol.setBackground(latar);
        tombol.setFocusPainted(false);
        tombol.setBorderPainted(false);
        tombol.setOpaque(true);
        tombol.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tombol.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 232, 231), 1, true),
            BorderFactory.createEmptyBorder(9, 15, 9, 15)
        ));
    }

    // =====================================
    // MEMUAT DATA AKUN DAN ROLE
    // =====================================

    public void muatData() {

        setCursor(
            Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)
        );

        new SwingWorker<JsonObject[], Void>() {

            @Override
            protected JsonObject[] doInBackground()
                throws Exception {

                // Ambil role terlebih dahulu.

                JsonObject responseRole =
                    controller.getDaftarRole();

                periksaResponse(responseRole);

                // Setelah role berhasil, ambil akun.

                JsonObject responseAkun =
                    controller.getDaftarAkun();

                periksaResponse(responseAkun);

                return new JsonObject[] {
                    responseRole,
                    responseAkun
                };
            }

            @Override
            protected void done() {

                setCursor(
                    Cursor.getDefaultCursor()
                );

                try {

                    JsonObject[] hasil = get();

                    // Isi daftar role terlebih dahulu.

                    isiDaftarRole(hasil[0]);

                    // Kemudian isi tabel akun.

                    isiTabelAkun(hasil[1]);

                } catch (Exception e) {

                    tampilkanError(
                        "Gagal memuat data akun dan role:\n"
                        + pesanError(e)
                    );
                }
            }

        }.execute();
    }

    // =====================================
    // MEMUAT DAFTAR ROLE
    // =====================================

    private void isiDaftarRole(JsonObject response) {

        daftarRole.clear();

        JsonArray data =
            response.getAsJsonArray("data");

        if (data == null) {
            throw new IllegalStateException(
                "Data role tidak ditemukan."
            );
        }

        for (JsonElement element : data) {

            if (!element.isJsonObject()) {
                continue;
            }

            JsonObject role = element.getAsJsonObject();

            daftarRole.add(
                new RoleItem(
                    role.get("id_role").getAsInt(),
                    getString(role, "nama_role")
                )
            );
        }
    }

    // =====================================
    // MEMUAT TABEL AKUN
    // =====================================

    private void isiTabelAkun(JsonObject response) {

        JsonArray data =
            response.getAsJsonArray("data");

        if (data == null) {
            throw new IllegalStateException(
                "Data akun tidak ditemukan."
            );
        }

        model.setRowCount(0);

        for (JsonElement element : data) {

            if (!element.isJsonObject()) {
                continue;
            }

            JsonObject akun = element.getAsJsonObject();

            model.addRow(new Object[] {

                getInt(akun, "id_pengguna"),

                getString(akun, "username"),

                getString(akun, "nama_lengkap"),

                getString(akun, "nama_role"),

                getInt(akun, "aktif") == 1
                    ? "Aktif"
                    : "Nonaktif",

                getString(akun, "created_at"),

                getInt(akun, "id_role")
            });
        }

        cariAkun();
    }

    // =====================================
    // TAMBAH AKUN
    // =====================================

    private void tambahAkun() {

        if (daftarRole.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Daftar role belum tersedia. Silakan refresh.",
                "Informasi",
                JOptionPane.WARNING_MESSAGE
            );

            muatData();
            return;
        }

        JTextField username = new JTextField(20);

        JTextField nama = new JTextField(20);

        JPasswordField password =
            new JPasswordField(20);

        JComboBox<RoleItem> comboRole =
            new JComboBox<>(
                daftarRole.toArray(new RoleItem[0])
            );

        JPanel form = buatForm(
            username,
            nama,
            password,
            comboRole,
            true
        );

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            form,
            "Tambah Akun Pengguna",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }

        RoleItem role =
            (RoleItem) comboRole.getSelectedItem();

        String user = username.getText().trim();

        String namaLengkap = nama.getText().trim();

        String pass = new String(password.getPassword());

        if (user.isEmpty()
            || namaLengkap.isEmpty()
            || pass.isEmpty()
            || role == null) {

            tampilkanError(
                "Semua data akun wajib diisi."
            );

            return;
        }

        jalankan(
            () -> controller.tambahAkun(
                user,
                pass,
                namaLengkap,
                role.id
            ),
            "Akun berhasil ditambahkan."
        );
    }

    // =====================================
    // DETAIL AKUN
    // =====================================

    private void detailAkun() {

        int row = getBarisModelTerpilih();

        if (row < 0) {
            tampilkanPilihAkun();
            return;
        }

        String informasi =
            "ID Pengguna: "
            + model.getValueAt(row, 0)

            + "\nUsername: "
            + model.getValueAt(row, 1)

            + "\nNama Lengkap: "
            + model.getValueAt(row, 2)

            + "\nRole: "
            + model.getValueAt(row, 3)

            + "\nStatus: "
            + model.getValueAt(row, 4)

            + "\nTanggal Dibuat: "
            + model.getValueAt(row, 5);

        JOptionPane.showMessageDialog(
            this,
            informasi,
            "Detail Akun",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // =====================================
    // UBAH AKUN
    // =====================================

    private void ubahAkun() {

        int row = getBarisModelTerpilih();

        if (row < 0) {
            tampilkanPilihAkun();
            return;
        }

        if (daftarRole.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Daftar role belum tersedia. Silakan refresh."
            );

            muatData();
            return;
        }

        int id = Integer.parseInt(
            model.getValueAt(row, 0).toString()
        );

        String usernameLama =
            model.getValueAt(row, 1).toString();

        String namaLama =
            model.getValueAt(row, 2).toString();

        int idRoleLama = Integer.parseInt(
            model.getValueAt(row, 6).toString()
        );

        JTextField username =
            new JTextField(usernameLama, 20);

        JTextField nama =
            new JTextField(namaLama, 20);

        JPasswordField password =
            new JPasswordField(20);

        JComboBox<RoleItem> comboRole =
            new JComboBox<>(
                daftarRole.toArray(new RoleItem[0])
            );

        // Pilih role lama sesuai ID Role.

        for (int i = 0; i < comboRole.getItemCount(); i++) {

            RoleItem item = comboRole.getItemAt(i);

            if (item.id == idRoleLama) {
                comboRole.setSelectedIndex(i);
                break;
            }
        }

        JPanel form = buatForm(
            username,
            nama,
            password,
            comboRole,
            false
        );

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            form,
            "Ubah Akun Pengguna",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }

        RoleItem role =
            (RoleItem) comboRole.getSelectedItem();

        String user = username.getText().trim();

        String namaLengkap = nama.getText().trim();

        String pass = new String(password.getPassword());

        if (user.isEmpty()
            || namaLengkap.isEmpty()
            || role == null) {

            tampilkanError(
                "Username, nama lengkap, dan role wajib diisi."
            );

            return;
        }

        jalankan(
            () -> controller.ubahAkun(
                id,
                user,
                namaLengkap,
                role.id,
                pass
            ),
            "Data akun berhasil diubah."
        );
    }

    // =====================================
    // AKTIFKAN / NONAKTIFKAN AKUN
    // =====================================

    private void ubahStatusAkun() {

        int row = getBarisModelTerpilih();

        if (row < 0) {
            tampilkanPilihAkun();
            return;
        }

        int id = Integer.parseInt(
            model.getValueAt(row, 0).toString()
        );

        String username =
            model.getValueAt(row, 1).toString();

        String status =
            model.getValueAt(row, 4).toString();

        boolean aktif = status.equals("Aktif");

        String tindakan = aktif
            ? "menonaktifkan"
            : "mengaktifkan";

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            "Apakah kamu yakin ingin "
                + tindakan
                + " akun "
                + username
                + "?",
            "Konfirmasi Perubahan Status",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        jalankan(
            () -> aktif
                ? controller.nonaktifkanAkun(id)
                : controller.aktifkanAkun(id),

            aktif
                ? "Akun berhasil dinonaktifkan."
                : "Akun berhasil diaktifkan."
        );
    }

    // =====================================
    // FORM AKUN
    // =====================================

    private JPanel buatForm(
        JTextField username,
        JTextField nama,
        JPasswordField password,
        JComboBox<RoleItem> comboRole,
        boolean tambah
    ) {

        JPanel form = new JPanel(
            new GridLayout(0, 2, 10, 12)
        );

        form.add(new JLabel("Username"));
        form.add(username);

        form.add(new JLabel("Nama Lengkap"));
        form.add(nama);

        form.add(
            new JLabel(
                tambah
                    ? "Password"
                    : "Password Baru (opsional)"
            )
        );

        form.add(password);

        form.add(new JLabel("Role"));
        form.add(comboRole);

        return form;
    }

    // =====================================
    // PENCARIAN
    // =====================================

    private void cariAkun() {

        String keyword =
            txtCari.getText().trim();

        TableRowSorter<DefaultTableModel> sorter =
            new TableRowSorter<>(model);

        tabel.setRowSorter(sorter);

        if (keyword.isEmpty()) {

            sorter.setRowFilter(null);

        } else {

            sorter.setRowFilter(
                javax.swing.RowFilter.regexFilter(
                    "(?i)" + Pattern.quote(keyword),
                    1,
                    2,
                    3,
                    4
                )
            );
        }
    }

    // =====================================
    // MENGAMBIL BARIS MODEL TERPILIH
    // =====================================

    private int getBarisModelTerpilih() {

        int row = tabel.getSelectedRow();

        if (row < 0) {
            return -1;
        }

        return tabel.convertRowIndexToModel(row);
    }

    // =====================================
    // MENJALANKAN PROSES API
    // =====================================

    private void jalankan(
        Supplier<JsonObject> tugas,
        String pesanBerhasil
    ) {

        setCursor(
            Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)
        );

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground() {

                return tugas.get();
            }

            @Override
            protected void done() {

                setCursor(
                    Cursor.getDefaultCursor()
                );

                try {

                    JsonObject response = get();

                    periksaResponse(response);

                    JOptionPane.showMessageDialog(
                        PenggunaView.this,
                        getMessage(response),
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    muatData();

                } catch (Exception e) {

                    tampilkanError(
                        "Proses gagal:\n" + pesanError(e)
                    );
                }
            }

        }.execute();
    }

    // =====================================
    // VALIDASI RESPONSE
    // =====================================

    private void periksaResponse(JsonObject response) {

        if (response == null) {

            throw new IllegalStateException(
                "Tidak ada respons dari server."
            );
        }

        if (!response.has("success")
            || response.get("success").isJsonNull()
            || !response.get("success").getAsBoolean()) {

            throw new IllegalStateException(
                getMessage(response)
            );
        }
    }

    // =====================================
    // HELPER JSON
    // =====================================

    private String getMessage(JsonObject response) {

        if (response != null
            && response.has("message")
            && !response.get("message").isJsonNull()) {

            return response.get("message").getAsString();
        }

        return "Tidak ada respons dari server.";
    }

    private String getString(
        JsonObject object,
        String key
    ) {

        if (object != null
            && object.has(key)
            && !object.get(key).isJsonNull()) {

            return object.get(key).getAsString();
        }

        return "-";
    }

    private int getInt(
        JsonObject object,
        String key
    ) {

        if (object != null
            && object.has(key)
            && !object.get(key).isJsonNull()) {

            return object.get(key).getAsInt();
        }

        return 0;
    }

    // =====================================
    // HELPER ERROR
    // =====================================

    private String pesanError(Exception e) {

        Throwable penyebab = e;

        while (penyebab.getCause() != null) {
            penyebab = penyebab.getCause();
        }

        String pesan = penyebab.getMessage();

        return pesan == null
            ? penyebab.toString()
            : pesan;
    }

    private void tampilkanError(String pesan) {

        JOptionPane.showMessageDialog(
            this,
            pesan,
            "Kesalahan",
            JOptionPane.ERROR_MESSAGE
        );
    }

    private void tampilkanPilihAkun() {

        JOptionPane.showMessageDialog(
            this,
            "Silakan pilih akun terlebih dahulu.",
            "Informasi",
            JOptionPane.WARNING_MESSAGE
        );
    }

    // =====================================
    // MODEL ROLE
    // =====================================

    private static class RoleItem {

        private final int id;
        private final String nama;

        RoleItem(int id, String nama) {

            this.id = id;
            this.nama = nama;
        }

        @Override
        public String toString() {
            return nama;
        }
    }
}
