package view.pemeriksaan;

import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.Pemeriksaan;

public class PemeriksaanView extends JPanel {

    // =====================================
    // WARNA TAMPILAN SANTIK
    // =====================================

    private final Color hijau =
        new Color(24, 126, 116);

    private final Color latar =
        new Color(240, 245, 245);

    private final Color biru =
        new Color(37, 99, 235);

    private final Color oranye =
        new Color(190, 125, 25);

    // =====================================
    // KOMPONEN FILTER
    // =====================================

    private final JTextField txtTanggal =
    new JTextField("", 11);

    private final JButton btnHariIni =
        new JButton("Hari Ini");

    private final JButton btnSemuaTanggal =
        new JButton("Semua Tanggal");

    private final JButton btnMuat =
        new JButton("Muat Data");

    private final JButton btnRefresh =
        new JButton("Refresh");

    // =====================================
    // KOMPONEN AKSI PEMERIKSAAN
    // =====================================

    private final JButton btnDetail =
        new JButton("Detail Pasien");

    private final JButton btnMulai =
        new JButton("Mulai Pemeriksaan");

    private final JButton btnUbahStatus =
        new JButton("Ubah Status");

    private final JButton btnSelesai =
        new JButton("Selesaikan Pemeriksaan");

    // =====================================
    // KOMPONEN INFORMASI
    // =====================================

    private final JLabel lblTotal =
        new JLabel("0");

    private final JLabel lblDipanggil =
        new JLabel("0");

    private final JLabel lblBerlangsung =
        new JLabel("0");

    private final JLabel lblSelesai =
        new JLabel("0");

    private final JLabel lblInformasi =
        new JLabel("Data pemeriksaan belum dimuat.");

    // =====================================
    // MODEL TABEL
    // =====================================

    private final DefaultTableModel modelDaftar =
        buatModelTabel(new String[] {

            "ID Antrean",
            "Nomor Antrean",
            "Nama Pasien",
            "Poli",
            "Dokter",
            "Tanggal",
            "Status Antrean",
            "Status Pemeriksaan",
            "Waktu Dipanggil",
            "Waktu Mulai"
        });

    private final DefaultTableModel modelRiwayat =
        buatModelTabel(new String[] {

            "ID Pemeriksaan",
            "Nomor Antrean",
            "Nama Pasien",
            "Poli",
            "Dokter",
            "Tanggal",
            "Waktu Mulai",
            "Waktu Selesai",
            "Status Pemeriksaan",
            "Catatan Layanan"
        });

    private final JTable tabelDaftar =
        new JTable(modelDaftar);

    private final JTable tabelRiwayat =
        new JTable(modelRiwayat);

    private final JTabbedPane tabPemeriksaan =
        new JTabbedPane();

    // =====================================
    // PENAMPUNG DATA
    // =====================================

    private final List<Pemeriksaan> daftarPemeriksaan =
        new ArrayList<>();

    private final List<Pemeriksaan> riwayatPemeriksaan =
        new ArrayList<>();

    private boolean sedangMemuat = false;

    private boolean bolehKelola = false;

    // =====================================
    // CONSTRUCTOR
    // =====================================

    public PemeriksaanView() {

        setLayout(new BorderLayout(8, 8));

        setBackground(latar);

        setBorder(
            BorderFactory.createEmptyBorder(
                10, 10, 10, 10
            )
        );

        JPanel bagianAtas = new JPanel();

        bagianAtas.setLayout(
            new BoxLayout(
                bagianAtas,
                BoxLayout.Y_AXIS
            )
        );

        bagianAtas.setOpaque(false);

        bagianAtas.add(buatHeader());

        bagianAtas.add(
            Box.createVerticalStrut(6)
        );

        bagianAtas.add(buatStatistik());

        bagianAtas.add(
            Box.createVerticalStrut(6)
        );

        bagianAtas.add(buatFilter());

        add(bagianAtas, BorderLayout.NORTH);

        add(buatAreaTabel(), BorderLayout.CENTER);

        add(buatBagianBawah(), BorderLayout.SOUTH);

        pasangEvent();

        perbaruiTombol();
    }

    // =====================================
    // HEADER HALAMAN
    // =====================================

    private JPanel buatHeader() {

        JPanel panel =
            new JPanel(new BorderLayout(0, 8));

        panel.setBackground(hijau);

        panel.setBorder(
            BorderFactory.createEmptyBorder(
                12, 18, 12, 18
            )
        );
        panel.setPreferredSize(new Dimension(0, 88));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 88));

        JLabel judul = new JLabel(
            "MANAJEMEN PELAYANAN PEMERIKSAAN"
        );

        judul.setFont(
            new Font(
                "SansSerif",
                Font.BOLD,
                22
            )
        );

        judul.setForeground(Color.WHITE);

        JLabel subjudul = new JLabel(
            "Pengelolaan pemeriksaan dan pelayanan pasien"
        );

        subjudul.setForeground(Color.WHITE);

        subjudul.setFont(
            new Font(
                "SansSerif",
                Font.PLAIN,
                14
            )
        );

        panel.add(judul, BorderLayout.NORTH);

        panel.add(subjudul, BorderLayout.CENTER);

        return panel;
    }

    // =====================================
    // PANEL STATISTIK
    // =====================================

    private JPanel buatStatistik() {

        JPanel panel = new JPanel(
            new GridLayout(1, 4, 10, 10)
        );

        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(0, 78));
        panel.setMinimumSize(new Dimension(0, 78));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));

        panel.add(
            buatKartuStatistik(
                "Total Pasien Aktif",
                lblTotal,
                hijau
            )
        );

        panel.add(
            buatKartuStatistik(
                "Dipanggil",
                lblDipanggil,
                biru
            )
        );

        panel.add(
            buatKartuStatistik(
                "Sedang Diperiksa",
                lblBerlangsung,
                oranye
            )
        );

        panel.add(
            buatKartuStatistik(
                "Selesai (Riwayat)",
                lblSelesai,
                hijau
            )
        );

        return panel;
    }

    private JPanel buatKartuStatistik(
        String judul,
        JLabel nilai,
        Color warna
    ) {

        JPanel kartu = new JPanel(
            new BorderLayout(0, 3)
        );

        kartu.setBackground(Color.WHITE);
        kartu.setPreferredSize(new Dimension(180, 76));
        kartu.setMinimumSize(new Dimension(100, 76));
        kartu.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        kartu.setBorder(
            BorderFactory.createCompoundBorder(

                BorderFactory.createLineBorder(
                    new Color(218, 228, 228)
                ),

                BorderFactory.createEmptyBorder(
                    7, 12, 7, 12
                )
            )
        );

        JLabel label = new JLabel(judul);

        label.setForeground(
            new Color(85, 100, 110)
        );

        label.setFont(
            new Font(
                "SansSerif",
                Font.BOLD,
                13
            )
        );

        nilai.setFont(
            new Font(
                "SansSerif",
                Font.BOLD,
                23
            )
        );

        nilai.setForeground(warna);

        kartu.add(label, BorderLayout.NORTH);

        kartu.add(nilai, BorderLayout.CENTER);

        return kartu;
    }

    // =====================================
    // FILTER TANGGAL
    // =====================================

    private JPanel buatFilter() {

        JPanel panel = new JPanel(
            new FlowLayout(
                FlowLayout.LEFT,
                7,
                5
            )
        );

        panel.setBackground(Color.WHITE);
        panel.setPreferredSize(new Dimension(0, 58));
        panel.setMinimumSize(new Dimension(0, 58));
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));

        panel.setBorder(
            BorderFactory.createLineBorder(
                new Color(218, 228, 228)
            )
        );

        aturTombol(
            btnHariIni,
            new Color(100, 116, 139)
        );

        aturTombol(
            btnSemuaTanggal,
            new Color(100, 116, 139)
        );

        aturTombol(btnMuat, hijau);

        aturTombol(btnRefresh, hijau);

        txtTanggal.setPreferredSize(new Dimension(150, 32));
        txtTanggal.setMaximumSize(new Dimension(150, 32));
        panel.add(new JLabel("Tanggal:"));

        panel.add(txtTanggal);

        panel.add(btnHariIni);

        panel.add(btnSemuaTanggal);

        panel.add(btnMuat);

        panel.add(btnRefresh);

        return panel;
    }

    // =====================================
    // AREA TABEL
    // =====================================

    private JTabbedPane buatAreaTabel() {

        aturTabel(tabelDaftar);
        aturTabel(tabelRiwayat);

        // Ukuran viewport ditentukan secara eksplisit agar tabel tidak
        // menyusut menjadi setinggi header ketika data masih sedikit/kosong.
        JScrollPane scrollDaftar = buatScrollTabel(tabelDaftar);
        JScrollPane scrollRiwayat = buatScrollTabel(tabelRiwayat);

        tabPemeriksaan.setTabPlacement(JTabbedPane.TOP);
        tabPemeriksaan.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );
        tabPemeriksaan.setBackground(latar);

        tabPemeriksaan.addTab(
            "Daftar Pasien Pemeriksaan",
            scrollDaftar
        );

        tabPemeriksaan.addTab(
            "Riwayat Pemeriksaan",
            scrollRiwayat
        );

        // Memastikan komponen induk memberi ruang vertikal yang cukup.
        tabPemeriksaan.setPreferredSize(new Dimension(1000, 215));
        tabPemeriksaan.setMinimumSize(new Dimension(300, 200));

        return tabPemeriksaan;
    }

    private JScrollPane buatScrollTabel(JTable tabel) {

        JScrollPane scroll = new JScrollPane(
            tabel,
            JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
        );

        // Header 36 px + 3 baris data (3 x 32 px).
        // Ruang tetap disediakan meskipun data yang tampil baru 0 atau 1 baris.
        tabel.setRowHeight(32);
        tabel.setPreferredScrollableViewportSize(
            new Dimension(1100, 132)
        );

        scroll.setPreferredSize(new Dimension(1100, 180));
        scroll.setMinimumSize(new Dimension(250, 170));
        scroll.getViewport().setBackground(Color.WHITE);
        scroll.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(218, 228, 228)),
                BorderFactory.createEmptyBorder(2, 2, 2, 2)
            )
        );

        return scroll;
    }

    private void aturTabel(JTable tabel) {

        tabel.setRowHeight(32);
        tabel.setFillsViewportHeight(true);
        tabel.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );
        tabel.setAutoCreateRowSorter(true);
        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tabel.setShowGrid(true);
        tabel.setGridColor(new Color(225, 234, 233));
        tabel.setBackground(Color.WHITE);
        tabel.setForeground(new Color(55, 70, 78));
        tabel.setSelectionBackground(new Color(208, 235, 231));
        tabel.setSelectionForeground(new Color(25, 75, 70));
        tabel.setIntercellSpacing(new Dimension(1, 1));

        JTableHeader header = tabel.getTableHeader();
        header.setPreferredSize(new Dimension(0, 36));
        header.setBackground(new Color(226, 245, 241));
        header.setForeground(new Color(15, 85, 78));
        header.setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );
        header.setReorderingAllowed(false);

        for (int i = 0; i < tabel.getColumnCount(); i++) {
            tabel.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(i == 2 ? 210 : 155);
        }
    }

    private DefaultTableModel buatModelTabel(
        String[] kolom
    ) {

        return new DefaultTableModel(
            kolom,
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
    }

    // =====================================
    // PANEL TOMBOL AKSI
    // =====================================

    private JPanel buatBagianBawah() {

        JPanel panel = new JPanel(
            new BorderLayout(0, 8)
        );

        panel.setOpaque(false);

        JPanel aksi = new JPanel(
            new FlowLayout(
                FlowLayout.LEFT,
                8,
                8
            )
        );

        aksi.setBackground(Color.WHITE);

        aturTombol(
            btnDetail,
            new Color(100, 116, 139)
        );

        aturTombol(btnMulai, hijau);

        aturTombol(btnUbahStatus, oranye);

        aturTombol(btnSelesai, biru);

        aksi.add(btnDetail);

        aksi.add(btnMulai);

        aksi.add(btnUbahStatus);

        aksi.add(btnSelesai);

        lblInformasi.setForeground(
            new Color(85, 100, 110)
        );

        lblInformasi.setBorder(
            BorderFactory.createEmptyBorder(
                5, 5, 5, 5
            )
        );

        panel.add(aksi, BorderLayout.CENTER);

        panel.add(
            lblInformasi,
            BorderLayout.SOUTH
        );

        return panel;
    }

    private void aturTombol(
        JButton tombol,
        Color warna
    ) {

        tombol.setBackground(warna);

        tombol.setForeground(Color.WHITE);

        tombol.setFont(
            new Font(
                "SansSerif",
                Font.BOLD,
                12
            )
        );

        // Hilangkan garis/outline bawaan Look & Feel yang membuat
        // sudut tombol tampak seperti terpotong atau memiliki bingkai putih.
        tombol.setFocusPainted(false);
        tombol.setBorderPainted(false);
        tombol.setContentAreaFilled(true);
        tombol.setOpaque(true);
        tombol.setRolloverEnabled(false);
        tombol.setMargin(new Insets(0, 0, 0, 0));
        tombol.setBorder(
            BorderFactory.createEmptyBorder(
                8, 12, 8, 12
            )
        );

        tombol.setCursor(
            Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
            )
        );
    }

    // =====================================
    // EVENT TAMPILAN
    // =====================================

    private void pasangEvent() {

        btnHariIni.addActionListener(e -> {

            txtTanggal.setText(
                tanggalHariIni()
            );

            perbaruiTombol();
        });

        btnSemuaTanggal.addActionListener(e -> {

            txtTanggal.setText("");

            perbaruiTombol();
        });

        tabelDaftar.getSelectionModel()
            .addListSelectionListener(e -> {

                if (!e.getValueIsAdjusting()) {

                    perbaruiTombol();
                }
            });

        tabelRiwayat.getSelectionModel()
            .addListSelectionListener(e -> {

                if (!e.getValueIsAdjusting()) {

                    perbaruiTombol();
                }
            });

        tabPemeriksaan.addChangeListener(e ->

            perbaruiTombol()
        );
    }

    // =====================================
    // MENAMPILKAN DAFTAR PEMERIKSAAN
    // =====================================

    public void tampilkanPemeriksaan(
        List<Pemeriksaan> data
    ) {

        tabelDaftar.clearSelection();

        daftarPemeriksaan.clear();

        if (data != null) {

            daftarPemeriksaan.addAll(data);
        }

        modelDaftar.setRowCount(0);

        int dipanggil = 0;

        int berlangsung = 0;

        for (Pemeriksaan p : daftarPemeriksaan) {

            modelDaftar.addRow(new Object[] {

                p.getIdAntrean(),

                p.getNomorAntrean(),

                p.getNamaPasien(),

                p.getNamaPoli(),

                p.getNamaDokter(),

                p.getTanggalKunjungan(),

                p.getNamaStatusAntrean(),

                p.getStatusPemeriksaan(),

                p.getWaktuDipanggil(),

                p.getWaktuMulai()
            });

            if (p.isDipanggil()) {

                dipanggil++;
            }

            if (p.isSedangBerlangsung()) {

                berlangsung++;
            }
        }

        lblTotal.setText(
            String.valueOf(
                daftarPemeriksaan.size()
            )
        );

        lblDipanggil.setText(
            String.valueOf(dipanggil)
        );

        lblBerlangsung.setText(
            String.valueOf(berlangsung)
        );

        lblInformasi.setText(

            "Menampilkan "
            + daftarPemeriksaan.size()
            + " pasien pemeriksaan."
        );

        perbaruiTombol();
    }

    // =====================================
    // MENAMPILKAN RIWAYAT
    // =====================================

    public void tampilkanRiwayat(
        List<Pemeriksaan> data
    ) {

        tabelRiwayat.clearSelection();

        riwayatPemeriksaan.clear();

        if (data != null) {

            riwayatPemeriksaan.addAll(data);
        }

        modelRiwayat.setRowCount(0);

        int selesai = 0;

        for (Pemeriksaan p : riwayatPemeriksaan) {

            modelRiwayat.addRow(new Object[] {

                p.getIdPemeriksaan(),

                p.getNomorAntrean(),

                p.getNamaPasien(),

                p.getNamaPoli(),

                p.getNamaDokter(),

                p.getTanggalKunjungan(),

                p.getWaktuMulai(),

                p.getWaktuSelesai(),

                p.getStatusPemeriksaan(),

                p.getCatatanLayanan()
            });

            if (p.isSelesai()) {

                selesai++;
            }
        }

        lblSelesai.setText(
            String.valueOf(selesai)
        );

        perbaruiTombol();
    }

    // =====================================
    // MENGAMBIL DATA TERPILIH
    // =====================================

    public Pemeriksaan getPemeriksaanTerpilih() {

        int row = tabelDaftar.getSelectedRow();

        if (row < 0) {

            return null;
        }

        int index = tabelDaftar
            .convertRowIndexToModel(row);

        if (
            index < 0 ||
            index >= daftarPemeriksaan.size()
        ) {

            return null;
        }

        return daftarPemeriksaan.get(index);
    }

    public Pemeriksaan getRiwayatTerpilih() {

        int row = tabelRiwayat.getSelectedRow();

        if (row < 0) {

            return null;
        }

        int index = tabelRiwayat
            .convertRowIndexToModel(row);

        if (
            index < 0 ||
            index >= riwayatPemeriksaan.size()
        ) {

            return null;
        }

        return riwayatPemeriksaan.get(index);
    }

    public Pemeriksaan getDataTerpilih() {

        if (isTabRiwayat()) {

            return getRiwayatTerpilih();
        }

        return getPemeriksaanTerpilih();
    }

    // =====================================
    // DETAIL PELAYANAN PASIEN
    // =====================================

    public void tampilkanDetail(
        Pemeriksaan p
    ) {

        if (p == null) {

            return;
        }

        String detail =

            "ID Pemeriksaan : "
            + (p.getIdPemeriksaan() > 0
                ? p.getIdPemeriksaan()
                : "-")

            + "\nID Antrean : "
            + p.getIdAntrean()

            + "\nNomor Antrean : "
            + p.getNomorAntrean()

            + "\nID Kunjungan : "
            + p.getIdKunjungan()

            + "\nID Pasien : "
            + p.getIdPasien()

            + "\nNama Pasien : "
            + p.getNamaPasien()

            + "\nPoli : "
            + p.getNamaPoli()

            + "\nDokter : "
            + p.getNamaDokter()

            + "\nTanggal Kunjungan : "
            + p.getTanggalKunjungan()

            + "\nStatus Antrean : "
            + p.getNamaStatusAntrean()

            + "\nStatus Kunjungan : "
            + p.getStatusKunjungan()

            + "\nStatus Pemeriksaan : "
            + p.getStatusPemeriksaan()

            + "\nWaktu Dipanggil : "
            + p.getWaktuDipanggil()

            + "\nWaktu Mulai : "
            + p.getWaktuMulai()

            + "\nWaktu Selesai : "
            + p.getWaktuSelesai()

            + "\n\nCatatan Layanan:\n"
            + p.getCatatanLayanan();

        JTextArea area = new JTextArea(
            detail,
            19,
            45
        );

        area.setEditable(false);

        area.setLineWrap(true);

        area.setWrapStyleWord(true);

        area.setCaretPosition(0);

        area.setFont(
            new Font(
                "SansSerif",
                Font.PLAIN,
                14
            )
        );

        JOptionPane.showMessageDialog(

            this,

            new JScrollPane(area),

            "Detail Pelayanan Pasien",

            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // =====================================
    // INPUT CATATAN LAYANAN
    // =====================================

    public String mintaCatatan(
        String judul,
        String catatanAwal
    ) {

        JTextArea area = new JTextArea(
            catatanAwal == null
                ? ""
                : catatanAwal,

            8,

            35
        );

        area.setLineWrap(true);

        area.setWrapStyleWord(true);

        int hasil = JOptionPane.showConfirmDialog(

            this,

            new JScrollPane(area),

            judul,

            JOptionPane.OK_CANCEL_OPTION,

            JOptionPane.PLAIN_MESSAGE
        );

        if (hasil != JOptionPane.OK_OPTION) {

            return null;
        }

        return area.getText().trim();
    }

    // =====================================
    // PILIH STATUS PEMERIKSAAN
    // =====================================

    public String pilihStatus() {

        String[] pilihan = {

            "Sedang Berlangsung",

            "Selesai"
        };

        Object hasil =
            JOptionPane.showInputDialog(

                this,

                "Pilih status pemeriksaan:",

                "Ubah Status Pemeriksaan",

                JOptionPane.QUESTION_MESSAGE,

                null,

                pilihan,

                pilihan[0]
            );

        return hasil == null
            ? null
            : hasil.toString();
    }

    // =====================================
    // PENGATURAN HAK AKSES
    // =====================================

    public void aturHakAkses(
        boolean bolehKelola
    ) {

        this.bolehKelola = bolehKelola;

        perbaruiTombol();
    }

    public boolean isBolehKelola() {

        return bolehKelola;
    }

    // =====================================
    // STATUS LOADING
    // =====================================

    public void setSedangMemuat(
        boolean sedangMemuat
    ) {

        this.sedangMemuat = sedangMemuat;

        if (sedangMemuat) {

            lblInformasi.setText(
                "Sedang memuat data pemeriksaan..."
            );
        }

        setCursor(

            Cursor.getPredefinedCursor(

                sedangMemuat

                    ? Cursor.WAIT_CURSOR

                    : Cursor.DEFAULT_CURSOR
            )
        );

        perbaruiTombol();
    }

    public boolean isSedangMemuat() {

        return sedangMemuat;
    }

    // =====================================
    // PENGATURAN TOMBOL OTOMATIS
    // =====================================

    private void perbaruiTombol() {

        boolean aktif = !sedangMemuat;

        Pemeriksaan p =
            getPemeriksaanTerpilih();

        Pemeriksaan terpilih =
            getDataTerpilih();

        boolean daftarAktif =
            !isTabRiwayat();

        btnMuat.setEnabled(aktif);

        btnRefresh.setEnabled(aktif);

        btnHariIni.setEnabled(aktif);

        btnSemuaTanggal.setEnabled(aktif);

        txtTanggal.setEnabled(aktif);

        tabPemeriksaan.setEnabled(aktif);

        btnDetail.setEnabled(

            aktif &&

            terpilih != null
        );

       btnMulai.setEnabled(

    aktif &&

    bolehKelola &&

    daftarAktif &&

    p != null &&

    p.bisaMulaiPemeriksaan()
);

        boolean bisaKelolaPemeriksaan =

            aktif &&

            bolehKelola &&

            daftarAktif &&

            p != null &&

            p.bisaSelesaikanPemeriksaan();

        btnUbahStatus.setEnabled(
            bisaKelolaPemeriksaan
        );

        btnSelesai.setEnabled(
            bisaKelolaPemeriksaan
        );
    }

    // =====================================
    // DIALOG KONFIRMASI
    // =====================================

    public boolean konfirmasi(String pesan) {

        return JOptionPane.showConfirmDialog(

            this,

            pesan,

            "Konfirmasi Pemeriksaan",

            JOptionPane.YES_NO_OPTION,

            JOptionPane.QUESTION_MESSAGE

        ) == JOptionPane.YES_OPTION;
    }

    // =====================================
    // DIALOG INFORMASI
    // =====================================

    public void tampilkanPesan(
        String pesan
    ) {

        JOptionPane.showMessageDialog(

            this,

            pesan,

            "Informasi Pemeriksaan",

            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // =====================================
    // DIALOG ERROR
    // =====================================

    public void tampilkanError(
        Exception e
    ) {

        String pesan =

            e == null

                ? "Terjadi kesalahan."

                : e.getMessage();

        lblInformasi.setText(pesan);

        JOptionPane.showMessageDialog(

            this,

            pesan,

            "Kesalahan",

            JOptionPane.ERROR_MESSAGE
        );
    }

    // =====================================
    // TANGGAL INDONESIA BARAT
    // =====================================

    private static String tanggalHariIni() {

        return LocalDate.now(

            ZoneId.of("Asia/Jakarta")

        ).toString();
    }

    // =====================================
    // GETTER FILTER
    // =====================================

    public String getTanggal() {

        return txtTanggal.getText().trim();
    }

    public boolean isTabRiwayat() {

        return tabPemeriksaan
            .getSelectedIndex() == 1;
    }

    public JTextField getTxtTanggal() {

        return txtTanggal;
    }

    public JTabbedPane getTabPemeriksaan() {

        return tabPemeriksaan;
    }

    // =====================================
    // GETTER TOMBOL
    // =====================================

    public JButton getBtnHariIni() {

        return btnHariIni;
    }

    public JButton getBtnSemuaTanggal() {

        return btnSemuaTanggal;
    }

    public JButton getBtnMuat() {

        return btnMuat;
    }

    public JButton getBtnRefresh() {

        return btnRefresh;
    }

    public JButton getBtnDetail() {

        return btnDetail;
    }

    public JButton getBtnMulai() {

        return btnMulai;
    }

    public JButton getBtnUbahStatus() {

        return btnUbahStatus;
    }

    public JButton getBtnSelesai() {

        return btnSelesai;
    }
}
