package com.klinik.antrian.view.antrean;

import com.klinik.antrian.model.Antrean;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

public class AntreanView extends JPanel {

    private static final long serialVersionUID = 1L;

    // =====================================
    // WARNA TAMPILAN
    // =====================================

    private static final Color HIJAU =
        new Color(25, 127, 115);

    private static final Color BACKGROUND =
        new Color(241, 246, 245);

    private static final Color BIRU =
        new Color(37, 99, 235);

    private static final Color KUNING =
        new Color(183, 121, 31);

    private static final Color MERAH =
        new Color(185, 28, 28);

    private static final Color ABU =
        new Color(100, 116, 139);

    // =====================================
    // KOMPONEN FILTER
    // =====================================

    private final JTextField txtTanggal =
        new JTextField(tanggalHariIni(), 10);

    private final JComboBox<PilihanPoli> cbPoli =
        new JComboBox<>();

    private final JButton btnMuat =
        buatTombol("Muat Data", HIJAU);

    private final JButton btnHariIni =
        buatTombol("Hari Ini", ABU);

    private final JButton btnSemuaTanggal =
        buatTombol("Semua Tanggal", ABU);

    private final JButton btnRefresh =
        buatTombol("Refresh", HIJAU);

    // =====================================
    // TOMBOL PENGELOLAAN ANTREAN
    // =====================================

    private final JButton btnBuat =
        buatTombol("Buat Nomor Antrean", HIJAU);

    private final JButton btnPanggil =
        buatTombol("Panggil Pasien", HIJAU);

    private final JButton btnPanggilUlang =
        buatTombol("Panggil Ulang", BIRU);

    private final JButton btnTidakHadir =
        buatTombol("Tidak Hadir", KUNING);

    private final JButton btnBatalkan =
        buatTombol("Batalkan Antrean", MERAH);

    // =====================================
    // LABEL RINGKASAN ANTREAN
    // =====================================

    private final JLabel lblTotal =
        buatLabelAngka(HIJAU);

    private final JLabel lblMenunggu =
        buatLabelAngka(KUNING);

    private final JLabel lblDipanggil =
        buatLabelAngka(BIRU);

    private final JLabel lblDiperiksa =
        buatLabelAngka(new Color(124, 58, 237));

    private final JLabel lblSelesai =
        buatLabelAngka(HIJAU);

    private final JLabel lblLainnya =
        buatLabelAngka(MERAH);

    private final JLabel lblInformasi =
        new JLabel("Silakan muat data antrean.");

    // =====================================
    // MODEL TABEL
    // =====================================

    private final DefaultTableModel modelAntrean =
        buatModel(new String[] {
            "ID Antrean",
            "Nomor Antrean",
            "ID Kunjungan",
            "ID Pasien",
            "Tanggal",
            "Poli",
            "Dokter",
            "Urutan",
            "Status",
            "Waktu Dipanggil",
            "Jumlah Panggilan",
            "Status Kunjungan",
            "Catatan"
        });

    private final DefaultTableModel modelCalon =
        buatModel(new String[] {
            "ID Kunjungan",
            "ID Pasien",
            "Tanggal Kunjungan",
            "Poli",
            "Dokter",
            "Waktu Daftar",
            "Status Kunjungan"
        });

    private final JTable tabelAntrean =
        new JTable(modelAntrean);

    private final JTable tabelCalon =
        new JTable(modelCalon);

    private final JTabbedPane tabAntrean =
        new JTabbedPane();

    private final JPanel panelAksiAntrean =
        new JPanel(new FlowLayout(FlowLayout.LEFT));

    private final JPanel panelAksiCalon =
        new JPanel(new FlowLayout(FlowLayout.LEFT));

    private final List<Antrean> daftarAntrean =
        new ArrayList<>();

    private final List<Antrean> daftarCalon =
        new ArrayList<>();

    private boolean bolehKelola = false;
    private boolean sedangMemuat = false;

    // =====================================
    // CONSTRUCTOR
    // =====================================

    public AntreanView() {

        setLayout(new BorderLayout(10, 10));

        setBackground(BACKGROUND);

        setBorder(new EmptyBorder(
            15, 15, 15, 15
        ));

        add(buatPanelAtas(), BorderLayout.NORTH);

        add(buatPanelTengah(), BorderLayout.CENTER);

        lblInformasi.setForeground(ABU);

        lblInformasi.setBorder(
            new EmptyBorder(5, 5, 5, 5)
        );

        add(lblInformasi, BorderLayout.SOUTH);

        cbPoli.addItem(
            new PilihanPoli(0, "Semua Poli")
        );

        // Event pilihan baris tabel.

        tabelAntrean.getSelectionModel()
            .addListSelectionListener(e -> {

                if (!e.getValueIsAdjusting()) {
                    perbaruiTombol();
                }
            });

        tabelCalon.getSelectionModel()
            .addListSelectionListener(e -> {

                if (!e.getValueIsAdjusting()) {
                    perbaruiTombol();
                }
            });

        tabAntrean.addChangeListener(e ->
            perbaruiTombol()
        );

        btnHariIni.addActionListener(e ->
            txtTanggal.setText(tanggalHariIni())
        );

        btnSemuaTanggal.addActionListener(e ->
            txtTanggal.setText("")
        );

        // Default hanya melihat data.
        aturHakAkses(false);
    }

    // =====================================
    // PANEL ATAS
    // =====================================

    private JPanel buatPanelAtas() {

        JPanel panel = new JPanel(
            new BorderLayout(8, 8)
        );

        panel.setOpaque(false);

        JPanel header = new JPanel(
            new GridLayout(2, 1, 0, 5)
        );

        header.setBackground(HIJAU);

        header.setBorder(
            new EmptyBorder(15, 18, 15, 18)
        );

        JLabel judul = new JLabel(
            "MANAJEMEN ANTREAN PASIEN"
        );

        judul.setFont(
            new Font("SansSerif", Font.BOLD, 22)
        );

        judul.setForeground(Color.WHITE);

        JLabel subJudul = new JLabel(
            "Pengelolaan dan monitoring antrean klinik"
        );

        subJudul.setForeground(Color.WHITE);

        subJudul.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        header.add(judul);
        header.add(subJudul);

        panel.add(header, BorderLayout.NORTH);

        panel.add(
            buatPanelRingkasan(),
            BorderLayout.CENTER
        );

        panel.add(
            buatPanelFilter(),
            BorderLayout.SOUTH
        );

        return panel;
    }

    // =====================================
    // PANEL RINGKASAN
    // =====================================

    private JPanel buatPanelRingkasan() {

        JPanel panel = new JPanel(
            new GridLayout(2, 3, 10, 8)
        );

        panel.setOpaque(false);

        panel.add(buatKartu(
            "Total Antrean", lblTotal
        ));

        panel.add(buatKartu(
            "Menunggu", lblMenunggu
        ));

        panel.add(buatKartu(
            "Dipanggil", lblDipanggil
        ));

        panel.add(buatKartu(
            "Sedang Diperiksa", lblDiperiksa
        ));

        panel.add(buatKartu(
            "Selesai", lblSelesai
        ));

        panel.add(buatKartu(
            "Tidak Hadir / Dibatalkan",
            lblLainnya
        ));

        return panel;
    }

    private JPanel buatKartu(
        String judul,
        JLabel angka
    ) {

        JPanel panel = new JPanel(
            new BorderLayout(5, 5)
        );

        panel.setBackground(Color.WHITE);

        panel.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(218, 228, 226)
                ),
                new EmptyBorder(10, 15, 10, 15)
            )
        );

        JLabel label = new JLabel(judul);

        label.setForeground(ABU);

        label.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        panel.add(label, BorderLayout.NORTH);
        panel.add(angka, BorderLayout.CENTER);

        return panel;
    }

    private static JLabel buatLabelAngka(
        Color warna
    ) {

        JLabel label = new JLabel("0");

        label.setForeground(warna);

        label.setFont(
            new Font("SansSerif", Font.BOLD, 26)
        );

        return label;
    }

    // =====================================
    // PANEL FILTER
    // =====================================

    private JPanel buatPanelFilter() {

        JPanel panel = new JPanel(
            new FlowLayout(
                FlowLayout.LEFT, 8, 8
            )
        );

        panel.setBackground(Color.WHITE);

        panel.setBorder(
            BorderFactory.createLineBorder(
                new Color(218, 228, 226)
            )
        );

        txtTanggal.setToolTipText(
            "Format YYYY-MM-DD. "
            + "Kosongkan untuk semua tanggal."
        );

        cbPoli.setPreferredSize(
            new Dimension(170, 30)
        );

        panel.add(new JLabel("Tanggal:"));
        panel.add(txtTanggal);
        panel.add(btnHariIni);
        panel.add(btnSemuaTanggal);

        panel.add(new JLabel("Poli:"));
        panel.add(cbPoli);
        panel.add(btnMuat);
        panel.add(btnRefresh);

        return panel;
    }

    // =====================================
    // PANEL TABEL ANTREAN
    // =====================================

    private JPanel buatPanelTengah() {

        JPanel panel = new JPanel(
            new BorderLayout()
        );

        panel.setOpaque(false);

        aturTabel(tabelAntrean);
        aturTabel(tabelCalon);

        // =====================================
        // PERBAIKAN TABEL CALON ANTREAN
        // =====================================

        // Kolom calon antrean otomatis menyesuaikan
        // lebar panel agar tidak ada ruang kosong
        // di sebelah kanan Status Kunjungan.

        tabelCalon.setAutoResizeMode(
            JTable.AUTO_RESIZE_ALL_COLUMNS
        );

        // Daftar antrean tetap menggunakan
        // scrollbar horizontal karena banyak kolom.

        int[] lebarAntrean = {
            80, 145, 100, 90, 110,
            150, 180, 65, 140,
            155, 110, 125, 220
        };

        for (
            int i = 0;
            i < lebarAntrean.length;
            i++
        ) {

            tabelAntrean.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(
                    lebarAntrean[i]
                );
        }

        int[] lebarCalon = {
            110, 100, 130, 170,
            200, 160, 130
        };

        for (
            int i = 0;
            i < lebarCalon.length;
            i++
        ) {

            tabelCalon.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(
                    lebarCalon[i]
                );
        }

        // =====================================
        // TAB DAFTAR ANTREAN
        // =====================================

        JPanel panelDaftar = new JPanel(
            new BorderLayout(5, 5)
        );

        panelDaftar.setBackground(Color.WHITE);

        panelDaftar.add(
            new JScrollPane(tabelAntrean),
            BorderLayout.CENTER
        );

        panelAksiAntrean.setBackground(Color.WHITE);

        panelAksiAntrean.add(btnPanggil);
        panelAksiAntrean.add(btnPanggilUlang);
        panelAksiAntrean.add(btnTidakHadir);
        panelAksiAntrean.add(btnBatalkan);

        panelDaftar.add(
            panelAksiAntrean,
            BorderLayout.SOUTH
        );

        // =====================================
        // TAB CALON ANTREAN
        // =====================================

        JPanel panelCalon = new JPanel(
            new BorderLayout(5, 5)
        );

        panelCalon.setBackground(Color.WHITE);

        panelCalon.add(
            new JScrollPane(tabelCalon),
            BorderLayout.CENTER
        );

        panelAksiCalon.setBackground(Color.WHITE);

        panelAksiCalon.add(btnBuat);

        panelCalon.add(
            panelAksiCalon,
            BorderLayout.SOUTH
        );

        tabAntrean.addTab(
            "Daftar Antrean",
            panelDaftar
        );

        tabAntrean.addTab(
            "Calon Antrean",
            panelCalon
        );

        panel.add(
            tabAntrean,
            BorderLayout.CENTER
        );

        return panel;
    }

    // =====================================
    // PENGATURAN TABEL
    // =====================================

    private void aturTabel(JTable tabel) {

        tabel.setRowHeight(30);

        tabel.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        tabel.setAutoCreateRowSorter(true);

        tabel.setAutoResizeMode(
            JTable.AUTO_RESIZE_OFF
        );

        tabel.setSelectionBackground(
            new Color(210, 235, 230)
        );

        tabel.setSelectionForeground(
            Color.BLACK
        );

        tabel.getTableHeader()
            .setReorderingAllowed(false);

        tabel.getTableHeader()
            .setFont(
                new Font(
                    "SansSerif",
                    Font.BOLD,
                    12
                )
            );

        tabel.setFillsViewportHeight(true);
    }

    private static DefaultTableModel buatModel(
        String[] kolom
    ) {

        return new DefaultTableModel(kolom, 0) {

            private static final long
                serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(
                int row,
                int column
            ) {
                return false;
            }
        };
    }

    // =====================================
    // MEMBUAT TOMBOL
    // =====================================

    private static JButton buatTombol(
        String teks,
        Color warna
    ) {

        JButton tombol = new JButton(teks);

        tombol.setBackground(warna);
        tombol.setForeground(Color.WHITE);
        tombol.setFocusPainted(false);
        tombol.setOpaque(true);
        tombol.setBorderPainted(false);

        tombol.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );

        tombol.setBorder(
            new EmptyBorder(9, 14, 9, 14)
        );

        tombol.setCursor(
            Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
            )
        );

        return tombol;
    }

    // =====================================
    // MENAMPILKAN DATA POLI
    // =====================================

    public void tampilkanPoli(JsonArray data) {

        int idTerpilih = getIdPoli();

        cbPoli.removeAllItems();

        cbPoli.addItem(
            new PilihanPoli(0, "Semua Poli")
        );

        if (data != null) {

            for (JsonElement item : data) {

                JsonObject obj =
                    item.getAsJsonObject();

                cbPoli.addItem(
                    new PilihanPoli(
                        obj.get("id_poli").getAsInt(),
                        obj.get("nama_poli")
                            .getAsString()
                    )
                );
            }
        }

        for (
            int i = 0;
            i < cbPoli.getItemCount();
            i++
        ) {

            if (
                cbPoli.getItemAt(i).getId()
                    == idTerpilih
            ) {

                cbPoli.setSelectedIndex(i);
                break;
            }
        }
    }

    // =====================================
    // MENAMPILKAN DAFTAR ANTREAN
    // =====================================

    public void tampilkanAntrean(
        List<Antrean> data
    ) {

        daftarAntrean.clear();

        modelAntrean.setRowCount(0);

        if (data != null) {

            for (Antrean antrean : data) {

                daftarAntrean.add(antrean);

                modelAntrean.addRow(
                    new Object[] {

                        antrean.getIdAntrean(),

                        antrean.getNomorAntrean(),

                        antrean.getIdKunjungan(),

                        antrean.getIdPasien(),

                        antrean.getTanggalKunjungan(),

                        antrean.getNamaPoli(),

                        antrean.getNamaDokter(),

                        antrean.getUrutanAntrean(),

                        antrean.getNamaStatus(),

                        antrean.getWaktuDipanggil(),

                        antrean.getJumlahPanggilan(),

                        antrean.getStatusKunjungan(),

                        antrean.getCatatanPetugas()
                    }
                );
            }
        }

        tabelAntrean.clearSelection();

        hitungRingkasan();

        lblInformasi.setText(
            "Menampilkan "
            + daftarAntrean.size()
            + " data antrean."
            + " Maksimal 200 data per permintaan."
        );

        perbaruiTombol();
    }

    // =====================================
    // MENAMPILKAN CALON ANTREAN
    // =====================================

    public void tampilkanCalon(
        List<Antrean> data
    ) {

        daftarCalon.clear();

        modelCalon.setRowCount(0);

        if (data != null) {

            for (Antrean calon : data) {

                daftarCalon.add(calon);

                modelCalon.addRow(
                    new Object[] {

                        calon.getIdKunjungan(),

                        calon.getIdPasien(),

                        calon.getTanggalKunjungan(),

                        calon.getNamaPoli(),

                        calon.getNamaDokter(),

                        calon.getWaktuDaftar(),

                        calon.getStatusKunjungan()
                    }
                );
            }
        }

        tabelCalon.clearSelection();

        perbaruiTombol();
    }

    // =====================================
    // MENGHITUNG RINGKASAN
    // =====================================

    private void hitungRingkasan() {

        int menunggu = 0;
        int dipanggil = 0;
        int diperiksa = 0;
        int selesai = 0;
        int lainnya = 0;

        for (Antrean antrean : daftarAntrean) {

            if (antrean.isMenunggu()) {

                menunggu++;

            } else if (antrean.isDipanggil()) {

                dipanggil++;

            } else if (antrean.isDiperiksa()) {

                diperiksa++;

            } else if (antrean.isSelesai()) {

                selesai++;

            } else if (
                antrean.isTidakHadir() ||
                antrean.isDibatalkan()
            ) {

                lainnya++;
            }
        }

        lblTotal.setText(
            String.valueOf(daftarAntrean.size())
        );

        lblMenunggu.setText(
            String.valueOf(menunggu)
        );

        lblDipanggil.setText(
            String.valueOf(dipanggil)
        );

        lblDiperiksa.setText(
            String.valueOf(diperiksa)
        );

        lblSelesai.setText(
            String.valueOf(selesai)
        );

        lblLainnya.setText(
            String.valueOf(lainnya)
        );
    }

    // =====================================
    // MENGAMBIL ANTREAN YANG DIPILIH
    // =====================================

    public Antrean getAntreanTerpilih() {

        int row = tabelAntrean.getSelectedRow();

        if (row < 0) {
            return null;
        }

        int index = tabelAntrean
            .convertRowIndexToModel(row);

        if (
            index < 0 ||
            index >= daftarAntrean.size()
        ) {
            return null;
        }

        return daftarAntrean.get(index);
    }

    // =====================================
    // MENGAMBIL CALON YANG DIPILIH
    // =====================================

    public Antrean getCalonTerpilih() {

        int row = tabelCalon.getSelectedRow();

        if (row < 0) {
            return null;
        }

        int index = tabelCalon
            .convertRowIndexToModel(row);

        if (
            index < 0 ||
            index >= daftarCalon.size()
        ) {
            return null;
        }

        return daftarCalon.get(index);
    }

    // =====================================
    // PENGATURAN HAK AKSES
    // =====================================

    public void aturHakAkses(
        boolean bolehKelola
    ) {

        this.bolehKelola = bolehKelola;

        panelAksiAntrean.setVisible(
            bolehKelola
        );

        panelAksiCalon.setVisible(
            bolehKelola
        );

        perbaruiTombol();

        revalidate();
        repaint();
    }

    // =====================================
    // PENGATURAN STATUS TOMBOL
    // =====================================

    private void perbaruiTombol() {

        Antrean antrean =
            getAntreanTerpilih();

        Antrean calon =
            getCalonTerpilih();

        boolean aktif =
            bolehKelola && !sedangMemuat;

        boolean kunjunganAktif =
            antrean != null &&
            antrean.isKunjunganAktif();

        boolean sesuaiTanggal =
            antrean != null &&
            tanggalHariIni().equals(
                antrean.getTanggalKunjungan()
            );

        boolean daftarDipilih =
            tabAntrean.getSelectedIndex() == 0;

        boolean calonDipilih =
            tabAntrean.getSelectedIndex() == 1;

        btnBuat.setEnabled(
            aktif &&
            calonDipilih &&
            calon != null &&
            calon.isKunjunganAktif() &&
            tanggalBelumLewat(
                calon.getTanggalKunjungan()
            )
        );

        btnPanggil.setEnabled(
            aktif &&
            daftarDipilih &&
            kunjunganAktif &&
            sesuaiTanggal &&
            antrean.isMenunggu()
        );

        btnPanggilUlang.setEnabled(
            aktif &&
            daftarDipilih &&
            kunjunganAktif &&
            sesuaiTanggal &&
            antrean.isDipanggil()
        );

        btnTidakHadir.setEnabled(
            aktif &&
            daftarDipilih &&
            kunjunganAktif &&
            sesuaiTanggal &&
            antrean.isDipanggil()
        );

        btnBatalkan.setEnabled(
            aktif &&
            daftarDipilih &&
            antrean != null &&
            (
                antrean.isKunjunganAktif() ||
                "Dibatalkan".equalsIgnoreCase(
                    antrean.getStatusKunjungan()
                )
            ) &&
            (
                antrean.isMenunggu() ||
                antrean.isDipanggil()
            )
        );
    }

    // =====================================
    // STATUS LOADING
    // =====================================

    public void setSedangMemuat(
        boolean sedangMemuat
    ) {

        this.sedangMemuat = sedangMemuat;

        btnMuat.setEnabled(!sedangMemuat);

        btnRefresh.setEnabled(!sedangMemuat);

        btnHariIni.setEnabled(!sedangMemuat);

        btnSemuaTanggal.setEnabled(
            !sedangMemuat
        );

        txtTanggal.setEnabled(!sedangMemuat);

        cbPoli.setEnabled(!sedangMemuat);

        if (sedangMemuat) {

            lblInformasi.setText(
                "Sedang memuat data..."
            );
        }

        perbaruiTombol();
    }

    // =====================================
    // NOTIFIKASI
    // =====================================

    public void tampilkanPesan(
        String pesan
    ) {

        JOptionPane.showMessageDialog(
            this,
            pesan,
            "Informasi Antrean",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    public void tampilkanError(
        Exception e
    ) {

        String pesan = e.getMessage();

        if (pesan == null) {
            pesan = "Terjadi kesalahan.";
        }

        lblInformasi.setText(pesan);

        JOptionPane.showMessageDialog(
            this,
            pesan,
            "Kesalahan",
            JOptionPane.ERROR_MESSAGE
        );
    }

    public boolean konfirmasi(
        String pesan
    ) {

        return JOptionPane.showConfirmDialog(
            this,
            pesan,
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        ) == JOptionPane.YES_OPTION;
    }

    public String mintaCatatan(
        String pesan
    ) {

        return JOptionPane.showInputDialog(
            this,
            pesan,
            "Catatan Petugas",
            JOptionPane.PLAIN_MESSAGE
        );
    }

    // =====================================
    // GETTER FILTER
    // =====================================

    public String getTanggal() {

        return txtTanggal.getText().trim();
    }

    public int getIdPoli() {

        PilihanPoli poli =
            (PilihanPoli) cbPoli
                .getSelectedItem();

        return poli == null
            ? 0
            : poli.getId();
    }

    private static String tanggalHariIni() {

        return LocalDate.now(
            ZoneId.of("Asia/Jakarta")
        ).toString();
    }

    private static boolean tanggalBelumLewat(
        String tanggal
    ) {

        try {

            return !LocalDate.parse(tanggal)
                .isBefore(
                    LocalDate.now(
                        ZoneId.of("Asia/Jakarta")
                    )
                );

        } catch (Exception e) {

            return false;
        }
    }

    // =====================================
    // GETTER KOMPONEN
    // =====================================

    public JTextField getTxtTanggal() {
        return txtTanggal;
    }

    public JComboBox<PilihanPoli> getCbPoli() {
        return cbPoli;
    }

    public JButton getBtnMuat() {
        return btnMuat;
    }

    public JButton getBtnRefresh() {
        return btnRefresh;
    }

    public JButton getBtnHariIni() {
        return btnHariIni;
    }

    public JButton getBtnSemuaTanggal() {
        return btnSemuaTanggal;
    }

    public JButton getBtnBuat() {
        return btnBuat;
    }

    public JButton getBtnPanggil() {
        return btnPanggil;
    }

    public JButton getBtnPanggilUlang() {
        return btnPanggilUlang;
    }

    public JButton getBtnTidakHadir() {
        return btnTidakHadir;
    }

    public JButton getBtnBatalkan() {
        return btnBatalkan;
    }

    public JTable getTabelAntrean() {
        return tabelAntrean;
    }

    public JTable getTabelCalon() {
        return tabelCalon;
    }

    public JTabbedPane getTabAntrean() {
        return tabAntrean;
    }

    public boolean isBolehKelola() {
        return bolehKelola;
    }

    public boolean isSedangMemuat() {
        return sedangMemuat;
    }

    // =====================================
    // CLASS PILIHAN POLI
    // =====================================

    public static class PilihanPoli {

        private final int id;
        private final String nama;

        public PilihanPoli(
            int id,
            String nama
        ) {

            this.id = id;
            this.nama = nama;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return nama;
        }
    }
}