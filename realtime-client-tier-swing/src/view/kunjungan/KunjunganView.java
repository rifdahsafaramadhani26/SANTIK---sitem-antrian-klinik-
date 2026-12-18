package view.kunjungan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import java.awt.*;
import java.time.LocalDate;
import java.time.DayOfWeek;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.*;

import api.KunjunganApi;
import api.PasienApi;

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
        setLayout(new BorderLayout(0, 16));
        setBackground(new Color(242, 248, 248));
        setBorder(BorderFactory.createEmptyBorder(22, 24, 20, 24));

        // Header halaman
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel judulPanel = new JPanel();
        judulPanel.setOpaque(false);
        judulPanel.setLayout(new BoxLayout(judulPanel, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Pendaftaran Kunjungan");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 27));
        judul.setForeground(new Color(27, 69, 72));

        JLabel subjudul = new JLabel(
            "Daftarkan kunjungan pasien dan kelola informasi jadwal pemeriksaan."
        );
        subjudul.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subjudul.setForeground(new Color(105, 126, 132));

        judulPanel.add(judul);
        judulPanel.add(Box.createVerticalStrut(4));
        judulPanel.add(subjudul);

        JLabel penanda = new JLabel("  LAYANAN KUNJUNGAN  ");
        penanda.setFont(new Font("Segoe UI", Font.BOLD, 11));
        penanda.setForeground(new Color(17, 105, 96));
        penanda.setOpaque(true);
        penanda.setBackground(new Color(218, 241, 235));
        penanda.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(190, 225, 216), 1, true),
            BorderFactory.createEmptyBorder(7, 9, 7, 9)
        ));

        header.add(judulPanel, BorderLayout.WEST);
        header.add(penanda, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel panelUtama = new JPanel(new BorderLayout(0, 14));
        panelUtama.setOpaque(false);

        // Card form pendaftaran
        JPanel cardForm = buatKartuUI(new BorderLayout(0, 12));
        cardForm.setBorder(BorderFactory.createEmptyBorder(17, 19, 17, 19));

        JPanel formHeader = new JPanel();
        formHeader.setOpaque(false);
        formHeader.setLayout(new BoxLayout(formHeader, BoxLayout.Y_AXIS));

        JLabel judulForm = new JLabel("Informasi Pendaftaran");
        judulForm.setFont(new Font("Segoe UI", Font.BOLD, 17));
        judulForm.setForeground(new Color(38, 73, 75));

        JLabel deskripsiForm = new JLabel(
            "Lengkapi data pasien, poli tujuan, dokter, dan jadwal kunjungan."
        );
        deskripsiForm.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        deskripsiForm.setForeground(new Color(112, 132, 136));

        formHeader.add(judulForm);
        formHeader.add(Box.createVerticalStrut(4));
        formHeader.add(deskripsiForm);

        JPanel form = new JPanel(new GridLayout(0, 2, 14, 12));
        form.setOpaque(false);
        form.setBorder(BorderFactory.createEmptyBorder(5, 0, 4, 0));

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

        JPanel panelPasien = new JPanel(new BorderLayout(8, 0));
        panelPasien.setOpaque(false);
        panelPasien.add(txtNamaPasien, BorderLayout.CENTER);
        panelPasien.add(btnCariPasien, BorderLayout.EAST);

        tambahFieldForm(form, "Nama Pasien", panelPasien);
        tambahFieldForm(form, "Poli Tujuan", cbPoli);
        tambahFieldForm(form, "Dokter", cbDokter);
        tambahFieldForm(form, "Jadwal Praktik", cbJadwal);
        tambahFieldForm(form, "Tanggal Kunjungan (YYYY-MM-DD)", txtTanggal);
        tambahFieldForm(form, "Keluhan Singkat", txtKeluhan);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 4));
        tombol.setOpaque(false);

        aturTombolUI(btnCariPasien, new Color(229, 242, 240), new Color(35, 91, 86));
        aturTombolUI(btnMuatJadwal, new Color(226, 237, 250), new Color(45, 91, 150));
        aturTombolUI(btnDaftar, new Color(20, 125, 115), Color.WHITE);
        aturTombolUI(btnRiwayat, new Color(229, 242, 240), new Color(35, 91, 86));
        aturTombolUI(btnBatalkan, new Color(251, 232, 231), new Color(174, 65, 62));
        aturTombolUI(btnRefresh, new Color(239, 244, 246), new Color(72, 91, 99));

        tombol.add(btnMuatJadwal);
        tombol.add(btnDaftar);
        tombol.add(btnRiwayat);
        tombol.add(btnBatalkan);
        tombol.add(btnRefresh);

        cardForm.add(formHeader, BorderLayout.NORTH);
        cardForm.add(form, BorderLayout.CENTER);
        cardForm.add(tombol, BorderLayout.SOUTH);

        // Card daftar/riwayat kunjungan
        JPanel cardRiwayat = buatKartuUI(new BorderLayout(0, 10));
        cardRiwayat.setBorder(BorderFactory.createEmptyBorder(13, 15, 13, 15));

        JPanel headerRiwayat = new JPanel();
        headerRiwayat.setOpaque(false);
        headerRiwayat.setLayout(new BoxLayout(headerRiwayat, BoxLayout.Y_AXIS));

        JLabel judulRiwayat = new JLabel("Daftar Kunjungan");
        judulRiwayat.setFont(new Font("Segoe UI", Font.BOLD, 16));
        judulRiwayat.setForeground(new Color(38, 73, 75));

        JLabel keteranganRiwayat = new JLabel(
            "Data kunjungan pasien yang ditampilkan dari sistem."
        );
        keteranganRiwayat.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        keteranganRiwayat.setForeground(new Color(120, 137, 142));

        headerRiwayat.add(judulRiwayat);
        headerRiwayat.add(Box.createVerticalStrut(3));
        headerRiwayat.add(keteranganRiwayat);

        String[] kolom = {
            "ID Kunjungan", "ID Pasien", "Dokter", "Poli", "Hari",
            "Tanggal", "Jam Mulai", "Jam Selesai", "Keluhan", "Status"
        };

        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabel = new JTable(model);
        tabel.setRowHeight(39);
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

        JTableHeader headerTabel = tabel.getTableHeader();
        headerTabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        headerTabel.setForeground(new Color(45, 76, 78));
        headerTabel.setBackground(new Color(229, 243, 240));
        headerTabel.setPreferredSize(new Dimension(0, 43));
        headerTabel.setReorderingAllowed(false);

        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setPreferredSize(new Dimension(0, 320));

        cardRiwayat.add(headerRiwayat, BorderLayout.NORTH);
        cardRiwayat.add(scroll, BorderLayout.CENTER);

        panelUtama.add(cardForm, BorderLayout.NORTH);
        panelUtama.add(cardRiwayat, BorderLayout.CENTER);

        JScrollPane scrollHalaman = new JScrollPane(panelUtama);
        scrollHalaman.setBorder(BorderFactory.createEmptyBorder());
        scrollHalaman.getViewport().setBackground(new Color(242, 248, 248));
        scrollHalaman.getVerticalScrollBar().setUnitIncrement(16);
        scrollHalaman.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        add(scrollHalaman, BorderLayout.CENTER);

        // Akses awal tetap sama seperti kode asli.
        aturAksesTampilan(false);
    }

    private void tambahFieldForm(
        JPanel form,
        String teks,
        JComponent komponen
    ) {
        JPanel kolom = new JPanel(new BorderLayout(0, 6));
        kolom.setOpaque(false);

        JLabel label = new JLabel(teks);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(67, 89, 93));

        kolom.add(label, BorderLayout.NORTH);
        kolom.add(komponen, BorderLayout.CENTER);
        form.add(kolom);
    }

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
            BorderFactory.createEmptyBorder(9, 13, 9, 13)
        ));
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