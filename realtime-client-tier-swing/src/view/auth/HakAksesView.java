package view.auth;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import api.AuthApi;

public class HakAksesView extends JPanel {

    private final AuthApi api;

    private JComboBox<RoleItem> comboRole;
    private JTable tabel;
    private DefaultTableModel model;

    private JButton btnSimpan;
    private JButton btnRefresh;

    private boolean sedangMemuatRole = false;
    private boolean sedangMemuatRequest = false;
    private boolean sudahMemuatRole = false;

    private final Color HIJAU =
        new Color(30, 136, 120);

    private final Color BACKGROUND =
        new Color(245, 248, 250);

    // =====================================
    // CONSTRUCTOR
    // =====================================

    public HakAksesView() {

        api = new AuthApi();

        setLayout(new BorderLayout());
        setBackground(BACKGROUND);

        buatTampilan();

        // Jangan memuat API di constructor.
        // Muat data ketika halaman dibuka setelah login.

        addComponentListener(new ComponentAdapter() {

            @Override
            public void componentShown(ComponentEvent e) {

                if (!sudahMemuatRole
                    && !sedangMemuatRequest) {

                    muatRole();
                }
            }
        });
    }

    // =====================================
    // MEMUAT DATA SECARA MANUAL
    // =====================================

    public void muatData() {

        if (sedangMemuatRequest) {
            return;
        }

        sudahMemuatRole = false;

        muatRole();
    }

    // =====================================
    // TAMPILAN UTAMA
    // =====================================

    private void buatTampilan() {

        setLayout(new BorderLayout(0, 16));
        setBackground(new Color(241, 247, 246));
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        // HEADER HALAMAN
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel judulPanel = new JPanel();
        judulPanel.setOpaque(false);
        judulPanel.setLayout(new BoxLayout(judulPanel, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Manajemen Hak Akses");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 27));
        judul.setForeground(new Color(27, 69, 72));

        JLabel subtitle = new JLabel(
            "Atur izin lihat, tambah, ubah, dan hapus berdasarkan role pengguna."
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(105, 126, 132));

        judulPanel.add(judul);
        judulPanel.add(Box.createVerticalStrut(5));
        judulPanel.add(subtitle);
        header.add(judulPanel, BorderLayout.WEST);

        JLabel badge = new JLabel("  PENGATURAN AKSES  ");
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setForeground(new Color(17, 105, 96));
        badge.setOpaque(true);
        badge.setBackground(new Color(218, 241, 235));
        badge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(190, 225, 216), 1, true),
            BorderFactory.createEmptyBorder(7, 9, 7, 9)
        ));
        header.add(badge, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // AREA UTAMA
        JPanel utama = new JPanel(new BorderLayout(0, 14));
        utama.setOpaque(false);

        // KARTU PILIH ROLE
        JPanel panelRole = buatKartuAkses(new BorderLayout(12, 0));
        panelRole.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(222, 234, 233), 1, true),
            BorderFactory.createEmptyBorder(15, 18, 15, 18)
        ));

        JPanel keteranganRole = new JPanel();
        keteranganRole.setOpaque(false);
        keteranganRole.setLayout(new BoxLayout(keteranganRole, BoxLayout.Y_AXIS));

        JLabel lblRole = new JLabel("Pilih Role Pengguna");
        lblRole.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblRole.setForeground(new Color(38, 61, 64));

        JLabel petunjukRole = new JLabel(
            "Pilih role untuk melihat dan mengatur izin setiap modul."
        );
        petunjukRole.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        petunjukRole.setForeground(new Color(120, 137, 142));

        keteranganRole.add(lblRole);
        keteranganRole.add(Box.createVerticalStrut(4));
        keteranganRole.add(petunjukRole);

        JPanel kontrolRole = new JPanel(new FlowLayout(FlowLayout.RIGHT, 9, 2));
        kontrolRole.setOpaque(false);

        comboRole = new JComboBox<>();
        comboRole.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comboRole.setPreferredSize(new Dimension(220, 40));

        btnRefresh = new JButton("Refresh");
        aturTombolAkses(btnRefresh,
            new Color(235, 244, 243), new Color(45, 83, 82));
        btnRefresh.setPreferredSize(new Dimension(105, 40));

        kontrolRole.add(comboRole);
        kontrolRole.add(btnRefresh);
        panelRole.add(keteranganRole, BorderLayout.CENTER);
        panelRole.add(kontrolRole, BorderLayout.EAST);

        // KARTU TABEL HAK AKSES
        JPanel panelTabel = buatKartuAkses(new BorderLayout(0, 10));
        panelTabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(222, 234, 233), 1, true),
            BorderFactory.createEmptyBorder(15, 17, 15, 17)
        ));

        JPanel infoTabel = new JPanel(new BorderLayout());
        infoTabel.setOpaque(false);

        JLabel judulTabel = new JLabel("Daftar Izin Modul");
        judulTabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        judulTabel.setForeground(new Color(38, 61, 64));

        JLabel subjudulTabel = new JLabel(
            "Centang izin yang diperbolehkan untuk role terpilih."
        );
        subjudulTabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subjudulTabel.setForeground(new Color(120, 137, 142));

        JPanel teksTabel = new JPanel();
        teksTabel.setOpaque(false);
        teksTabel.setLayout(new BoxLayout(teksTabel, BoxLayout.Y_AXIS));
        teksTabel.add(judulTabel);
        teksTabel.add(Box.createVerticalStrut(4));
        teksTabel.add(subjudulTabel);
        infoTabel.add(teksTabel, BorderLayout.WEST);

        model = new DefaultTableModel(
            new Object[] {"Modul", "Lihat", "Tambah", "Ubah", "Hapus"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column >= 1;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                return column >= 1 ? Boolean.class : String.class;
            }
        };

        tabel = new JTable(model);
        tabel.setRowHeight(44);
        tabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabel.setForeground(new Color(48, 65, 70));
        tabel.setBackground(Color.WHITE);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabel.setSelectionBackground(new Color(218, 241, 235));
        tabel.setSelectionForeground(new Color(27, 69, 72));
        tabel.setGridColor(new Color(231, 238, 238));
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);
        tabel.setFillsViewportHeight(true);
        tabel.setIntercellSpacing(new Dimension(0, 1));

        tabel.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabel.getTableHeader().setForeground(new Color(45, 76, 78));
        tabel.getTableHeader().setBackground(new Color(229, 243, 240));
        tabel.getTableHeader().setPreferredSize(new Dimension(0, 44));
        tabel.getTableHeader().setReorderingAllowed(false);

        // Lebar kolom agar modul tetap terbaca dan izin rata di tengah.
        tabel.getColumnModel().getColumn(0).setPreferredWidth(300);
        for (int i = 1; i < tabel.getColumnCount(); i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(105);
        }

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getHorizontalScrollBar().setUnitIncrement(16);

        panelTabel.add(infoTabel, BorderLayout.NORTH);
        panelTabel.add(scroll, BorderLayout.CENTER);

        // KARTU TOMBOL SIMPAN
        JPanel panelTombol = buatKartuAkses(new BorderLayout());
        panelTombol.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(222, 234, 233), 1, true),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JLabel catatan = new JLabel(
            "Perubahan izin akan diterapkan setelah disimpan."
        );
        catatan.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        catatan.setForeground(new Color(120, 137, 142));

        btnSimpan = new JButton("Simpan Hak Akses");
        aturTombolAkses(btnSimpan,
            new Color(20, 125, 115), Color.WHITE);
        btnSimpan.setPreferredSize(new Dimension(190, 42));

        panelTombol.add(catatan, BorderLayout.CENTER);
        panelTombol.add(btnSimpan, BorderLayout.EAST);

        utama.add(panelRole, BorderLayout.NORTH);
        utama.add(panelTabel, BorderLayout.CENTER);
        utama.add(panelTombol, BorderLayout.SOUTH);
        add(utama, BorderLayout.CENTER);

        // EVENT ASLI DIPERTAHANKAN
        comboRole.addActionListener(e -> {
            if (!sedangMemuatRole
                && comboRole.getSelectedItem() != null
                && !sedangMemuatRequest) {
                muatHakAkses();
            }
        });

        btnRefresh.addActionListener(e -> {
            sudahMemuatRole = false;
            muatRole();
        });

        btnSimpan.addActionListener(e -> simpanHakAkses());
    }

    // Card putih dengan bayangan halus untuk membedakan panel dari background.
    private JPanel buatKartuAkses(java.awt.LayoutManager layout) {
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
        return panel;
    }

    private void aturTombolAkses(JButton tombol, Color latar, Color teks) {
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
    // MEMUAT DAFTAR ROLE
    // =====================================

    private void muatRole() {

        if (sedangMemuatRequest) {
            return;
        }

        sedangMemuatRequest = true;

        setLoading(true);

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground()
                throws Exception {

                // Pastikan sesi login aktif dahulu.

                JsonObject sesi = api.cekSesi();

                if (!berhasil(sesi)) {

                    return null;
                }

                // Ambil daftar role setelah login.

                return api.getDaftarRole();
            }

            @Override
            protected void done() {

                try {

                    JsonObject response = get();

                    // Belum login.
                    // Jangan tampilkan error saat aplikasi
                    // baru dibuka.

                    if (response == null) {

                        return;
                    }

                    periksaResponse(response);

                    JsonArray data =
                        response.has("data")
                        && response.get("data").isJsonArray()
                        ? response.getAsJsonArray("data")
                        : null;

                    if (data == null) {

                        throw new IllegalStateException(
                            "Data role tidak ditemukan."
                        );
                    }

                    sedangMemuatRole = true;

                    comboRole.removeAllItems();

                    for (JsonElement element : data) {

                        if (!element.isJsonObject()) {
                            continue;
                        }

                        JsonObject role =
                            element.getAsJsonObject();

                        int idRole = getInt(
                            role,
                            "id_role"
                        );

                        String namaRole = getString(
                            role,
                            "nama_role"
                        );

                        if (idRole > 0
                            && !namaRole.equals("-")) {

                            comboRole.addItem(
                                new RoleItem(
                                    idRole,
                                    namaRole
                                )
                            );
                        }
                    }

                    sedangMemuatRole = false;

                    sudahMemuatRole = true;

                    if (comboRole.getItemCount() > 0) {

                        comboRole.setSelectedIndex(0);

                        sedangMemuatRequest = false;

                        muatHakAkses();

                    } else {

                        model.setRowCount(0);

                        sedangMemuatRequest = false;

                        setLoading(false);

                        tampilkanPesan(
                            "Belum ada role yang tersedia.",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                    }

                } catch (Exception e) {

                    sedangMemuatRole = false;

                    sudahMemuatRole = false;

                    tampilkanError(
                        "Gagal memuat daftar role:\n"
                        + pesanError(e)
                    );

                } finally {

                    sedangMemuatRequest = false;

                    setLoading(false);
                }
            }

        }.execute();
    }

    // =====================================
    // MEMUAT HAK AKSES BERDASARKAN ROLE
    // =====================================

    private void muatHakAkses() {

        RoleItem role =
            (RoleItem) comboRole.getSelectedItem();

        if (role == null || sedangMemuatRequest) {
            return;
        }

        sedangMemuatRequest = true;

        setLoading(true);

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground()
                throws Exception {

                return api.getDaftarHakAkses(
                    role.id
                );
            }

            @Override
            protected void done() {

                try {

                    JsonObject response = get();

                    periksaResponse(response);

                    JsonArray data =
                        response.has("data")
                        && response.get("data").isJsonArray()
                        ? response.getAsJsonArray("data")
                        : null;

                    if (data == null) {

                        throw new IllegalStateException(
                            "Data hak akses tidak ditemukan."
                        );
                    }

                    model.setRowCount(0);

                    for (JsonElement element : data) {

                        if (!element.isJsonObject()) {
                            continue;
                        }

                        JsonObject akses =
                            element.getAsJsonObject();

                        model.addRow(new Object[] {

                            getString(
                                akses,
                                "nama_modul"
                            ),

                            getInt(
                                akses,
                                "boleh_lihat"
                            ) == 1,

                            getInt(
                                akses,
                                "boleh_tambah"
                            ) == 1,

                            getInt(
                                akses,
                                "boleh_ubah"
                            ) == 1,

                            getInt(
                                akses,
                                "boleh_hapus"
                            ) == 1

                        });
                    }

                    if (model.getRowCount() == 0) {

                        tampilkanPesan(
                            "Belum ada pengaturan hak akses untuk role ini.",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                    }

                } catch (Exception e) {

                    tampilkanError(
                        "Gagal memuat hak akses:\n"
                        + pesanError(e)
                    );

                } finally {

                    sedangMemuatRequest = false;

                    setLoading(false);
                }
            }

        }.execute();
    }

    // =====================================
    // SIMPAN HAK AKSES
    // =====================================

    private void simpanHakAkses() {

        RoleItem role =
            (RoleItem) comboRole.getSelectedItem();

        if (role == null) {

            tampilkanError(
                "Silakan pilih role terlebih dahulu."
            );

            return;
        }

        if (model.getRowCount() == 0) {

            tampilkanError(
                "Tidak ada data hak akses untuk disimpan."
            );

            return;
        }

        if (sedangMemuatRequest) {
            return;
        }

        if (tabel.isEditing()) {

            if (!tabel.getCellEditor().stopCellEditing()) {
                return;
            }
        }

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            "Simpan perubahan hak akses untuk role "
                + role.nama + "?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION
        );

        if (pilihan != JOptionPane.YES_OPTION) {
            return;
        }

        final int idRole = role.id;
        final String namaRole = role.nama;

        final Object[][] data =
            new Object[model.getRowCount()][5];

        for (int i = 0; i < model.getRowCount(); i++) {

            for (int j = 0; j < 5; j++) {

                data[i][j] = model.getValueAt(i, j);
            }
        }

        sedangMemuatRequest = true;

        setLoading(true);

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground()
                throws Exception {

                for (Object[] row : data) {

                    String namaModul =
                        row[0].toString();

                    boolean lihat =
                        Boolean.TRUE.equals(row[1]);

                    boolean tambah =
                        Boolean.TRUE.equals(row[2]);

                    boolean ubah =
                        Boolean.TRUE.equals(row[3]);

                    boolean hapus =
                        Boolean.TRUE.equals(row[4]);

                    JsonObject response =
                        api.simpanHakAkses(
                            idRole,
                            namaModul,
                            lihat,
                            tambah,
                            ubah,
                            hapus
                        );

                    periksaResponse(response);
                }

                return null;
            }

            @Override
            protected void done() {

                try {

                    get();

                    tampilkanPesan(
                        "Hak akses role "
                            + namaRole
                            + " berhasil disimpan.",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                } catch (Exception e) {

                    tampilkanError(
                        "Gagal menyimpan hak akses:\n"
                        + pesanError(e)
                    );

                } finally {

                    sedangMemuatRequest = false;

                    setLoading(false);
                }

                // Muat ulang data setelah proses simpan.

                muatHakAkses();
            }

        }.execute();
    }

    // =====================================
    // VALIDASI RESPONSE API
    // =====================================

    private boolean berhasil(JsonObject response) {

        return response != null
            && response.has("success")
            && !response.get("success").isJsonNull()
            && response.get("success").getAsBoolean();
    }

    private void periksaResponse(JsonObject response) {

        if (response == null) {

            throw new IllegalStateException(
                "Tidak ada respons dari server."
            );
        }

        if (!berhasil(response)) {

            String pesan = "Permintaan API gagal.";

            if (response.has("message")
                && !response.get("message").isJsonNull()) {

                pesan =
                    response.get("message").getAsString();
            }

            throw new IllegalStateException(pesan);
        }
    }

    // =====================================
    // HELPER JSON
    // =====================================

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
    // HELPER PESAN ERROR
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

    private void tampilkanPesan(
        String pesan,
        int tipe
    ) {

        JOptionPane.showMessageDialog(
            this,
            pesan,
            "Informasi",
            tipe
        );
    }

    // =====================================
    // LOADING
    // =====================================

    private void setLoading(boolean loading) {

        setCursor(
            loading
                ? Cursor.getPredefinedCursor(
                    Cursor.WAIT_CURSOR
                )
                : Cursor.getDefaultCursor()
        );

        if (comboRole != null) {
            comboRole.setEnabled(!loading);
        }

        if (btnRefresh != null) {
            btnRefresh.setEnabled(!loading);
        }

        if (btnSimpan != null) {
            btnSimpan.setEnabled(!loading);
        }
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
