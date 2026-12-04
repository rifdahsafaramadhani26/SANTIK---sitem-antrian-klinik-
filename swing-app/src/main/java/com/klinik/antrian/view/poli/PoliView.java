package com.klinik.antrian.view.poli;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import com.klinik.antrian.api.PoliApi;

public class PoliView extends JPanel {

    private JTable tabelPoli;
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

    private int halamanSekarang = 1;
    private final int jumlahPerHalaman = 10;
    private String keywordAktif = "";

    private final PoliApi api = new PoliApi();

    public PoliView() {

        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        JLabel judul = new JLabel("DATA POLI");
        judul.setFont(new Font("Arial", Font.BOLD, 24));
        judul.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 10, 20)
        );

        add(judul, BorderLayout.NORTH);

        // PENCARIAN
        JPanel panelAtas = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        txtCari = new JTextField(25);
        btnCari = new JButton("Cari");

        panelAtas.add(new JLabel("Cari Poli:"));
        panelAtas.add(txtCari);
        panelAtas.add(btnCari);

        // TABEL
        String[] kolom = {
            "ID Poli",
            "Kode Poli",
            "Nama Poli",
            "Keterangan",
            "Status"
        };

        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelPoli = new JTable(model);
        tabelPoli.setRowHeight(32);
        tabelPoli.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(tabelPoli);

        // PAGINATION
        JPanel panelPagination = new JPanel(
            new FlowLayout(FlowLayout.CENTER)
        );

        btnSebelumnya = new JButton("Sebelumnya");
        btnBerikutnya = new JButton("Berikutnya");
        lblHalaman = new JLabel("Halaman 1");

        panelPagination.add(btnSebelumnya);
        panelPagination.add(lblHalaman);
        panelPagination.add(btnBerikutnya);

        JPanel tengah = new JPanel(new BorderLayout());

        tengah.add(panelAtas, BorderLayout.NORTH);
        tengah.add(scrollPane, BorderLayout.CENTER);
        tengah.add(panelPagination, BorderLayout.SOUTH);

        add(tengah, BorderLayout.CENTER);

        // TOMBOL AKSI
        JPanel panelBawah = new JPanel(
            new FlowLayout(FlowLayout.RIGHT)
        );

        btnTambah = new JButton("Tambah Poli");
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

        // EVENT TOMBOL

        btnSebelumnya.setEnabled(false);
        btnBerikutnya.setEnabled(false);

        muatDataPoli("");
    }

    // =================================
    // MEMUAT DATA POLI
    // =================================

    public void muatDataPoli(String keyword) {

        keywordAktif = keyword == null ? "" : keyword.trim();
        halamanSekarang = 1;

        muatHalamanPoli();
    }

    private void muatHalamanPoli() {

        final int halaman = halamanSekarang;
        final String keyword = keywordAktif;

        setTombolAktif(false);

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground() {
                return api.getPoli(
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
                        muatHalamanPoli();
                        return;
                    }

                    model.setRowCount(0);

                    for (JsonElement item : data) {

                        if (item == null || !item.isJsonObject()) {
                            continue;
                        }

                        JsonObject poli = item.getAsJsonObject();

                        model.addRow(new Object[] {
                            nilai(poli, "id_poli"),
                            nilai(poli, "kode_poli"),
                            nilai(poli, "nama_poli"),
                            nilai(poli, "keterangan"),
                            "1".equals(nilai(poli, "aktif"))
                                ? "Aktif" : "Nonaktif"
                        });
                    }

                    lblHalaman.setText(
                        "Halaman " + halamanSekarang
                    );

                    btnSebelumnya.setEnabled(halamanSekarang > 1);
                    btnBerikutnya.setEnabled(
                        data.size() == jumlahPerHalaman
                    );

                } catch (Exception e) {

                    JOptionPane.showMessageDialog(
                        PoliView.this,
                        "Gagal memuat data poli:\n" + pesanError(e),
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE
                    );

                } finally {
                    setTombolAktif(true);
                }
            }

        }.execute();
    }

    // =================================
    // TAMBAH POLI
    // =================================

    private void tampilkanFormTambah() {

        JTextField txtKode = new JTextField(20);
        JTextField txtNama = new JTextField(20);
        JTextField txtKeterangan = new JTextField(20);

        JComboBox<String> cbAktif = new JComboBox<>(
            new String[] {"Aktif", "Nonaktif"}
        );

        JPanel form = buatForm(
            txtKode, txtNama, txtKeterangan, cbAktif
        );

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            form,
            "Tambah Data Poli",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (pilihan != JOptionPane.OK_OPTION) return;

        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        String keterangan = txtKeterangan.getText().trim();

        if (kode.isEmpty() || nama.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Kode dan nama poli wajib diisi!",
                "Validasi",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int aktif = cbAktif.getSelectedIndex() == 0 ? 1 : 0;

        prosesTambah(kode, nama, keterangan, aktif);
    }

    private void prosesTambah(
        String kode, String nama, String keterangan, int aktif
    ) {

        setTombolAktif(false);

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground() {
                return api.tambahPoli(kode, nama, keterangan, aktif);
            }

            @Override
            protected void done() {

                try {
                    get();

                    JOptionPane.showMessageDialog(
                        PoliView.this,
                        "Data poli berhasil ditambahkan!"
                    );

                    muatDataPoli(keywordAktif);

                } catch (Exception e) {

                    JOptionPane.showMessageDialog(
                        PoliView.this,
                        "Gagal menambahkan poli:\n" + pesanError(e),
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE
                    );

                } finally {
                    setTombolAktif(true);
                }
            }

        }.execute();
    }

    // =================================
    // DETAIL POLI
    // =================================

    private void tampilkanDetailPoli() {

        int baris = tabelPoli.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Silakan pilih poli terlebih dahulu!"
            );
            return;
        }

        int row = tabelPoli.convertRowIndexToModel(baris);

        String[] label = {
            "ID Poli", "Kode Poli", "Nama Poli",
            "Keterangan", "Status"
        };

        StringBuilder detail = new StringBuilder();

        for (int i = 0; i < label.length; i++) {
            detail.append(label[i])
                .append(" : ")
                .append(model.getValueAt(row, i))
                .append("\n");
        }

        JOptionPane.showMessageDialog(
            this,
            detail.toString(),
            "Detail Data Poli",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // =================================
    // UBAH POLI
    // =================================

    private void tampilkanFormUbah() {

        int baris = tabelPoli.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Silakan pilih poli yang ingin diubah!"
            );
            return;
        }

        int row = tabelPoli.convertRowIndexToModel(baris);

        int id = Integer.parseInt(
            model.getValueAt(row, 0).toString()
        );

        JTextField txtKode = new JTextField(
            model.getValueAt(row, 1).toString(), 20
        );

        JTextField txtNama = new JTextField(
            model.getValueAt(row, 2).toString(), 20
        );

        JTextField txtKeterangan = new JTextField(
            model.getValueAt(row, 3).toString(), 20
        );

        JComboBox<String> cbAktif = new JComboBox<>(
            new String[] {"Aktif", "Nonaktif"}
        );

        cbAktif.setSelectedIndex(
            "Aktif".equals(model.getValueAt(row, 4).toString())
                ? 0 : 1
        );

        JPanel form = buatForm(
            txtKode, txtNama, txtKeterangan, cbAktif
        );

        int pilihan = JOptionPane.showConfirmDialog(
            this,
            form,
            "Ubah Data Poli",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (pilihan != JOptionPane.OK_OPTION) return;

        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        String keterangan = txtKeterangan.getText().trim();

        if (kode.isEmpty() || nama.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Kode dan nama poli wajib diisi!"
            );
            return;
        }

        int aktif = cbAktif.getSelectedIndex() == 0 ? 1 : 0;

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin mengubah data poli?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi != JOptionPane.YES_OPTION) return;

        prosesUbah(id, kode, nama, keterangan, aktif);
    }

    private void prosesUbah(
        int id, String kode, String nama,
        String keterangan, int aktif
    ) {

        setTombolAktif(false);

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground() {
                return api.ubahPoli(
                    id, kode, nama, keterangan, aktif
                );
            }

            @Override
            protected void done() {

                try {
                    get();

                    JOptionPane.showMessageDialog(
                        PoliView.this,
                        "Data poli berhasil diubah!"
                    );

                    muatDataPoli(keywordAktif);

                } catch (Exception e) {

                    JOptionPane.showMessageDialog(
                        PoliView.this,
                        "Gagal mengubah poli:\n" + pesanError(e),
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE
                    );

                } finally {
                    setTombolAktif(true);
                }
            }

        }.execute();
    }

    // =================================
    // HAPUS POLI
    // =================================

    private void tampilkanFormHapus() {

        int baris = tabelPoli.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Silakan pilih poli yang ingin dihapus!"
            );
            return;
        }

        int row = tabelPoli.convertRowIndexToModel(baris);

        int id = Integer.parseInt(
            model.getValueAt(row, 0).toString()
        );

        String nama = model.getValueAt(row, 2).toString();

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus poli berikut?\n" + nama,
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (konfirmasi != JOptionPane.YES_OPTION) return;

        prosesHapus(id);
    }

    private void prosesHapus(int id) {

        setTombolAktif(false);

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground() {
                return api.hapusPoli(id);
            }

            @Override
            protected void done() {

                try {
                    get();

                    JOptionPane.showMessageDialog(
                        PoliView.this,
                        "Data poli berhasil dihapus!"
                    );

                    muatDataPoli(keywordAktif);

                } catch (Exception e) {

                    JOptionPane.showMessageDialog(
                        PoliView.this,
                        "Gagal menghapus poli:\n" + pesanError(e),
                        "Kesalahan",
                        JOptionPane.ERROR_MESSAGE
                    );

                } finally {
                    setTombolAktif(true);
                }
            }

        }.execute();
    }

    // =================================
    // FORM DAN FUNGSI BANTU
    // =================================

    private JPanel buatForm(
        JTextField txtKode,
        JTextField txtNama,
        JTextField txtKeterangan,
        JComboBox<String> cbAktif
    ) {

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        String[] label = {
            "Kode Poli", "Nama Poli", "Keterangan", "Status"
        };

        Component[] komponen = {
            txtKode, txtNama, txtKeterangan, cbAktif
        };

        for (int i = 0; i < label.length; i++) {

            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.weightx = 0;
            form.add(new JLabel(label[i]), gbc);

            gbc.gridx = 1;
            gbc.weightx = 1;
            form.add(komponen[i], gbc);
        }

        return form;
    }

    private String nilai(JsonObject json, String key) {

        if (!json.has(key) || json.get(key).isJsonNull()) {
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

        btnSebelumnya.setEnabled(
            aktif && halamanSekarang > 1
        );

        btnBerikutnya.setEnabled(
            aktif && model.getRowCount() == jumlahPerHalaman
        );
    }

    // =================================
    // AKSI TOMBOL
    // =================================

    public void aksiCari() {
        muatDataPoli(txtCari.getText().trim());
    }

    public void aksiRefresh() {
        txtCari.setText("");
        muatDataPoli("");
    }

    public void aksiTambah() {
        tampilkanFormTambah();
    }

    public void aksiDetail() {
        tampilkanDetailPoli();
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
            muatHalamanPoli();
        }
    }

    public void aksiBerikutnya() {
        halamanSekarang++;
        muatHalamanPoli();
    }

    // =================================
    // GETTER
    // =================================

    public JTextField getTxtCari() {
        return txtCari;
    }

    public JButton getBtnCari() {
        return btnCari;
    }

    public JButton getBtnTambah() {
        return btnTambah;
    }

    public JButton getBtnDetail() {
        return btnDetail;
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

    public JButton getBtnSebelumnya() {
        return btnSebelumnya;
    }

    public JButton getBtnBerikutnya() {
        return btnBerikutnya;
    }

    // =================================
    // HAK AKSES
    // =================================

    public void aturHakAkses(boolean bolehKelola) {

        btnTambah.setVisible(bolehKelola);
        btnUbah.setVisible(bolehKelola);
        btnHapus.setVisible(bolehKelola);

        btnDetail.setVisible(true);
        btnCari.setVisible(true);
        btnRefresh.setVisible(true);
        btnSebelumnya.setVisible(true);
        btnBerikutnya.setVisible(true);

        revalidate();
        repaint();
    }
}
