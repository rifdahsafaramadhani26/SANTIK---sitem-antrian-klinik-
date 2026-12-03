
package com.klinik.antrian.view.auth;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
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

import com.klinik.antrian.controller.PenggunaController;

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

        JPanel header = new JPanel(new BorderLayout());

        header.setBackground(Color.WHITE);

        header.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel judul = new JLabel(
            "MANAJEMEN AKUN PENGGUNA"
        );

        judul.setFont(
            new Font("Arial", Font.BOLD, 27)
        );

        header.add(judul, BorderLayout.WEST);

        add(header, BorderLayout.NORTH);

        JPanel utama = new JPanel(new BorderLayout(10, 10));

        utama.setBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        utama.setBackground(
            new Color(245, 248, 250)
        );

        // PENCARIAN

        JPanel pencarian = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        pencarian.setBackground(
            new Color(245, 248, 250)
        );

        pencarian.add(new JLabel("Cari Akun:"));

        txtCari = new JTextField(25);

        JButton btnCari = new JButton("Cari");
        JButton btnRefresh = new JButton("Refresh");

        pencarian.add(txtCari);
        pencarian.add(btnCari);
        pencarian.add(btnRefresh);

        // TABEL

        model = new DefaultTableModel(
            new String[] {
                "ID Pengguna",
                "Username",
                "Nama Lengkap",
                "Role",
                "Status",
                "Tanggal Dibuat",
                "ID Role"
            },
            0
        ) {
            @Override
            public boolean isCellEditable(
                int row,
                int column
            ) {
                return false;
            }
        };

        tabel = new JTable(model);

        tabel.setRowHeight(32);

        tabel.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        tabel.setFont(
            new Font("Arial", Font.PLAIN, 13)
        );

        tabel.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        // ID Role tetap tersimpan di model,
        // tetapi tidak ditampilkan pada tabel.

        tabel.removeColumn(
            tabel.getColumnModel().getColumn(6)
        );

        JScrollPane scroll = new JScrollPane(tabel);

        // TOMBOL AKSI

        JPanel aksi = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 10)
        );

        aksi.setBackground(Color.WHITE);

        JButton btnTambah = new JButton("Tambah Akun");
        JButton btnDetail = new JButton("Detail");
        JButton btnUbah = new JButton("Ubah Akun");

        JButton btnStatus = new JButton(
            "Nonaktifkan / Aktifkan"
        );

        aksi.add(btnTambah);
        aksi.add(btnDetail);
        aksi.add(btnUbah);
        aksi.add(btnStatus);

        utama.add(pencarian, BorderLayout.NORTH);
        utama.add(scroll, BorderLayout.CENTER);
        utama.add(aksi, BorderLayout.SOUTH);

        add(utama, BorderLayout.CENTER);

        // EVENT

        btnCari.addActionListener(e -> cariAkun());

        txtCari.addActionListener(e -> cariAkun());

        btnRefresh.addActionListener(e -> muatData());

        btnTambah.addActionListener(e -> tambahAkun());

        btnDetail.addActionListener(e -> detailAkun());

        btnUbah.addActionListener(e -> ubahAkun());

        btnStatus.addActionListener(e -> ubahStatusAkun());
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
