package com.klinik.antrian.view.pasien;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.time.LocalDate;
import java.util.concurrent.ExecutionException;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import com.klinik.antrian.api.PasienApi;

public class PasienView extends JPanel {

        // =========================
        // PAGINATION
        // =========================

        private JButton btnSebelumnya;
        private JButton btnBerikutnya;
        private JLabel lblHalaman;

        private int halamanSekarang = 1;
        private final int jumlahPerHalaman = 10;

        private String keywordAktif = "";

    // =========================
    // KOMPONEN TABEL DAN TOMBOL
    // =========================

    private JTable tabelPasien;
    private DefaultTableModel model;
    private JTextField txtCari;

    private JButton btnCari;
    private JButton btnTambah;
    private JButton btnDetail;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnRefresh;

    private final PasienApi api = new PasienApi();


    public PasienView() {

        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        // =========================
        // JUDUL
        // =========================

        JLabel judul = new JLabel("DATA PASIEN");

        judul.setFont(
            new Font("Arial", Font.BOLD, 24)
        );

        judul.setBorder(
            BorderFactory.createEmptyBorder(
                20, 20, 10, 20
            )
        );

        add(judul, BorderLayout.NORTH);

        // =========================
        // PANEL PENCARIAN
        // =========================

        JPanel panelAtas = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        txtCari = new JTextField(25);
        btnCari = new JButton("Cari");

        panelAtas.add(new JLabel("Cari Pasien:"));
        panelAtas.add(txtCari);
        panelAtas.add(btnCari);

        // =========================
        // TABEL PASIEN
        // =========================

        String[] kolom = {
            "ID Pasien",
            "No Rekam Medis",
            "Nama Pasien",
            "Tanggal Lahir",
            "Jenis Kelamin",
            "No Telepon",
            "Alamat"
        };

        model = new DefaultTableModel(kolom, 0) {

            @Override
            public boolean isCellEditable(
                int row,
                int column
            ) {
                return false;
            }
        };

        tabelPasien = new JTable(model);

        tabelPasien.setRowHeight(32);

        tabelPasien.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(
            tabelPasien
        );


        // =========================
        // PANEL PAGINATION
        // =========================

        JPanel panelPagination = new JPanel(
            new FlowLayout(FlowLayout.CENTER)
        );

        btnSebelumnya = new JButton("Sebelumnya");
        btnBerikutnya = new JButton("Berikutnya");

        lblHalaman = new JLabel("Halaman 1");

        panelPagination.add(btnSebelumnya);
        panelPagination.add(lblHalaman);
        panelPagination.add(btnBerikutnya);


        JPanel tengah = new JPanel(
            new BorderLayout()
        );

        tengah.add(
            panelAtas,
            BorderLayout.NORTH
        );

        tengah.add(
            scrollPane,
            BorderLayout.CENTER
        );

        // Tambahkan pagination di bawah tabel
        tengah.add(
            panelPagination,
            BorderLayout.SOUTH
        );

        add(tengah, BorderLayout.CENTER);

        // =========================
        // TOMBOL AKSI
        // =========================

        JPanel panelBawah = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        btnTambah = new JButton("Tambah Pasien");
        btnDetail = new JButton("Detail");
        btnUbah = new JButton("Ubah");
        btnHapus = new JButton("Hapus");
        btnRefresh = new JButton("Refresh");

        panelBawah.add(btnTambah);
        panelBawah.add(btnDetail);
        panelBawah.add(btnUbah);
        panelBawah.add(btnHapus);
        panelBawah.add(btnRefresh);

        add(panelBawah, BorderLayout.SOUTH);

       
        // =========================
        // EVENT TOMBOL
        // =========================

        // Pencarian pasien
        btnCari.addActionListener(e -> {

            muatDataPasien(
                txtCari.getText().trim()
            );

        });

        txtCari.addActionListener(e -> {

            muatDataPasien(
                txtCari.getText().trim()
            );

        });

        // Refresh data pasien
        btnRefresh.addActionListener(e -> {

            txtCari.setText("");

            halamanSekarang = 1;

            muatDataPasien("");

        });

        // Tambah pasien
        btnTambah.addActionListener(e -> {

            tampilkanFormTambah();

        });

        // Detail pasien
        btnDetail.addActionListener(e -> {

            tampilkanDetailPasien();

        });

        // Ubah pasien
        btnUbah.addActionListener(e -> {

            tampilkanFormUbah();

        });

        // Hapus pasien
        btnHapus.addActionListener(e -> {

            tampilkanFormHapus();

        });

        // =========================
        // EVENT PAGINATION
        // =========================

        // Tombol halaman sebelumnya
        btnSebelumnya.addActionListener(e -> {

            if (halamanSekarang > 1) {

                halamanSekarang--;

                muatHalamanPasien();

            }

        });

        // Tombol halaman berikutnya
        btnBerikutnya.addActionListener(e -> {

            halamanSekarang++;

            muatHalamanPasien();

        });

        lblHalaman.setText("Halaman 1");
        btnSebelumnya.setEnabled(false);
        btnBerikutnya.setEnabled(false);

        // =========================
        // AMBIL DATA SAAT HALAMAN DIBUKA
        // =========================

        muatDataPasien("");
    }

// =================================
// MEMUAT DATA PASIEN
// =================================

public void muatDataPasien(String keyword) {
    // Setiap pencarian baru dimulai dari halaman pertama.
    keywordAktif = (keyword == null) ? "" : keyword.trim();
    halamanSekarang = 1;
    muatHalamanPasien();
}

// =================================
// MEMUAT SATU HALAMAN DATA PASIEN
// =================================

private void muatHalamanPasien() {
    final int halamanDiminta = halamanSekarang;
    final String keywordDiminta = keywordAktif;

    btnRefresh.setEnabled(false);
    btnCari.setEnabled(false);
    btnSebelumnya.setEnabled(false);
    btnBerikutnya.setEnabled(false);

    new SwingWorker<JsonObject, Void>() {

        @Override
        protected JsonObject doInBackground() throws Exception {
            // Ambil hanya 10 data untuk halaman yang sedang dibuka.
            return api.getPasien(
                halamanDiminta,
                jumlahPerHalaman,
                keywordDiminta
            );
        }

        @Override
        protected void done() {
            try {
                JsonObject response = get();

                JsonArray data = (response != null && response.has("data")
                    && response.get("data").isJsonArray())
                    ? response.getAsJsonArray("data")
                    : new JsonArray();

                // Jika halaman berikutnya kosong, kembalikan ke halaman
                // sebelumnya dan jangan menghapus data yang sedang tampil.
                if (data.size() == 0 && halamanDiminta > 1) {
                    halamanSekarang = halamanDiminta - 1;
                    lblHalaman.setText("Halaman " + halamanSekarang);
                    btnSebelumnya.setEnabled(halamanSekarang > 1);
                    btnBerikutnya.setEnabled(false);
                    return;
                }

                kosongkanTabel();

                for (JsonElement item : data) {
                    if (item == null || !item.isJsonObject()) {
                        continue;
                    }

                    JsonObject pasien = item.getAsJsonObject();

                    tambahBaris(new Object[] {
                        nilai(pasien, "id_pasien"),
                        nilai(pasien, "no_rekam_medis"),
                        nilai(pasien, "nama_pasien"),
                        nilai(pasien, "tanggal_lahir"),
                        nilai(pasien, "jenis_kelamin"),
                        nilai(pasien, "no_telepon"),
                        nilai(pasien, "alamat")
                    });
                }

                lblHalaman.setText("Halaman " + halamanSekarang);
                btnSebelumnya.setEnabled(halamanSekarang > 1);
                // Jika jumlah data sama dengan batas halaman, izinkan
                // mencoba halaman berikutnya. Jika ternyata kosong,
                // handler di atas akan mengembalikan ke halaman ini.
                btnBerikutnya.setEnabled(data.size() == jumlahPerHalaman);

            } catch (Exception e) {
                halamanSekarang = halamanDiminta;

                JOptionPane.showMessageDialog(
                    PasienView.this,
                    "Gagal memuat data pasien:\n" + pesanError(e),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
                );

                lblHalaman.setText("Halaman " + halamanSekarang);
                btnSebelumnya.setEnabled(halamanSekarang > 1);
            } finally {
                btnRefresh.setEnabled(true);
                btnCari.setEnabled(true);
            }
        }

    }.execute();
}

    // =================================
    // FORM TAMBAH PASIEN
    // =================================

    private void tampilkanFormTambah() {

        JTextField txtNama = new JTextField(20);
        JTextField txtTanggal = new JTextField(20);
        JTextField txtTelepon = new JTextField(20);

        JTextArea txtAlamat = new JTextArea(4, 20);

        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);

        JComboBox<String> cbJenisKelamin =
            new JComboBox<>(
                new String[] {
                    "Pilih Jenis Kelamin",
                    "L",
                    "P"
                }
            );

        JPanel form = new JPanel(
            new GridBagLayout()
        );

        GridBagConstraints gbc =
            new GridBagConstraints();

        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;

        form.add(new JLabel("Nama Pasien"), gbc);

        gbc.gridx = 1;
        form.add(txtNama, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;

        form.add(new JLabel("Tanggal Lahir"), gbc);

        gbc.gridx = 1;
        form.add(txtTanggal, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;

        form.add(new JLabel("Jenis Kelamin"), gbc);

        gbc.gridx = 1;
        form.add(cbJenisKelamin, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;

        form.add(new JLabel("No Telepon"), gbc);

        gbc.gridx = 1;
        form.add(txtTelepon, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;

        gbc.anchor = GridBagConstraints.NORTH;

        form.add(new JLabel("Alamat"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;

        form.add(
            new JScrollPane(txtAlamat),
            gbc
        );

        JLabel keterangan = new JLabel(
            "Tanggal lahir gunakan format YYYY-MM-DD"
        );

        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        form.add(keterangan, gbc);

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            form,
            "Form Tambah Pasien",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }

        // Ambil nilai form

        String nama = txtNama.getText().trim();

        String tanggal = txtTanggal.getText().trim();

        String jenis = cbJenisKelamin
            .getSelectedIndex() == 0
            ? ""
            : cbJenisKelamin.getSelectedItem().toString();

        String telepon = txtTelepon.getText().trim();

        String alamat = txtAlamat.getText().trim();

        // Validasi nama

        if (nama.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Nama pasien wajib diisi!"
            );

            return;
        }

        // Validasi tanggal

        if (!tanggal.isEmpty()) {

            try {

                LocalDate.parse(tanggal);

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                    this,
                    "Format tanggal salah!\n"
                        + "Contoh: 1998-05-20",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }
        }

        // Simpan ke database melalui API

        simpanPasien(
            nama,
            tanggal,
            jenis,
            telepon,
            alamat
        );
    }

    // =================================
    // SIMPAN PASIEN
    // =================================

    private void simpanPasien(
        String nama,
        String tanggal,
        String jenis,
        String telepon,
        String alamat
    ) {

        btnTambah.setEnabled(false);

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground()
                throws Exception {

                return api.tambahPasien(
                    nama,
                    tanggal,
                    jenis,
                    telepon,
                    alamat
                );
            }

            @Override
            protected void done() {

                try {

                    JsonObject response = get();

                    JsonObject data =
                        response.getAsJsonObject("data");

                    JOptionPane.showMessageDialog(
                        PasienView.this,
                        "Pasien berhasil ditambahkan!\n\n"
                            + "ID Pasien: "
                            + data.get("id_pasien").getAsString()
                            + "\nNo Rekam Medis: "
                            + data.get("no_rekam_medis").getAsString(),
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    txtCari.setText("");

                    muatDataPasien("");

                } catch (Exception e) {

                    JOptionPane.showMessageDialog(
                        PasienView.this,
                        "Gagal menyimpan pasien:\n"
                            + pesanError(e),
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE
                    );

                    btnSebelumnya.setEnabled(halamanSekarang > 1);
                    btnBerikutnya.setEnabled(model.getRowCount() == jumlahPerHalaman);

                } finally {

                    btnTambah.setEnabled(true);
                }
            }

        }.execute();
    }

    // =================================
    // DETAIL PASIEN (HANYA DAPAT DILIHAT)
    // =================================

    private void tampilkanDetailPasien() {

        int selectedRow = tabelPasien.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Silakan pilih pasien yang ingin dilihat detailnya terlebih dahulu!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = tabelPasien.convertRowIndexToModel(selectedRow);

        String[] label = {
            "ID Pasien",
            "No Rekam Medis",
            "Nama Pasien",
            "Tanggal Lahir",
            "Jenis Kelamin",
            "No Telepon",
            "Alamat"
        };

        String[] nilai = new String[7];
        for (int i = 0; i < nilai.length; i++) {
            Object value = model.getValueAt(modelRow, i);
            nilai[i] = value == null ? "" : value.toString();
        }

        JPanel panelDetail = new JPanel(new GridBagLayout());
        panelDetail.setBorder(
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        for (int i = 0; i < 6; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0;
            panelDetail.add(new JLabel(label[i] + " :"), gbc);

            JTextField txtNilai = new JTextField(nilai[i], 22);
            txtNilai.setEditable(false);
            txtNilai.setFocusable(false);

            gbc.gridx = 1;
            gbc.weightx = 1;
            panelDetail.add(txtNilai, gbc);
        }

        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        panelDetail.add(new JLabel(label[6] + " :"), gbc);

        JTextArea txtAlamat = new JTextArea(nilai[6], 3, 22);
        txtAlamat.setEditable(false);
        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);
        txtAlamat.setFocusable(false);

        gbc.gridx = 1;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.BOTH;
        panelDetail.add(new JScrollPane(txtAlamat), gbc);

        JOptionPane.showMessageDialog(
            this,
            panelDetail,
            "Detail Data Pasien",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // =================================
    // FORM UBAH PASIEN
    // =================================

    private void tampilkanFormUbah() {

        // Periksa apakah pasien sudah dipilih

        int selectedRow = tabelPasien.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Silakan pilih pasien yang ingin diubah terlebih dahulu!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Mendapatkan baris model yang dipilih
        // Tetap benar jika tabel menggunakan sorting

        int modelRow = tabelPasien.convertRowIndexToModel(
            selectedRow
        );

        // Mengambil ID pasien

        int idPasien;

        try {

            idPasien = Integer.parseInt(
                model.getValueAt(modelRow, 0).toString()
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "ID pasien tidak valid!",
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // Mengambil data pasien dari tabel

        String noRekamMedis =
            model.getValueAt(modelRow, 1).toString();

        String namaLama =
            model.getValueAt(modelRow, 2).toString();

        String tanggalLama =
            model.getValueAt(modelRow, 3).toString();

        String jenisLama =
            model.getValueAt(modelRow, 4).toString();

        String teleponLama =
            model.getValueAt(modelRow, 5).toString();

        String alamatLama =
            model.getValueAt(modelRow, 6).toString();

        // =========================
        // KOMPONEN FORM EDIT
        // =========================

        JTextField txtNama = new JTextField(
            namaLama,
            20
        );

        JTextField txtTanggal = new JTextField(
            tanggalLama,
            20
        );

        JTextField txtTelepon = new JTextField(
            teleponLama,
            20
        );

        JTextArea txtAlamat = new JTextArea(
            alamatLama,
            4,
            20
        );

        txtAlamat.setLineWrap(true);
        txtAlamat.setWrapStyleWord(true);

        JComboBox<String> cbJenisKelamin =
            new JComboBox<>(
                new String[] {
                    "Pilih Jenis Kelamin",
                    "L",
                    "P"
                }
            );

        if ("L".equals(jenisLama)) {

            cbJenisKelamin.setSelectedItem("L");

        } else if ("P".equals(jenisLama)) {

            cbJenisKelamin.setSelectedItem("P");

        } else {

            cbJenisKelamin.setSelectedIndex(0);
        }

        // =========================
        // PANEL FORM EDIT
        // =========================

        JPanel form = new JPanel(
            new GridBagLayout()
        );

        GridBagConstraints gbc =
            new GridBagConstraints();

        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;

        form.add(new JLabel("ID Pasien"), gbc);

        gbc.gridx = 1;

        JTextField txtId = new JTextField(
            String.valueOf(idPasien),
            20
        );

        txtId.setEditable(false);

        form.add(txtId, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;

        form.add(new JLabel("No Rekam Medis"), gbc);

        gbc.gridx = 1;

        JTextField txtRM = new JTextField(
            noRekamMedis,
            20
        );

        txtRM.setEditable(false);

        form.add(txtRM, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;

        form.add(new JLabel("Nama Pasien"), gbc);

        gbc.gridx = 1;

        form.add(txtNama, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;

        form.add(new JLabel("Tanggal Lahir"), gbc);

        gbc.gridx = 1;

        form.add(txtTanggal, gbc);

        gbc.gridx = 0;
        gbc.gridy = 4;

        form.add(new JLabel("Jenis Kelamin"), gbc);

        gbc.gridx = 1;

        form.add(cbJenisKelamin, gbc);

        gbc.gridx = 0;
        gbc.gridy = 5;

        form.add(new JLabel("No Telepon"), gbc);

        gbc.gridx = 1;

        form.add(txtTelepon, gbc);

        gbc.gridx = 0;
        gbc.gridy = 6;

        gbc.anchor = GridBagConstraints.NORTH;

        form.add(new JLabel("Alamat"), gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.BOTH;

        form.add(
            new JScrollPane(txtAlamat),
            gbc
        );

        JLabel keterangan = new JLabel(
            "Tanggal lahir gunakan format YYYY-MM-DD"
        );

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        form.add(keterangan, gbc);

        // =========================
        // TAMPILKAN FORM EDIT
        // =========================

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            form,
            "Form Ubah Data Pasien",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }

        // =========================
        // AMBIL DATA BARU
        // =========================

        String nama = txtNama.getText().trim();

        String tanggal = txtTanggal.getText().trim();

        String jenis = cbJenisKelamin
            .getSelectedIndex() == 0
            ? ""
            : cbJenisKelamin.getSelectedItem().toString();

        String telepon = txtTelepon.getText().trim();

        String alamat = txtAlamat.getText().trim();

        // =========================
        // VALIDASI DATA
        // =========================

        if (nama.isEmpty()) {

            JOptionPane.showMessageDialog(
                this,
                "Nama pasien wajib diisi!",
                "Validasi",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (nama.length() > 100) {

            JOptionPane.showMessageDialog(
                this,
                "Nama pasien maksimal 100 karakter!",
                "Validasi",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Validasi tanggal lahir

        if (!tanggal.isEmpty()) {

            try {

                LocalDate.parse(tanggal);

            } catch (Exception e) {

                JOptionPane.showMessageDialog(
                    this,
                    "Format tanggal lahir tidak valid!\n"
                        + "Gunakan format YYYY-MM-DD.\n"
                        + "Contoh: 1998-05-20",
                    "Validasi",
                    JOptionPane.WARNING_MESSAGE
                );

                return;
            }
        }

        // Validasi jenis kelamin

        if (!jenis.isEmpty()
            && !jenis.equals("L")
            && !jenis.equals("P")) {

            JOptionPane.showMessageDialog(
                this,
                "Jenis kelamin harus L atau P!",
                "Validasi",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Validasi nomor telepon

        if (telepon.length() > 20) {

            JOptionPane.showMessageDialog(
                this,
                "Nomor telepon maksimal 20 karakter!",
                "Validasi",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // =========================
        // KONFIRMASI PERUBAHAN
        // =========================

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Apakah kamu yakin ingin menyimpan perubahan data pasien?\n\n"
                + "ID Pasien: " + idPasien
                + "\nNama: " + nama,
            "Konfirmasi Ubah Pasien",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        // =========================
        // KIRIM UPDATE KE API
        // =========================

        ubahDataPasien(
            idPasien,
            nama,
            tanggal,
            jenis,
            telepon,
            alamat
        );
    }

    // =================================
    // PROSES UPDATE DATA PASIEN
    // =================================

    private void ubahDataPasien(
        int idPasien,
        String nama,
        String tanggal,
        String jenis,
        String telepon,
        String alamat
    ) {

        btnUbah.setEnabled(false);
        btnTambah.setEnabled(false);
        btnHapus.setEnabled(false);
        btnRefresh.setEnabled(false);
        btnCari.setEnabled(false);

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground()
                throws Exception {

                return api.ubahPasien(
                    idPasien,
                    nama,
                    tanggal,
                    jenis,
                    telepon,
                    alamat
                );
            }

            @Override
            protected void done() {

                try {

                    JsonObject response = get();

                    JOptionPane.showMessageDialog(
                        PasienView.this,
                        "Data pasien berhasil diubah!\n\n"
                            + "ID Pasien: " + idPasien
                            + "\nNama Pasien: " + nama,
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    // Muat ulang data tabel
                    // Agar perubahan langsung terlihat

                    muatDataPasien(
                        txtCari.getText().trim()
                    );

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    JOptionPane.showMessageDialog(
                        PasienView.this,
                        "Proses perubahan data terhenti.",
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE
                    );

                } catch (ExecutionException e) {

                    JOptionPane.showMessageDialog(
                        PasienView.this,
                        "Gagal mengubah data pasien:\n"
                            + pesanError(e),
                        "Kesalahan API",
                        JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    btnUbah.setEnabled(true);
                    btnTambah.setEnabled(true);
                    btnHapus.setEnabled(true);
                    btnRefresh.setEnabled(true);
                    btnCari.setEnabled(true);
                }
            }

        }.execute();
    }

    // =================================
    // FORM HAPUS PASIEN
    // =================================

    private void tampilkanFormHapus() {

        // Pastikan pengguna memilih satu pasien.
        int selectedRow = tabelPasien.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Silakan pilih pasien yang ingin dihapus terlebih dahulu!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        // Konversi indeks jika tabel menggunakan sorting.
        int modelRow = tabelPasien.convertRowIndexToModel(selectedRow);

        int idPasien;
        String namaPasien;

        try {

            idPasien = Integer.parseInt(
                model.getValueAt(modelRow, 0).toString()
            );

            namaPasien = model.getValueAt(modelRow, 2).toString();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Data pasien yang dipilih tidak valid!",
                "Kesalahan",
                JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        // Minta konfirmasi sebelum menghapus data.
        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Apakah kamu yakin ingin menghapus data pasien ini?\n\n"
                + "ID Pasien: " + idPasien
                + "\nNama Pasien: " + namaPasien
                + "\n\nData yang dihapus tidak dapat dikembalikan.",
            "Konfirmasi Hapus Pasien",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        hapusDataPasien(idPasien);
    }

    // =================================
    // PROSES HAPUS DATA PASIEN
    // =================================

    private void hapusDataPasien(int idPasien) {

        btnTambah.setEnabled(false);
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
        btnRefresh.setEnabled(false);
        btnCari.setEnabled(false);
        btnSebelumnya.setEnabled(false);
        btnBerikutnya.setEnabled(false);

        final int jumlahBarisSebelumHapus = model.getRowCount();

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground() throws Exception {
                return api.hapusPasien(idPasien);
            }

            @Override
            protected void done() {

                try {

                    get();

                    JOptionPane.showMessageDialog(
                        PasienView.this,
                        "Data pasien berhasil dihapus!\n\n"
                            + "ID Pasien: " + idPasien,
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    // Jika semua data pada halaman terakhir terhapus,
                    // pindah ke halaman sebelumnya agar tidak kosong.
                    if (jumlahBarisSebelumHapus == 1 && halamanSekarang > 1) {
                        halamanSekarang--;
                    }

                    // Muat ulang halaman dengan kata kunci yang aktif.
                    muatHalamanPasien();

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    JOptionPane.showMessageDialog(
                        PasienView.this,
                        "Proses penghapusan data terhenti.",
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE
                    );

                    btnSebelumnya.setEnabled(halamanSekarang > 1);
                    btnBerikutnya.setEnabled(model.getRowCount() == jumlahPerHalaman);

                } catch (ExecutionException e) {

                    JOptionPane.showMessageDialog(
                        PasienView.this,
                        "Gagal menghapus data pasien:\n"
                            + pesanError(e),
                        "Kesalahan API",
                        JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    btnTambah.setEnabled(true);
                    btnUbah.setEnabled(true);
                    btnHapus.setEnabled(true);
                    btnRefresh.setEnabled(true);
                    btnCari.setEnabled(true);
                }
            }

        }.execute();
    }

    // =================================
    // FUNGSI BANTU
    // =================================

    private String nilai(
        JsonObject json,
        String key
    ) {

        if (!json.has(key) ||
            json.get(key).isJsonNull()) {

            return "";
        }

        return json.get(key).getAsString();
    }

    // Mengambil pesan kesalahan

    private String pesanError(Exception e) {

        Throwable penyebab = e;

        while (penyebab.getCause() != null) {
            penyebab = penyebab.getCause();
        }

        return penyebab.getMessage() != null
            ? penyebab.getMessage()
            : e.getMessage();
    }

    // =================================
    // GETTER UNTUK KOMPONEN
    // =================================

    public JTable getTabelPasien() {
        return tabelPasien;
    }

    public DefaultTableModel getModel() {
        return model;
    }

    public String getKeyword() {
        return txtCari.getText().trim();
    }

    public JButton getBtnCari() {
        return btnCari;
    }

    public JButton getBtnTambah() {
        return btnTambah;
    }

    public JButton getBtnUbah() {
        return btnUbah;
    }

    public JButton getBtnHapus() {
        return btnHapus;
    }

    public JButton getBtnRefresh() {
        return btnRefresh;
    }

    // =================================
    // MENGOSONGKAN TABEL
    // =================================

    public void kosongkanTabel() {
        model.setRowCount(0);
    }

    // =================================
    // MENAMBAHKAN BARIS TABEL
    // =================================

    public void tambahBaris(Object[] data) {
        model.addRow(data);
    }
}
