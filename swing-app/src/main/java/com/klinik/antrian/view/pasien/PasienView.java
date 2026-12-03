
package com.klinik.antrian.view.pasien;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.time.LocalDate;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import com.klinik.antrian.api.PasienApi;

public class PasienView extends JPanel {

    private JTable tabelPasien;
    private DefaultTableModel model;
    private JTextField txtCari;

    private JButton btnCari;
    private JButton btnTambah;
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

        add(tengah, BorderLayout.CENTER);

        // =========================
        // TOMBOL AKSI
        // =========================

        JPanel panelBawah = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        btnTambah = new JButton("Tambah Pasien");
        btnUbah = new JButton("Ubah");
        btnHapus = new JButton("Hapus");
        btnRefresh = new JButton("Refresh");

        panelBawah.add(btnTambah);
        panelBawah.add(btnUbah);
        panelBawah.add(btnHapus);
        panelBawah.add(btnRefresh);

        add(panelBawah, BorderLayout.SOUTH);

        // =========================
        // EVENT TOMBOL
        // =========================

        btnCari.addActionListener(e -> {
            muatDataPasien(txtCari.getText().trim());
        });

        txtCari.addActionListener(e -> {
            muatDataPasien(txtCari.getText().trim());
        });

        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            muatDataPasien("");
        });

        btnTambah.addActionListener(e -> {
            tampilkanFormTambah();
        });

        // Fitur ubah dan hapus akan dibuat terpisah.
        btnUbah.addActionListener(e -> {
            JOptionPane.showMessageDialog(
                this,
                "Fitur Ubah Pasien belum dibuat."
            );
        });

        btnHapus.addActionListener(e -> {
            JOptionPane.showMessageDialog(
                this,
                "Fitur Hapus Pasien belum dibuat."
            );
        });

        // Ambil data saat halaman dibuka
        muatDataPasien("");
    }

    // =================================
    // MEMUAT DATA PASIEN
    // =================================

    public void muatDataPasien(String keyword) {

        btnRefresh.setEnabled(false);
        btnCari.setEnabled(false);

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground()
                throws Exception {

                return api.getPasien(
                    1,
                    50,
                    keyword
                );
            }

            @Override
            protected void done() {

                try {

                    JsonObject response = get();

                    kosongkanTabel();

                    JsonArray data = response
                        .getAsJsonArray("data");

                    for (JsonElement item : data) {

                        JsonObject pasien =
                            item.getAsJsonObject();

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

                } catch (Exception e) {

                    JOptionPane.showMessageDialog(
                        PasienView.this,
                        "Gagal memuat data pasien:\n"
                            + e.getMessage(),
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE
                    );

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
                            + e.getMessage(),
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    btnTambah.setEnabled(true);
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

    public void kosongkanTabel() {
        model.setRowCount(0);
    }

    public void tambahBaris(Object[] data) {
        model.addRow(data);
    }
}
