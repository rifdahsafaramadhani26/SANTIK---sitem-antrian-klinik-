package com.klinik.antrian.view.kunjungan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.*;

import com.klinik.antrian.api.KunjunganApi;
import com.klinik.antrian.api.PasienApi;

public class KunjunganView extends JPanel {

    private final KunjunganApi api = new KunjunganApi();
    private final PasienApi pasienApi = new PasienApi();

    private JComboBox<Pilihan> cbPoli;
    private JComboBox<Pilihan> cbDokter;
    private JComboBox<Pilihan> cbJadwal;

    private JTextField txtNamaPasien;
    private JTextField txtTanggal;
    private JTextField txtKeluhan;

    private int idPasienTerpilih = 0;
    private boolean petugasAktif = false;

    private JButton btnCariPasien;
    private JButton btnMuatJadwal;
    private JButton btnDaftar;
    private JButton btnRiwayat;
    private JButton btnBatalkan;
    private JButton btnRefresh;

    private JTable tabel;
    private DefaultTableModel model;

    private List<JsonObject> daftarRiwayat =
        new ArrayList<>();

    public KunjunganView() {

        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        JLabel judul = new JLabel(
            "PENDAFTARAN KUNJUNGAN PASIEN"
        );

        judul.setFont(
            new Font("Arial", Font.BOLD, 22)
        );

        judul.setBorder(
            BorderFactory.createEmptyBorder(
                20, 20, 10, 20
            )
        );

        add(judul, BorderLayout.NORTH);

        JPanel panelUtama = new JPanel(
            new BorderLayout(10, 10)
        );

        panelUtama.setBackground(Color.WHITE);

        panelUtama.setBorder(
            BorderFactory.createEmptyBorder(
                10, 20, 20, 20
            )
        );

        JPanel form = new JPanel(
            new GridLayout(0, 2, 10, 10)
        );

        form.setBackground(Color.WHITE);

        txtNamaPasien = new JTextField();
        txtNamaPasien.setEditable(false);

        txtTanggal = new JTextField();
        txtKeluhan = new JTextField();

        cbPoli = new JComboBox<>();
        cbDokter = new JComboBox<>();
        cbJadwal = new JComboBox<>();

        cbJadwal.setEnabled(false);

        btnCariPasien = new JButton("Cari Pasien");
        btnMuatJadwal = new JButton("Muat Jadwal");
        btnDaftar = new JButton("Daftar Kunjungan");
        btnRiwayat = new JButton("Lihat Riwayat");
        btnBatalkan = new JButton("Batalkan Kunjungan");
        btnRefresh = new JButton("Refresh");

        JPanel panelPasien = new JPanel(
            new BorderLayout(5, 0)
        );

        panelPasien.setBackground(Color.WHITE);

        panelPasien.add(
            txtNamaPasien,
            BorderLayout.CENTER
        );

        panelPasien.add(
            btnCariPasien,
            BorderLayout.EAST
        );

        form.add(new JLabel("Nama Pasien:"));
        form.add(panelPasien);

        form.add(new JLabel("Poli Tujuan:"));
        form.add(cbPoli);

        form.add(new JLabel("Dokter:"));
        form.add(cbDokter);

        form.add(new JLabel("Jadwal Praktik:"));
        form.add(cbJadwal);

        form.add(
            new JLabel("Tanggal Kunjungan (YYYY-MM-DD):")
        );

        form.add(txtTanggal);

        form.add(new JLabel("Keluhan Singkat:"));
        form.add(txtKeluhan);

        JPanel tombol = new JPanel(
            new FlowLayout(FlowLayout.LEFT)
        );

        tombol.setBackground(Color.WHITE);

        tombol.add(btnMuatJadwal);
        tombol.add(btnDaftar);
        tombol.add(btnRiwayat);
        tombol.add(btnBatalkan);
        tombol.add(btnRefresh);

        JPanel bagianAtas = new JPanel(
            new BorderLayout(5, 10)
        );

        bagianAtas.setBackground(Color.WHITE);

        bagianAtas.add(form, BorderLayout.CENTER);
        bagianAtas.add(tombol, BorderLayout.SOUTH);

        String[] kolom = {
            "ID Kunjungan",
            "ID Pasien",
            "Dokter",
            "Poli",
            "Hari",
            "Tanggal",
            "Jam Mulai",
            "Jam Selesai",
            "Keluhan",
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

        tabel = new JTable(model);

        tabel.setRowHeight(25);

        tabel.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scroll = new JScrollPane(tabel);

        panelUtama.add(
            bagianAtas,
            BorderLayout.NORTH
        );

        panelUtama.add(
            scroll,
            BorderLayout.CENTER
        );

        add(panelUtama, BorderLayout.CENTER);

        aturAksesTampilan(false);
    }

    // =========================================
    // MENGATUR AKSES PETUGAS
    // =========================================

    private void aturAksesTampilan(
        boolean aktif
    ) {

        petugasAktif = aktif;

        btnCariPasien.setEnabled(aktif);
        btnMuatJadwal.setEnabled(aktif);
        btnDaftar.setEnabled(aktif);
        btnRiwayat.setEnabled(aktif);
        btnBatalkan.setEnabled(aktif);
        btnRefresh.setEnabled(aktif);

        cbPoli.setEnabled(aktif);
        cbDokter.setEnabled(aktif);
        cbJadwal.setEnabled(false);
    }

    private void pastikanPetugas() {

        if (!petugasAktif) {
            throw new IllegalStateException(
                "Fitur ini hanya dapat digunakan oleh petugas klinik."
            );
        }
    }

    // =========================================
    // MEMUAT DATA POLI
    // =========================================

    private void muatPoli() {

        try {

            cbPoli.removeAllItems();

            JsonArray data = api.getPoli()
                .getAsJsonArray("data");

            for (JsonElement item : data) {

                JsonObject obj = item.getAsJsonObject();

                cbPoli.addItem(
                    new Pilihan(
                        obj.get("id_poli").getAsInt(),
                        obj.get("nama_poli").getAsString()
                    )
                );
            }

            cbPoli.setSelectedIndex(-1);

        } catch (Exception e) {
            tampilkanError(e);
        }
    }

    // =========================================
    // CARI PASIEN BERDASARKAN NAMA
    // =========================================

    public void aksiCariPasien() {

        try {

            pastikanPetugas();

            String kataKunci = JOptionPane.showInputDialog(
                this,
                "Masukkan nama pasien yang ingin dicari:",
                "Cari Data Pasien",
                JOptionPane.QUESTION_MESSAGE
            );

            if (kataKunci == null) {
                return;
            }

            kataKunci = kataKunci.trim();

            if (kataKunci.isEmpty()) {
                throw new IllegalArgumentException(
                    "Nama pasien wajib diisi."
                );
            }

            JsonObject response = pasienApi.getPasien(
                1,
                100,
                kataKunci
            );

            if (!response.has("data") ||
                !response.get("data").isJsonArray()) {

                throw new RuntimeException(
                    "Format data pasien dari server tidak valid."
                );
            }

            JsonArray data =
                response.getAsJsonArray("data");

            List<Pilihan> hasilPencarian =
                new ArrayList<>();

            for (JsonElement item : data) {

                JsonObject obj = item.getAsJsonObject();

                int id = obj.get("id_pasien").getAsInt();

                String nama =
                    obj.get("nama_pasien").getAsString();

                hasilPencarian.add(
                    new Pilihan(id, nama)
                );
            }

            if (hasilPencarian.isEmpty()) {

                JOptionPane.showMessageDialog(
                    this,
                    "Pasien tidak ditemukan.\n"
                    + "Pastikan nama sesuai dengan data pasien.",
                    "Data Tidak Ditemukan",
                    JOptionPane.INFORMATION_MESSAGE
                );

                return;
            }

            JComboBox<Pilihan> pilihan =
                new JComboBox<>(
                    hasilPencarian.toArray(
                        new Pilihan[0]
                    )
                );

            int hasil = JOptionPane.showConfirmDialog(
                this,
                pilihan,
                "Pilih Pasien yang Sesuai",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.QUESTION_MESSAGE
            );

            if (hasil != JOptionPane.OK_OPTION) {
                return;
            }

            Pilihan pasien =
                (Pilihan) pilihan.getSelectedItem();

            if (pasien == null) {
                return;
            }

            idPasienTerpilih = pasien.id;

            txtNamaPasien.setText(pasien.nama);

        } catch (Exception e) {
            tampilkanError(e);
        }
    }

    // =========================================
    // MEMUAT DOKTER BERDASARKAN POLI
    // =========================================

    public void aksiMuatDokter() {

        try {

            pastikanPetugas();

            Pilihan poli =
                (Pilihan) cbPoli.getSelectedItem();

            if (poli == null) {
                return;
            }

            cbDokter.removeAllItems();
            cbJadwal.removeAllItems();
            cbJadwal.setEnabled(false);

            JsonArray data = api.getDokter(poli.id)
                .getAsJsonArray("data");

            for (JsonElement item : data) {

                JsonObject obj = item.getAsJsonObject();

                cbDokter.addItem(
                    new Pilihan(
                        obj.get("id_dokter").getAsInt(),
                        obj.get("nama_dokter").getAsString()
                    )
                );
            }

        } catch (Exception e) {
            tampilkanError(e);
        }
    }

    // =========================================
    // MEMUAT JADWAL PRAKTIK
    // =========================================

    public void aksiMuatJadwal() {

        try {

            pastikanPetugas();

            Pilihan poli =
                (Pilihan) cbPoli.getSelectedItem();

            Pilihan dokter =
                (Pilihan) cbDokter.getSelectedItem();

            if (poli == null || dokter == null) {

                throw new IllegalArgumentException(
                    "Pilih poli dan dokter terlebih dahulu."
                );
            }

            cbJadwal.removeAllItems();
            cbJadwal.setEnabled(false);

            JsonArray data = api.getJadwal(
                poli.id,
                dokter.id
            ).getAsJsonArray("data");

            for (JsonElement item : data) {

                JsonObject obj = item.getAsJsonObject();

                int idJadwal =
                    obj.get("id_jadwal").getAsInt();

                String hari =
                    obj.get("hari").getAsString();

                String jamMulai =
                    obj.get("jam_mulai").getAsString();

                String jamSelesai =
                    obj.get("jam_selesai").getAsString();

                String namaJadwal =
                    hari + " | " + jamMulai
                    + " - " + jamSelesai;

                cbJadwal.addItem(
                    new Pilihan(idJadwal, namaJadwal)
                );
            }

            cbJadwal.setEnabled(true);

            if (cbJadwal.getItemCount() > 0) {
                cbJadwal.setSelectedIndex(0);
            } else {
                cbJadwal.setSelectedIndex(-1);

                JOptionPane.showMessageDialog(
                    this,
                    "Tidak ada jadwal praktik untuk dokter tersebut."
                );
            }

        } catch (Exception e) {

            cbJadwal.removeAllItems();
            cbJadwal.setEnabled(false);

            tampilkanError(e);
        }
    }

    // =========================================
    // PENDAFTARAN KUNJUNGAN
    // =========================================

    public void aksiDaftar() {

        try {

            pastikanPetugas();

            if (idPasienTerpilih <= 0) {

                throw new IllegalArgumentException(
                    "Silakan cari dan pilih pasien terlebih dahulu."
                );
            }

            Pilihan jadwal =
                (Pilihan) cbJadwal.getSelectedItem();

            Pilihan poli =
                (Pilihan) cbPoli.getSelectedItem();

            Pilihan dokter =
                (Pilihan) cbDokter.getSelectedItem();

            if (jadwal == null ||
                poli == null ||
                dokter == null) {

                throw new IllegalArgumentException(
                    "Pilih poli, dokter, dan jadwal terlebih dahulu."
                );
            }

            String tanggal = txtTanggal.getText().trim();

            String keluhan = txtKeluhan.getText().trim();

            if (tanggal.isEmpty()) {
                throw new IllegalArgumentException(
                    "Tanggal kunjungan wajib diisi."
                );
            }

            LocalDate tanggalPilih = LocalDate.parse(
                tanggal,
                DateTimeFormatter.ISO_LOCAL_DATE
            );

            if (tanggalPilih.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException(
                    "Tanggal kunjungan tidak boleh sebelum hari ini."
                );
            }

            JsonArray data = api.getJadwal(
                poli.id,
                dokter.id
            ).getAsJsonArray("data");

            JsonObject jadwalDipilih = null;

            for (JsonElement item : data) {

                JsonObject obj = item.getAsJsonObject();

                if (obj.get("id_jadwal").getAsInt()
                    == jadwal.id) {

                    jadwalDipilih = obj;
                    break;
                }
            }

            if (jadwalDipilih == null) {

                throw new IllegalArgumentException(
                    "Jadwal tidak ditemukan."
                );
            }

            DayOfWeek hari =
                tanggalPilih.getDayOfWeek();

            String[] namaHari = {
                "Senin",
                "Selasa",
                "Rabu",
                "Kamis",
                "Jumat",
                "Sabtu",
                "Minggu"
            };

            
String hariPraktik = jadwalDipilih
    .get("hari")
    .getAsString()
    .trim();

String hariKunjungan =
    namaHari[hari.getValue() - 1];

if (!hariPraktik.equalsIgnoreCase(hariKunjungan)) {

    throw new IllegalArgumentException(
        "Tanggal tidak sesuai hari praktik dokter. "
        + "Hari yang dipilih: " + hariKunjungan
        + ", hari praktik: " + hariPraktik
    );
}

            JsonObject hasil = api.daftarKunjungan(
                idPasienTerpilih,
                jadwal.id,
                tanggal,
                keluhan
            );

            JOptionPane.showMessageDialog(
                this,
                hasil.get("message").getAsString(),
                "Pendaftaran Berhasil",
                JOptionPane.INFORMATION_MESSAGE
            );

            // Tampilkan ulang riwayat dari database.
            aksiRiwayat();
        } catch (Exception e) {
            tampilkanError(e);
        }
    }
    


    // =========================================
    // MELIHAT RIWAYAT KUNJUNGAN
    // =========================================

 
    // =========================================
    // MELIHAT RIWAYAT KUNJUNGAN
    // =========================================
    public void aksiRiwayat() {

        try {

            pastikanPetugas();

            JsonObject response;

            // Jika pasien sudah dipilih,
            // tampilkan riwayat pasien tersebut.
            if (idPasienTerpilih > 0) {

                response = api.getRiwayat(idPasienTerpilih);

            } else {

                // Jika belum memilih pasien,
                // tampilkan seluruh riwayat.
                response = api.getSemuaRiwayat();
            }

            if (!response.has("data") ||
                !response.get("data").isJsonArray()) {

                throw new RuntimeException(
                    "Format data riwayat tidak valid."
                );
            }

            JsonArray data =
                response.getAsJsonArray("data");

            model.setRowCount(0);
            daftarRiwayat.clear();

            for (JsonElement item : data) {

                JsonObject obj = item.getAsJsonObject();

                daftarRiwayat.add(obj);

                model.addRow(new Object[] {
                    nilai(obj, "id_kunjungan"),
                    nilai(obj, "id_pasien"),
                    nilai(obj, "nama_dokter"),
                    nilai(obj, "nama_poli"),
                    nilai(obj, "hari"),
                    nilai(obj, "tanggal_kunjungan"),
                    nilai(obj, "jam_mulai"),
                    nilai(obj, "jam_selesai"),
                    nilai(obj, "keluhan_singkat"),
                    nilai(obj, "status_kunjungan")
                });
            }

            if (data.size() == 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Belum ada riwayat kunjungan.",
                    "Informasi Riwayat",
                    JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(
                    this,
                    "Riwayat kunjungan berhasil dimuat.\n"
                    + "Jumlah kunjungan: " + data.size(),
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
                );
            }

        } catch (Exception e) {
            tampilkanError(e);
        }
    }


    // =========================================
    // MEMUAT SELURUH RIWAYAT DARI DATABASE
    // =========================================
    private void muatSemuaRiwayat() {

        try {

            JsonObject response = api.getSemuaRiwayat();

            if (!response.has("data") ||
                !response.get("data").isJsonArray()) {

                throw new RuntimeException(
                    "Format data riwayat tidak valid."
                );
            }

            JsonArray data = response.getAsJsonArray("data");

            model.setRowCount(0);
            daftarRiwayat.clear();

            for (JsonElement item : data) {

                JsonObject obj = item.getAsJsonObject();

                daftarRiwayat.add(obj);

                model.addRow(new Object[] {
                    nilai(obj, "id_kunjungan"),
                    nilai(obj, "id_pasien"),
                    nilai(obj, "nama_dokter"),
                    nilai(obj, "nama_poli"),
                    nilai(obj, "hari"),
                    nilai(obj, "tanggal_kunjungan"),
                    nilai(obj, "jam_mulai"),
                    nilai(obj, "jam_selesai"),
                    nilai(obj, "keluhan_singkat"),
                    nilai(obj, "status_kunjungan")
                });
            }

        } catch (Exception e) {
            tampilkanError(e);
        }
    }


    // =========================================
    // MEMBATALKAN KUNJUNGAN
    // =========================================

    public void aksiBatalkan() {

        try {

            pastikanPetugas();

            int baris = tabel.getSelectedRow();

            if (baris < 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Pilih kunjungan yang akan dibatalkan."
                );

                return;
            }

            int id = Integer.parseInt(
                model.getValueAt(baris, 0).toString()
            );

            int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin membatalkan kunjungan ini?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
            );

            if (konfirmasi != JOptionPane.YES_OPTION) {
                return;
            }

            JsonObject hasil =
                api.batalkanKunjungan(id);

            JOptionPane.showMessageDialog(
                this,
                hasil.get("message").getAsString()
            );

            // Ambil kembali riwayat dari database.
            aksiRiwayat();

        } catch (Exception e) {
            tampilkanError(e);
        }
    }

    // =========================================
    // REFRESH FORM TANPA MENGHAPUS RIWAYAT
    // =========================================

    public void aksiRefresh() {

        try {

            pastikanPetugas();

            // Kosongkan hanya bagian formulir.
            idPasienTerpilih = 0;

            txtNamaPasien.setText("");
            txtTanggal.setText("");
            txtKeluhan.setText("");

            cbPoli.setSelectedIndex(-1);

            cbDokter.removeAllItems();

            cbJadwal.removeAllItems();
            cbJadwal.setEnabled(false);

            // PENTING:
            // Jangan menghapus isi tabel riwayat.
            // Data riwayat tetap tersimpan dan terlihat.

        } catch (Exception e) {
            tampilkanError(e);
        }
    }

    // =========================================
    // MEMBACA NILAI JSON
    // =========================================

    private String nilai(
        JsonObject obj,
        String key
    ) {

        return obj.has(key) &&
            !obj.get(key).isJsonNull()
            ? obj.get(key).getAsString()
            : "";
    }

    // =========================================
    // PESAN ERROR
    // =========================================

    private void tampilkanError(Exception e) {

        JOptionPane.showMessageDialog(
            this,
            e.getMessage(),
            "Kesalahan",
            JOptionPane.ERROR_MESSAGE
        );
    }

    // =========================================
    // GETTER BUTTON
    // =========================================

    public JButton getBtnCariPasien() {
        return btnCariPasien;
    }

    public JButton getBtnMuatJadwal() {
        return btnMuatJadwal;
    }

    public JButton getBtnDaftar() {
        return btnDaftar;
    }

    public JButton getBtnRiwayat() {
        return btnRiwayat;
    }

    public JButton getBtnBatalkan() {
        return btnBatalkan;
    }

    public JButton getBtnRefresh() {
        return btnRefresh;
    }

    // =========================================
    // GETTER COMBOBOX
    // =========================================

    public JComboBox<Pilihan> getCbPoli() {
        return cbPoli;
    }

    public JComboBox<Pilihan> getCbDokter() {
        return cbDokter;
    }

    public JComboBox<Pilihan> getCbJadwal() {
        return cbJadwal;
    }

    // =========================================
    // CLASS PILIHAN
    // =========================================

    public static class Pilihan {

        public int id;
        public String nama;

        public Pilihan(int id, String nama) {
            this.id = id;
            this.nama = nama;
        }

        @Override
        public String toString() {
            return nama;
        }
    }

    // =========================================
    // IDENTITAS PENGGUNA LOGIN
    // =========================================

    public void setPenggunaLogin(JsonObject user) {

        if (user == null) {

            aturAksesTampilan(false);

            idPasienTerpilih = 0;

            txtNamaPasien.setText("");
            txtTanggal.setText("");
            txtKeluhan.setText("");

            cbPoli.removeAllItems();
            cbDokter.removeAllItems();
            cbJadwal.removeAllItems();

            model.setRowCount(0);
            daftarRiwayat.clear();

            return;
        }

        String role =
            user.has("nama_role") &&
            !user.get("nama_role").isJsonNull()
            ? user.get("nama_role")
                .getAsString()
                .trim()
                .toUpperCase()
            : "";

        // Hanya PETUGAS yang boleh menggunakan Modul 4.
        // PETUGAS dan PETUGAS KLINIK boleh menggunakan Modul 4.
// Hanya PETUGAS yang boleh menggunakan Modul 4.
if (
    !"PETUGAS".equals(role) &&
    !"PETUGAS KLINIK".equals(role)
) {

    aturAksesTampilan(false);

    return;
}

        aturAksesTampilan(true);

        idPasienTerpilih = 0;

        txtNamaPasien.setText("");
        txtTanggal.setText("");
        txtKeluhan.setText("");

        model.setRowCount(0);
        daftarRiwayat.clear();

                cbDokter.removeAllItems();
        cbJadwal.removeAllItems();

        // Muat data poli.
        muatPoli();

        // Muat kembali seluruh riwayat dari database.
        muatSemuaRiwayat();
    }
}