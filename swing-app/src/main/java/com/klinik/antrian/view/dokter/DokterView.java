package com.klinik.antrian.view.dokter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.util.concurrent.ExecutionException;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import com.klinik.antrian.api.DokterApi;

public class DokterView extends JPanel {

    // =========================
    // KOMPONEN TABEL
    // =========================

    private JTable tabelDokter;
    private DefaultTableModel model;

    private JTextField txtCari;

    private JButton btnCari;
    private JButton btnTambah;
    private JButton btnDetail;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnRefresh;

    private JButton btnSebelumnya;
    private JButton btnBerikutnya;

    private JLabel lblHalaman;

    // =========================
    // PAGINATION
    // =========================

    private int halamanSekarang = 1;
    private final int jumlahPerHalaman = 10;

    private String keywordAktif = "";

    // =========================
    // API
    // =========================

    private final DokterApi api = new DokterApi();

    // =========================
    // CONSTRUCTOR
    // =========================

    public DokterView() {

        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        JLabel judul = new JLabel("DATA DOKTER");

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

        panelAtas.add(new JLabel("Cari Dokter:"));
        panelAtas.add(txtCari);
        panelAtas.add(btnCari);

        // =========================
        // TABEL DOKTER
        // =========================

        String[] kolom = {
            "ID Dokter",
            "ID Pengguna",
            "Nama Dokter",
            "No SIP",
            "Spesialisasi",
            "Status"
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

        tabelDokter = new JTable(model);

        tabelDokter.setRowHeight(32);

        tabelDokter.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(
            tabelDokter
        );

        // =========================
        // PAGINATION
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

        btnTambah = new JButton("Tambah Dokter");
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

        btnCari.addActionListener(e ->
            muatDataDokter(txtCari.getText().trim())
        );

        txtCari.addActionListener(e ->
            muatDataDokter(txtCari.getText().trim())
        );

        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            muatDataDokter("");
        });

        btnTambah.addActionListener(e ->
            tampilkanFormTambah()
        );

        btnDetail.addActionListener(e ->
            tampilkanDetailDokter()
        );

        btnUbah.addActionListener(e ->
            tampilkanFormUbah()
        );

        btnHapus.addActionListener(e ->
            tampilkanFormHapus()
        );

        btnSebelumnya.addActionListener(e -> {

            if (halamanSekarang > 1) {
                halamanSekarang--;
                muatHalamanDokter();
            }
        });

        btnBerikutnya.addActionListener(e -> {
            halamanSekarang++;
            muatHalamanDokter();
        });

        btnSebelumnya.setEnabled(false);
        btnBerikutnya.setEnabled(false);

        // =========================
        // MUAT DATA AWAL
        // =========================

        muatDataDokter("");
    }

    // =========================
    // MEMUAT DATA DOKTER
    // =========================

    public void muatDataDokter(String keyword) {

        keywordAktif = keyword == null
            ? ""
            : keyword.trim();

        halamanSekarang = 1;

        muatHalamanDokter();
    }

    private void muatHalamanDokter() {

        final int halaman = halamanSekarang;
        final String keyword = keywordAktif;

        setTombolAktif(false);

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground()
                throws Exception {

                return api.getDokter(
                    halaman,
                    jumlahPerHalaman,
                    keyword
                );
            }

            @Override
            protected void done() {

                try {

                    JsonObject response = get();

                    JsonArray data =
                        response.has("data")
                        && response.get("data").isJsonArray()
                        ? response.getAsJsonArray("data")
                        : new JsonArray();

                    if (data.size() == 0 && halaman > 1) {

                        halamanSekarang = halaman - 1;

                        lblHalaman.setText(
                            "Halaman " + halamanSekarang
                        );

                        btnSebelumnya.setEnabled(
                            halamanSekarang > 1
                        );

                        btnBerikutnya.setEnabled(false);

                        return;
                    }

                    model.setRowCount(0);

                    for (JsonElement item : data) {

                        if (
                            item == null ||
                            !item.isJsonObject()
                        ) {
                            continue;
                        }

                        JsonObject dokter =
                            item.getAsJsonObject();

                        tambahBaris(new Object[] {

                            nilai(dokter, "id_dokter"),
                            nilai(dokter, "id_pengguna"),
                            nilai(dokter, "nama_dokter"),
                            nilai(dokter, "no_sip"),
                            nilai(dokter, "spesialisasi"),

                            "1".equals(
                                nilai(dokter, "aktif")
                            ) ? "Aktif" : "Nonaktif"

                        });
                    }

                    lblHalaman.setText(
                        "Halaman " + halamanSekarang
                    );

                    btnSebelumnya.setEnabled(
                        halamanSekarang > 1
                    );

                    btnBerikutnya.setEnabled(
                        data.size() == jumlahPerHalaman
                    );

                } catch (Exception e) {

                    halamanSekarang = halaman;

                    JOptionPane.showMessageDialog(
                        DokterView.this,
                        "Gagal memuat data dokter:\n"
                            + pesanError(e),
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    setTombolAktif(true);
                }
            }

        }.execute();
    }

    // =========================
    // FORM TAMBAH DOKTER
    // =========================

    private void tampilkanFormTambah() {

        JTextField txtIdPengguna = new JTextField(20);
        JTextField txtNama = new JTextField(20);
        JTextField txtSip = new JTextField(20);
        JTextField txtSpesialisasi = new JTextField(20);

        JComboBox<String> cbAktif =
            new JComboBox<>(
                new String[] {
                    "Aktif",
                    "Nonaktif"
                }
            );

        JPanel form = buatForm(
            txtIdPengguna,
            txtNama,
            txtSip,
            txtSpesialisasi,
            cbAktif
        );

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            form,
            "Tambah Data Dokter",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }

        Integer idPengguna;

        try {

            idPengguna = parseIdPengguna(
                txtIdPengguna.getText()
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Validasi",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String nama = txtNama.getText().trim();
        String sip = txtSip.getText().trim();
        String spesialisasi =
            txtSpesialisasi.getText().trim();

        int aktif =
            cbAktif.getSelectedIndex() == 0 ? 1 : 0;

        if (
            nama.isEmpty() ||
            sip.isEmpty() ||
            spesialisasi.isEmpty()
        ) {

            JOptionPane.showMessageDialog(
                this,
                "Nama, No SIP, dan spesialisasi wajib diisi!",
                "Validasi",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        prosesTambah(
            idPengguna,
            nama,
            sip,
            spesialisasi,
            aktif
        );
    }

    // =========================
    // PROSES TAMBAH DOKTER
    // =========================

    private void prosesTambah(
        Integer idPengguna,
        String nama,
        String sip,
        String spesialisasi,
        int aktif
    ) {

        setTombolAktif(false);

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground()
                throws Exception {

                return api.tambahDokter(
                    idPengguna,
                    nama,
                    sip,
                    spesialisasi,
                    aktif
                );
            }

            @Override
            protected void done() {

                try {

                    get();

                    JOptionPane.showMessageDialog(
                        DokterView.this,
                        "Data dokter berhasil ditambahkan!",
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    muatDataDokter("");

                } catch (Exception e) {

                    JOptionPane.showMessageDialog(
                        DokterView.this,
                        "Gagal menambahkan dokter:\n"
                            + pesanError(e),
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    setTombolAktif(true);
                }
            }

        }.execute();
    }

    // =========================
    // DETAIL DOKTER
    // =========================

    private void tampilkanDetailDokter() {

        int baris = tabelDokter.getSelectedRow();

        if (baris == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Silakan pilih dokter terlebih dahulu!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int row =
            tabelDokter.convertRowIndexToModel(baris);

        StringBuilder detail = new StringBuilder();

        String[] label = {
            "ID Dokter",
            "ID Pengguna",
            "Nama Dokter",
            "No SIP",
            "Spesialisasi",
            "Status"
        };

        for (int i = 0; i < label.length; i++) {

            detail.append(label[i])
                .append(" : ")
                .append(model.getValueAt(row, i))
                .append("\n");
        }

        JOptionPane.showMessageDialog(
            this,
            detail.toString(),
            "Detail Data Dokter",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // =========================
    // FORM UBAH DOKTER
    // =========================

    private void tampilkanFormUbah() {

        int baris = tabelDokter.getSelectedRow();

        if (baris == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Silakan pilih dokter yang ingin diubah!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int row =
            tabelDokter.convertRowIndexToModel(baris);

        int id;

        try {

            id = Integer.parseInt(
                model.getValueAt(row, 0).toString()
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "ID dokter tidak valid!"
            );

            return;
        }

        String idPenggunaLama =
            model.getValueAt(row, 1).toString();

        String namaLama =
            model.getValueAt(row, 2).toString();

        String sipLama =
            model.getValueAt(row, 3).toString();

        String spesialisasiLama =
            model.getValueAt(row, 4).toString();

        String statusLama =
            model.getValueAt(row, 5).toString();

        JTextField txtIdPengguna =
            new JTextField(idPenggunaLama, 20);

        JTextField txtNama =
            new JTextField(namaLama, 20);

        JTextField txtSip =
            new JTextField(sipLama, 20);

        JTextField txtSpesialisasi =
            new JTextField(spesialisasiLama, 20);

        JComboBox<String> cbAktif =
            new JComboBox<>(
                new String[] {
                    "Aktif",
                    "Nonaktif"
                }
            );

        cbAktif.setSelectedIndex(
            "Aktif".equals(statusLama) ? 0 : 1
        );

        JPanel form = buatForm(
            txtIdPengguna,
            txtNama,
            txtSip,
            txtSpesialisasi,
            cbAktif
        );

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            form,
            "Ubah Data Dokter",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (pilihan != JOptionPane.OK_OPTION) {
            return;
        }

        Integer idPengguna;

        try {

            idPengguna = parseIdPengguna(
                txtIdPengguna.getText()
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Validasi",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String nama = txtNama.getText().trim();
        String sip = txtSip.getText().trim();

        String spesialisasi =
            txtSpesialisasi.getText().trim();

        int aktif =
            cbAktif.getSelectedIndex() == 0 ? 1 : 0;

        if (
            nama.isEmpty() ||
            sip.isEmpty() ||
            spesialisasi.isEmpty()
        ) {

            JOptionPane.showMessageDialog(
                this,
                "Nama, No SIP, dan spesialisasi wajib diisi!",
                "Validasi",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin mengubah data dokter?\n\n"
                + "ID Dokter: " + id
                + "\nNama: " + nama,
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        prosesUbah(
            id,
            idPengguna,
            nama,
            sip,
            spesialisasi,
            aktif
        );
    }

    // =========================
    // PROSES UBAH DOKTER
    // =========================

    private void prosesUbah(
        int id,
        Integer idPengguna,
        String nama,
        String sip,
        String spesialisasi,
        int aktif
    ) {

        setTombolAktif(false);

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground()
                throws Exception {

                return api.ubahDokter(
                    id,
                    idPengguna,
                    nama,
                    sip,
                    spesialisasi,
                    aktif
                );
            }

            @Override
            protected void done() {

                try {

                    get();

                    JOptionPane.showMessageDialog(
                        DokterView.this,
                        "Data dokter berhasil diubah!",
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    muatDataDokter(keywordAktif);

                } catch (Exception e) {

                    JOptionPane.showMessageDialog(
                        DokterView.this,
                        "Gagal mengubah dokter:\n"
                            + pesanError(e),
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    setTombolAktif(true);
                }
            }

        }.execute();
    }

    // =========================
    // HAPUS DOKTER
    // =========================

    private void tampilkanFormHapus() {

        int baris = tabelDokter.getSelectedRow();

        if (baris == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Silakan pilih dokter yang ingin dihapus!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int row =
            tabelDokter.convertRowIndexToModel(baris);

        int id = Integer.parseInt(
            model.getValueAt(row, 0).toString()
        );

        String nama =
            model.getValueAt(row, 2).toString();

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus dokter ini?\n\n"
                + "ID Dokter: " + id
                + "\nNama Dokter: " + nama,
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        prosesHapus(id);
    }

    // =========================
    // PROSES HAPUS DOKTER
    // =========================

    private void prosesHapus(int id) {

        setTombolAktif(false);

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground()
                throws Exception {

                return api.hapusDokter(id);
            }

            @Override
            protected void done() {

                try {

                    get();

                    JOptionPane.showMessageDialog(
                        DokterView.this,
                        "Data dokter berhasil dihapus!",
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                    );

                    muatDataDokter(keywordAktif);

                } catch (Exception e) {

                    JOptionPane.showMessageDialog(
                        DokterView.this,
                        "Gagal menghapus dokter:\n"
                            + pesanError(e),
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE
                    );

                } finally {

                    setTombolAktif(true);
                }
            }

        }.execute();
    }

    // =========================
    // MEMBUAT FORM
    // =========================

    private JPanel buatForm(
        JTextField txtIdPengguna,
        JTextField txtNama,
        JTextField txtSip,
        JTextField txtSpesialisasi,
        JComboBox<String> cbAktif
    ) {

        JPanel form = new JPanel(
            new GridBagLayout()
        );

        GridBagConstraints gbc =
            new GridBagConstraints();

        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        String[] label = {
            "ID Pengguna (opsional)",
            "Nama Dokter",
            "No SIP",
            "Spesialisasi",
            "Status"
        };

        Component[] komponen = {
            txtIdPengguna,
            txtNama,
            txtSip,
            txtSpesialisasi,
            cbAktif
        };

        for (int i = 0; i < label.length; i++) {

            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0;

            form.add(
                new JLabel(label[i]),
                gbc
            );

            gbc.gridx = 1;
            gbc.weightx = 1;

            form.add(
                komponen[i],
                gbc
            );
        }

        return form;
    }

    // =========================
    // PARSE ID PENGGUNA
    // =========================

    private Integer parseIdPengguna(String teks) {

        if (teks == null || teks.trim().isEmpty()) {
            return null;
        }

        try {

            int id = Integer.parseInt(teks.trim());

            if (id <= 0) {
                throw new IllegalArgumentException(
                    "ID Pengguna harus lebih dari 0."
                );
            }

            return id;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                "ID Pengguna harus berupa angka."
            );
        }
    }

    // =========================
    // FUNGSI BANTU
    // =========================

    private String nilai(
        JsonObject json,
        String key
    ) {

        if (
            !json.has(key) ||
            json.get(key).isJsonNull()
        ) {
            return "";
        }

        return json.get(key).getAsString();
    }

    private String pesanError(Exception e) {

        Throwable penyebab = e;

        while (penyebab.getCause() != null) {
            penyebab = penyebab.getCause();
        }

        return penyebab.getMessage() != null
            ? penyebab.getMessage()
            : e.getMessage();
    }

    private void setTombolAktif(boolean aktif) {

        btnCari.setEnabled(aktif);
        btnTambah.setEnabled(aktif);
        btnDetail.setEnabled(aktif);
        btnUbah.setEnabled(aktif);
        btnHapus.setEnabled(aktif);
        btnRefresh.setEnabled(aktif);

        if (aktif) {

            btnSebelumnya.setEnabled(
                halamanSekarang > 1
            );
        } else {

            btnSebelumnya.setEnabled(false);
            btnBerikutnya.setEnabled(false);
        }
    }

    // =========================
    // GETTER
    // =========================

    public JTable getTabelDokter() {
        return tabelDokter;
    }

    public DefaultTableModel getModel() {
        return model;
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

    // =========================
    // TABEL
    // =========================

    public void kosongkanTabel() {
        model.setRowCount(0);
    }

    public void tambahBaris(Object[] data) {
        model.addRow(data);
    }


    // =========================
    // AKSI UNTUK CONTROLLER
    // =========================

    public void aksiCari() {
        muatDataDokter(txtCari.getText().trim());
    }

    public void aksiRefresh() {
        txtCari.setText("");
        muatDataDokter("");
    }

    public void aksiTambah() {
        tampilkanFormTambah();
    }

    public void aksiDetail() {
        tampilkanDetailDokter();
    }

    public void aksiUbah() {
        tampilkanFormUbah();
    }

    public void aksiHapus() {
        tampilkanFormHapus();
    }

    public void aksiSebelumnya() {
        if (halamanSekarang > 1) {
            halamanSekarang--;
            muatHalamanDokter();
        }
    }

    public void aksiBerikutnya() {
        halamanSekarang++;
        muatHalamanDokter();
    }

    // =========================
    // GETTER KOMPONEN
    // =========================

    public JTextField getTxtCari() {
        return txtCari;
    }

    public JButton getBtnCari() {
        return btnCari;
    }

    public JButton getBtnDetail() {
        return btnDetail;
    }

    public JButton getBtnSebelumnya() {
        return btnSebelumnya;
    }

    public JButton getBtnBerikutnya() {
        return btnBerikutnya;
    }

    // =================================
    // PENGATURAN HAK AKSES DOKTER
    // =================================

    public void aturHakAkses(boolean bolehKelola) {

        // Tombol khusus Admin
        btnTambah.setVisible(bolehKelola);
        btnUbah.setVisible(bolehKelola);
        btnHapus.setVisible(bolehKelola);

        // Tombol yang boleh digunakan Petugas
        btnDetail.setVisible(true);
        btnCari.setVisible(true);
        btnRefresh.setVisible(true);
        btnSebelumnya.setVisible(true);
        btnBerikutnya.setVisible(true);

        revalidate();
        repaint();
    }


}
