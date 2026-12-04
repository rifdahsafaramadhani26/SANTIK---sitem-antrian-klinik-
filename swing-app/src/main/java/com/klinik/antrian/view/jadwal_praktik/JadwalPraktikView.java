package com.klinik.antrian.view.jadwal_praktik;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.google.gson.*;
import com.klinik.antrian.api.JadwalPraktikApi;
import com.klinik.antrian.api.DokterApi;
import com.klinik.antrian.api.PoliApi;

public class JadwalPraktikView extends JPanel {

    private JTable tabel;
    private DefaultTableModel model;

    private JTextField txtCari;

    private JComboBox<String> cbFilterPoli;
private JComboBox<String> cbFilterHari;

private List<JsonObject> semuaJadwal = new ArrayList<>();
private List<JsonObject> jadwalTampil = new ArrayList<>();

private boolean sedangMuatFilter = false;
    private boolean bolehKelola = true;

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

    private final JadwalPraktikApi api = new JadwalPraktikApi();
    private final DokterApi dokterApi = new DokterApi();
    private final PoliApi poliApi = new PoliApi();

    public JadwalPraktikView() {

        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        JLabel judul = new JLabel("JADWAL PRAKTIK DOKTER");
        judul.setFont(new Font("Arial", Font.BOLD, 24));
        judul.setBorder(
            BorderFactory.createEmptyBorder(20, 20, 10, 20)
        );

        add(judul, BorderLayout.NORTH);

        // PENCARIAN
        JPanel panelAtas = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        txtCari = new JTextField(20);
btnCari = new JButton("Cari");

cbFilterPoli = new JComboBox<>();
cbFilterHari = new JComboBox<>();

cbFilterPoli.addItem("Semua Poli");
cbFilterHari.addItem("Semua Hari");

cbFilterPoli.addActionListener(e -> {
    if (!sedangMuatFilter) {
        terapkanFilter();
    }
});

cbFilterHari.addActionListener(e -> {
    if (!sedangMuatFilter) {
        terapkanFilter();
    }
});

        panelAtas.add(new JLabel("Cari Dokter:"));
panelAtas.add(txtCari);
panelAtas.add(btnCari);

panelAtas.add(new JLabel("Poli:"));
panelAtas.add(cbFilterPoli);

panelAtas.add(new JLabel("Hari:"));
panelAtas.add(cbFilterHari);

        // TABEL
        String[] kolom = {
            "ID Jadwal",
            "Nama Dokter",
            "Nama Poli",
            "Hari",
            "Jam Mulai",
            "Jam Selesai",
            "Kuota",
            "Status"
        };

        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(model);
        tabel.setRowHeight(32);
        tabel.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(tabel);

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

        btnTambah = new JButton("Tambah Jadwal");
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

        btnSebelumnya.setEnabled(false);
        btnBerikutnya.setEnabled(false);

        muatDataJadwal("");
    }

    // =================================
    // MEMUAT DATA JADWAL
    // =================================

    public void muatDataJadwal(String keyword) {

        keywordAktif = keyword == null ? "" : keyword.trim();
        halamanSekarang = 1;
        setTombolAktif(false);

        new SwingWorker<List<JsonObject>, Void>() {

            @Override
            protected List<JsonObject> doInBackground() {
                List<JsonObject> hasil = new ArrayList<>();
                int halaman = 1;

                while (true) {
                    JsonObject response = api.getJadwal(
                        halaman, jumlahPerHalaman, ""
                    );

                    if (!response.has("data") ||
                        !response.get("data").isJsonObject()) {
                        break;
                    }

                    JsonObject isiData = response.getAsJsonObject("data");
                    if (!isiData.has("data") ||
                        !isiData.get("data").isJsonArray()) {
                        break;
                    }

                    JsonArray data = isiData.getAsJsonArray("data");

                    for (JsonElement item : data) {
                        if (item != null && item.isJsonObject()) {
                            hasil.add(item.getAsJsonObject());
                        }
                    }

                    if (data.size() < jumlahPerHalaman) {
                        break;
                    }
                    halaman++;
                }

                return hasil;
            }

            @Override
            protected void done() {
                try {
                    semuaJadwal = get();
                    isiPilihanFilter();
                    terapkanFilter();
                } catch (Exception e) {
                    tampilkanError("Gagal memuat jadwal", e);
                } finally {
                    setTombolAktif(true);
                }
            }
        }.execute();
    }

    // Isi pilihan filter poli dan hari berdasarkan data dari API
    private void isiPilihanFilter() {
        sedangMuatFilter = true;
        try {
            String poliTerpilih = (String) cbFilterPoli.getSelectedItem();
            String hariTerpilih = (String) cbFilterHari.getSelectedItem();

            cbFilterPoli.removeAllItems();
            cbFilterHari.removeAllItems();

            cbFilterPoli.addItem("Semua Poli");
            cbFilterHari.addItem("Semua Hari");

            Set<String> daftarPoli = new LinkedHashSet<>();
            Set<String> daftarHari = new LinkedHashSet<>();

            for (JsonObject jadwal : semuaJadwal) {
                String poli = nilai(jadwal, "nama_poli").trim();
                String hari = nilai(jadwal, "hari").trim();

                if (!poli.isEmpty()) daftarPoli.add(poli);
                if (!hari.isEmpty()) daftarHari.add(hari);
            }

            for (String poli : daftarPoli) cbFilterPoli.addItem(poli);
            for (String hari : daftarHari) cbFilterHari.addItem(hari);

            if (poliTerpilih != null) cbFilterPoli.setSelectedItem(poliTerpilih);
            if (hariTerpilih != null) cbFilterHari.setSelectedItem(hariTerpilih);
        } finally {
            sedangMuatFilter = false;
        }
    }

    // Terapkan pencarian dokter serta filter poli dan hari
    private void terapkanFilter() {
        String kata = keywordAktif.toLowerCase(Locale.ROOT);
        String poliDipilih = (String) cbFilterPoli.getSelectedItem();
        String hariDipilih = (String) cbFilterHari.getSelectedItem();

        jadwalTampil = new ArrayList<>();

        for (JsonObject jadwal : semuaJadwal) {
            String dokter = nilai(jadwal, "nama_dokter").toLowerCase(Locale.ROOT);
            String poli = nilai(jadwal, "nama_poli");
            String hari = nilai(jadwal, "hari");

            boolean cocokKata = kata.isEmpty()
                || dokter.contains(kata)
                || poli.toLowerCase(Locale.ROOT).contains(kata)
                || hari.toLowerCase(Locale.ROOT).contains(kata);

            boolean cocokPoli = poliDipilih == null
                || "Semua Poli".equals(poliDipilih)
                || poliDipilih.equals(poli);

            boolean cocokHari = hariDipilih == null
                || "Semua Hari".equals(hariDipilih)
                || hariDipilih.equals(hari);

            if (cocokKata && cocokPoli && cocokHari) {
                jadwalTampil.add(jadwal);
            }
        }

        halamanSekarang = 1;
        muatHalaman();
    }

    // Tampilkan data sesuai halaman aktif
    private void muatHalaman() {
        model.setRowCount(0);

        int total = jadwalTampil.size();
        int totalHalaman = Math.max(
            1, (int) Math.ceil(total / (double) jumlahPerHalaman)
        );

        if (halamanSekarang > totalHalaman) {
            halamanSekarang = totalHalaman;
        }
        if (halamanSekarang < 1) {
            halamanSekarang = 1;
        }

        int mulai = (halamanSekarang - 1) * jumlahPerHalaman;
        int selesai = Math.min(mulai + jumlahPerHalaman, total);

        for (int i = mulai; i < selesai; i++) {
            JsonObject jadwal = jadwalTampil.get(i);
            model.addRow(new Object[] {
                nilai(jadwal, "id_jadwal"),
                nilai(jadwal, "nama_dokter"),
                nilai(jadwal, "nama_poli"),
                nilai(jadwal, "hari"),
                nilai(jadwal, "jam_mulai"),
                nilai(jadwal, "jam_selesai"),
                nilai(jadwal, "kuota_antrian"),
                "1".equals(nilai(jadwal, "aktif")) ? "Aktif" : "Nonaktif"
            });
        }

        lblHalaman.setText(
            "Halaman " + halamanSekarang + " dari " + totalHalaman
        );

        btnSebelumnya.setEnabled(halamanSekarang > 1);
        btnBerikutnya.setEnabled(halamanSekarang < totalHalaman);
    }

    // =================================
    // FORM JADWAL
    // =================================

    private static class Pilihan {

        int id;
        String nama;

        Pilihan(int id, String nama) {
            this.id = id;
            this.nama = nama;
        }

        @Override
        public String toString() {
            return nama;
        }
    }

    private JComboBox<Pilihan> buatComboDokter() {

        JComboBox<Pilihan> combo = new JComboBox<>();

        JsonObject response = dokterApi.getDokter(1, 10000, "");

        if (response.has("data")
            && response.get("data").isJsonArray()) {

            for (JsonElement item : response.getAsJsonArray("data")) {

                JsonObject dokter = item.getAsJsonObject();

                if ("1".equals(nilai(dokter, "aktif"))) {
                    combo.addItem(new Pilihan(
                        Integer.parseInt(nilai(dokter, "id_dokter")),
                        nilai(dokter, "nama_dokter")
                    ));
                }
            }
        }

        return combo;
    }

    private JComboBox<Pilihan> buatComboPoli() {

        JComboBox<Pilihan> combo = new JComboBox<>();

        JsonObject response = poliApi.getPoli(1, 10000, "");

        if (response.has("data")
            && response.get("data").isJsonArray()) {

            for (JsonElement item : response.getAsJsonArray("data")) {

                JsonObject poli = item.getAsJsonObject();

                if ("1".equals(nilai(poli, "aktif"))) {
                    combo.addItem(new Pilihan(
                        Integer.parseInt(nilai(poli, "id_poli")),
                        nilai(poli, "nama_poli")
                    ));
                }
            }
        }

        return combo;
    }

    private void tampilkanForm(int idJadwal) {

        try {

            JComboBox<Pilihan> cbDokter = buatComboDokter();
            JComboBox<Pilihan> cbPoli = buatComboPoli();

            JComboBox<String> cbHari = new JComboBox<>(
                new String[] {
                    "Senin", "Selasa", "Rabu", "Kamis",
                    "Jumat", "Sabtu", "Minggu"
                }
            );

            JTextField txtMulai = new JTextField("08:00", 15);
            JTextField txtSelesai = new JTextField("12:00", 15);
            JTextField txtKuota = new JTextField("20", 15);

            JComboBox<String> cbAktif = new JComboBox<>(
                new String[] {"Aktif", "Nonaktif"}
            );

            int baris = -1;

            if (idJadwal > 0) {

                baris = tabel.getSelectedRow();

                int idDokter = -1;
                int idPoli = -1;

                // Ambil data jadwal dari daftar yang sudah dimuat
                for (JsonObject j : semuaJadwal) {
                    if (nilai(j, "id_jadwal").equals(String.valueOf(idJadwal))) {
                        idDokter = Integer.parseInt(nilai(j, "id_dokter"));
                        idPoli = Integer.parseInt(nilai(j, "id_poli"));

                        cbHari.setSelectedItem(nilai(j, "hari"));
                        txtMulai.setText(nilai(j, "jam_mulai"));
                        txtSelesai.setText(nilai(j, "jam_selesai"));
                        txtKuota.setText(nilai(j, "kuota_antrian"));

                        cbAktif.setSelectedIndex(
                            "1".equals(nilai(j, "aktif")) ? 0 : 1
                        );
                        break;
                    }
                }

                pilihCombo(cbDokter, idDokter);
                pilihCombo(cbPoli, idPoli);
            }

            JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));

            form.add(new JLabel("Dokter"));
            form.add(cbDokter);

            form.add(new JLabel("Poli"));
            form.add(cbPoli);

            form.add(new JLabel("Hari"));
            form.add(cbHari);

            form.add(new JLabel("Jam Mulai (HH:mm)"));
            form.add(txtMulai);

            form.add(new JLabel("Jam Selesai (HH:mm)"));
            form.add(txtSelesai);

            form.add(new JLabel("Kuota Antrean"));
            form.add(txtKuota);

            form.add(new JLabel("Status"));
            form.add(cbAktif);

            int pilihan = JOptionPane.showConfirmDialog(
                this,
                form,
                idJadwal == 0 ? "Tambah Jadwal Praktik"
                              : "Ubah Jadwal Praktik",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
            );

            if (pilihan != JOptionPane.OK_OPTION) return;

            Pilihan dokter = (Pilihan) cbDokter.getSelectedItem();
            Pilihan poli = (Pilihan) cbPoli.getSelectedItem();

            if (dokter == null || poli == null) {
                JOptionPane.showMessageDialog(
                    this, "Dokter dan poli wajib dipilih."
                );
                return;
            }

            String mulai = txtMulai.getText().trim();
            String selesai = txtSelesai.getText().trim();

            int kuota;

            try {
                kuota = Integer.parseInt(txtKuota.getText().trim());
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(
                    this, "Kuota harus berupa angka."
                );
                return;
            }

            if (kuota <= 0 || mulai.isEmpty() || selesai.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this, "Jam dan kuota wajib diisi dengan benar."
                );
                return;
            }

            int aktif = cbAktif.getSelectedIndex() == 0 ? 1 : 0;

            if (idJadwal == 0) {

                prosesSimpan(
                    0, dokter.id, poli.id,
                    cbHari.getSelectedItem().toString(),
                    mulai, selesai, kuota, aktif
                );

            } else {

                int konfirmasi = JOptionPane.showConfirmDialog(
                    this,
                    "Yakin ingin mengubah jadwal?",
                    "Konfirmasi",
                    JOptionPane.YES_NO_OPTION
                );

                if (konfirmasi == JOptionPane.YES_OPTION) {
                    prosesSimpan(
                        idJadwal, dokter.id, poli.id,
                        cbHari.getSelectedItem().toString(),
                        mulai, selesai, kuota, aktif
                    );
                }
            }

        } catch (Exception e) {
            tampilkanError("Gagal membuka formulir", e);
        }
    }

    private void pilihCombo(
        JComboBox<Pilihan> combo, int id
    ) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).id == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    // =================================
    // SIMPAN JADWAL
    // =================================

    private void prosesSimpan(
        int id,
        int idDokter,
        int idPoli,
        String hari,
        String mulai,
        String selesai,
        int kuota,
        int aktif
    ) {

        setTombolAktif(false);

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground() {

                if (id == 0) {
                    return api.tambahJadwal(
                        idDokter, idPoli, hari,
                        mulai, selesai, kuota, aktif
                    );
                }

                return api.ubahJadwal(
                    id, idDokter, idPoli, hari,
                    mulai, selesai, kuota, aktif
                );
            }

            @Override
            protected void done() {

                try {

                    get();

                    JOptionPane.showMessageDialog(
                        JadwalPraktikView.this,
                        id == 0
                            ? "Jadwal berhasil ditambahkan!"
                            : "Jadwal berhasil diubah!"
                    );

                    muatDataJadwal(keywordAktif);

                } catch (Exception e) {

                    tampilkanError("Gagal menyimpan jadwal", e);

                } finally {
                    setTombolAktif(true);
                }
            }

        }.execute();
    }

    // =================================
    // DETAIL JADWAL
    // =================================

    private void tampilkanDetail() {

        int row = tabel.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this, "Pilih jadwal terlebih dahulu."
            );
            return;
        }

        StringBuilder detail = new StringBuilder();

        for (int i = 0; i < model.getColumnCount(); i++) {
            detail.append(model.getColumnName(i))
                .append(" : ")
                .append(model.getValueAt(row, i))
                .append("\n");
        }

        JOptionPane.showMessageDialog(
            this,
            detail.toString(),
            "Detail Jadwal Praktik",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // =================================
    // HAPUS JADWAL
    // =================================

    private void tampilkanHapus() {

        int row = tabel.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this, "Pilih jadwal yang ingin dihapus."
            );
            return;
        }

        int id = Integer.parseInt(
            model.getValueAt(row, 0).toString()
        );

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus jadwal ini?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (konfirmasi != JOptionPane.YES_OPTION) return;

        setTombolAktif(false);

        new SwingWorker<JsonObject, Void>() {

            @Override
            protected JsonObject doInBackground() {
                return api.hapusJadwal(id);
            }

            @Override
            protected void done() {

                try {

                    get();

                    JOptionPane.showMessageDialog(
                        JadwalPraktikView.this,
                        "Jadwal berhasil dihapus!"
                    );

                    muatDataJadwal(keywordAktif);

                } catch (Exception e) {

                    tampilkanError("Gagal menghapus jadwal", e);

                } finally {
                    setTombolAktif(true);
                }
            }

        }.execute();
    }

    // =================================
    // FUNGSI BANTU
    // =================================

    private String nilai(JsonObject json, String key) {

        if (!json.has(key) || json.get(key).isJsonNull()) {
            return "";
        }

        return json.get(key).getAsString();
    }

    private void tampilkanError(String judul, Exception e) {

        Throwable penyebab = e;

        while (penyebab.getCause() != null) {
            penyebab = penyebab.getCause();
        }

        JOptionPane.showMessageDialog(
            this,
            judul + ":\n" + penyebab.getMessage(),
            "Kesalahan",
            JOptionPane.ERROR_MESSAGE
        );
    }

    private void setTombolAktif(boolean aktif) {
        btnCari.setEnabled(aktif);
        btnTambah.setEnabled(aktif && bolehKelola);
        btnDetail.setEnabled(aktif);
        btnUbah.setEnabled(aktif && bolehKelola);
        btnHapus.setEnabled(aktif && bolehKelola);
        btnRefresh.setEnabled(aktif);
        btnSebelumnya.setEnabled(aktif && halamanSekarang > 1);
        btnBerikutnya.setEnabled(
            aktif && halamanSekarang <
                Math.max(1, (int) Math.ceil(
                    jadwalTampil.size() / (double) jumlahPerHalaman
                ))
        );
    }

    // =================================
    // AKSI TOMBOL
    // =================================

    public void aksiCari() {
        muatDataJadwal(txtCari.getText().trim());
    }

    public void aksiRefresh() {
        txtCari.setText("");
        sedangMuatFilter = true;
        cbFilterPoli.setSelectedIndex(0);
        cbFilterHari.setSelectedIndex(0);
        sedangMuatFilter = false;
        muatDataJadwal("");
    }

    public void aksiTambah() {
        tampilkanForm(0);
    }

    public void aksiDetail() {
        tampilkanDetail();
    }

    public void aksiUbah() {

        int row = tabel.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                this, "Pilih jadwal terlebih dahulu."
            );
            return;
        }

        int id = Integer.parseInt(
            model.getValueAt(row, 0).toString()
        );

        tampilkanForm(id);
    }

    public void aksiHapus() {
        tampilkanHapus();
    }

    public void aksiSebelumnya() {
        if (halamanSekarang > 1) {
            halamanSekarang--;
            muatHalaman();
        }
    }

    public void aksiBerikutnya() {
        int totalHalaman = Math.max(
            1, (int) Math.ceil(
                jadwalTampil.size() / (double) jumlahPerHalaman
            )
        );
        if (halamanSekarang < totalHalaman) {
            halamanSekarang++;
            muatHalaman();
        }
    }

    // =================================
    // GETTER CONTROLLER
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
    // Admin boleh mengelola; Petugas/Dokter hanya melihat dan mencari.
    // =================================

    public void aturHakAkses(boolean admin) {
        bolehKelola = admin;

        btnTambah.setVisible(admin);
        btnUbah.setVisible(admin);
        btnHapus.setVisible(admin);

        btnDetail.setVisible(true);
        btnCari.setVisible(true);
        btnRefresh.setVisible(true);
        btnSebelumnya.setVisible(true);
        btnBerikutnya.setVisible(true);

        btnTambah.setEnabled(admin);
        btnUbah.setEnabled(admin);
        btnHapus.setEnabled(admin);

        revalidate();
        repaint();
    }
}
