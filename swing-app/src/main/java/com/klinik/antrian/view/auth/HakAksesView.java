
package com.klinik.antrian.view.auth;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import com.klinik.antrian.api.AuthApi;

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

        JPanel header = new JPanel(
            new BorderLayout()
        );

        header.setBackground(Color.WHITE);

        header.setBorder(
            BorderFactory.createEmptyBorder(
                20, 25, 20, 25
            )
        );

        JLabel judul = new JLabel(
            "MANAJEMEN HAK AKSES"
        );

        judul.setFont(
            new Font("Arial", Font.BOLD, 24)
        );

        judul.setForeground(HIJAU);

        JLabel subtitle = new JLabel(
            "Atur izin akses pengguna berdasarkan role"
        );

        subtitle.setFont(
            new Font("Arial", Font.PLAIN, 13)
        );

        JPanel judulPanel = new JPanel(
            new GridLayout(2, 1, 0, 5)
        );

        judulPanel.setBackground(Color.WHITE);

        judulPanel.add(judul);
        judulPanel.add(subtitle);

        header.add(
            judulPanel,
            BorderLayout.WEST
        );

        add(header, BorderLayout.NORTH);

        // =================================
        // PANEL UTAMA
        // =================================

        JPanel utama = new JPanel(
            new BorderLayout(12, 15)
        );

        utama.setBackground(BACKGROUND);

        utama.setBorder(
            BorderFactory.createEmptyBorder(
                20, 20, 20, 20
            )
        );

        // =================================
        // PILIH ROLE
        // =================================

        JPanel panelRole = new JPanel(
            new FlowLayout(
                FlowLayout.LEFT, 12, 12
            )
        );

        panelRole.setBackground(Color.WHITE);

        JLabel lblRole = new JLabel(
            "Pilih Role:"
        );

        lblRole.setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        comboRole = new JComboBox<>();

        comboRole.setPreferredSize(
            new Dimension(200, 35)
        );

        btnRefresh = new JButton("Refresh");

        btnRefresh.setFocusPainted(false);

        panelRole.add(lblRole);
        panelRole.add(comboRole);
        panelRole.add(btnRefresh);

        // =================================
        // TABEL HAK AKSES
        // =================================

        model = new DefaultTableModel(
            new Object[] {
                "Modul",
                "Lihat",
                "Tambah",
                "Ubah",
                "Hapus"
            },
            0
        ) {

            @Override
            public boolean isCellEditable(
                int row,
                int column
            ) {
                return column >= 1;
            }

            @Override
            public Class<?> getColumnClass(
                int column
            ) {

                if (column >= 1) {
                    return Boolean.class;
                }

                return String.class;
            }
        };

        tabel = new JTable(model);

        tabel.setRowHeight(40);

        tabel.setFont(
            new Font("Arial", Font.PLAIN, 14)
        );

        tabel.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        tabel.getTableHeader()
            .setReorderingAllowed(false);

        tabel.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        tabel.setGridColor(
            new Color(225, 230, 235)
        );

        JScrollPane scroll = new JScrollPane(tabel);

        // =================================
        // PANEL TOMBOL
        // =================================

        JPanel panelTombol = new JPanel(
            new FlowLayout(
                FlowLayout.RIGHT, 10, 10
            )
        );

        panelTombol.setBackground(Color.WHITE);

        btnSimpan = new JButton(
            "Simpan Hak Akses"
        );

        btnSimpan.setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        btnSimpan.setBackground(HIJAU);
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFocusPainted(false);

        btnSimpan.setPreferredSize(
            new Dimension(180, 40)
        );

        panelTombol.add(btnSimpan);

        // =================================
        // GABUNGKAN PANEL
        // =================================

        JPanel panelAtas = new JPanel(
            new BorderLayout()
        );

        panelAtas.setBackground(BACKGROUND);

        panelAtas.add(
            panelRole,
            BorderLayout.CENTER
        );

        utama.add(
            panelAtas,
            BorderLayout.NORTH
        );

        utama.add(
            scroll,
            BorderLayout.CENTER
        );

        utama.add(
            panelTombol,
            BorderLayout.SOUTH
        );

        add(utama, BorderLayout.CENTER);

        // =================================
        // EVENT
        // =================================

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

        btnSimpan.addActionListener(
            e -> simpanHakAkses()
        );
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
