package view.dokter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import java.awt.*;
import java.util.concurrent.ExecutionException;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import api.DokterApi;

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

        // =====================================================
        // KERANGKA HALAMAN DATA DOKTER - UI ONLY
        // =====================================================
        setLayout(new BorderLayout(0, 16));
        setBackground(new Color(242, 248, 248));
        setBorder(BorderFactory.createEmptyBorder(22, 24, 20, 24));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel judulPanel = new JPanel();
        judulPanel.setOpaque(false);
        judulPanel.setLayout(new BoxLayout(judulPanel, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Data Dokter");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 27));
        judul.setForeground(new Color(27, 69, 72));

        JLabel subjudul = new JLabel(
            "Kelola informasi dokter, nomor SIP, spesialisasi, dan status praktik."
        );
        subjudul.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subjudul.setForeground(new Color(105, 126, 132));

        judulPanel.add(judul);
        judulPanel.add(Box.createVerticalStrut(4));
        judulPanel.add(subjudul);
        header.add(judulPanel, BorderLayout.WEST);

        JLabel penanda = new JLabel("  DATA MASTER  ");
        penanda.setFont(new Font("Segoe UI", Font.BOLD, 11));
        penanda.setForeground(new Color(17, 105, 96));
        penanda.setOpaque(true);
        penanda.setBackground(new Color(218, 241, 235));
        penanda.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(190, 225, 216), 1, true),
            BorderFactory.createEmptyBorder(7, 9, 7, 9)
        ));
        header.add(penanda, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // =====================================================
        // AREA PENCARIAN
        // =====================================================
        JPanel areaTengah = new JPanel(new BorderLayout(0, 12));
        areaTengah.setOpaque(false);

        JPanel panelAtas = buatKartuUI(new BorderLayout(12, 0));
        panelAtas.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(222, 234, 233), 1, true),
            BorderFactory.createEmptyBorder(13, 17, 13, 17)
        ));

        JPanel infoCari = new JPanel();
        infoCari.setOpaque(false);
        infoCari.setLayout(new BoxLayout(infoCari, BoxLayout.Y_AXIS));

        JLabel labelCari = new JLabel("Cari dokter");
        labelCari.setFont(new Font("Segoe UI", Font.BOLD, 13));
        labelCari.setForeground(new Color(48, 70, 75));

        JLabel petunjukCari = new JLabel(
            "Cari berdasarkan nama dokter, nomor SIP, atau spesialisasi."
        );
        petunjukCari.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        petunjukCari.setForeground(new Color(120, 137, 142));

        infoCari.add(labelCari);
        infoCari.add(Box.createVerticalStrut(3));
        infoCari.add(petunjukCari);

        JPanel inputCari = new JPanel(new BorderLayout(8, 0));
        inputCari.setOpaque(false);

        txtCari = new JTextField(22);
        txtCari.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtCari.setForeground(new Color(42, 57, 65));
        txtCari.setBackground(Color.WHITE);
        txtCari.setPreferredSize(new Dimension(260, 40));
        txtCari.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(210, 226, 226), 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        btnCari = new JButton("Cari");
        aturTombolUI(btnCari, new Color(20, 125, 115), Color.WHITE);
        btnCari.setPreferredSize(new Dimension(90, 40));

        inputCari.add(txtCari, BorderLayout.CENTER);
        inputCari.add(btnCari, BorderLayout.EAST);

        panelAtas.add(infoCari, BorderLayout.CENTER);
        panelAtas.add(inputCari, BorderLayout.EAST);

        // =====================================================
        // MODEL DAN TABEL - STRUKTUR DATA TETAP SAMA
        // =====================================================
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
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelDokter = new JTable(model);
        tabelDokter.setRowHeight(40);
        tabelDokter.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabelDokter.setForeground(new Color(48, 65, 70));
        tabelDokter.setBackground(Color.WHITE);
        tabelDokter.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelDokter.setSelectionBackground(new Color(218, 241, 235));
        tabelDokter.setSelectionForeground(new Color(27, 69, 72));
        tabelDokter.setGridColor(new Color(231, 238, 238));
        tabelDokter.setShowVerticalLines(false);
        tabelDokter.setShowHorizontalLines(true);
        tabelDokter.setFillsViewportHeight(true);
        tabelDokter.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader headerTabel = tabelDokter.getTableHeader();
        headerTabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        headerTabel.setForeground(new Color(45, 76, 78));
        headerTabel.setBackground(new Color(229, 243, 240));
        headerTabel.setPreferredSize(new Dimension(0, 43));
        headerTabel.setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(tabelDokter);
        // Area tabel dibuat cukup tinggi agar sekitar 4-5 baris data terlihat.
        scrollPane.setPreferredSize(new Dimension(1200, 350));
        scrollPane.setMinimumSize(new Dimension(400, 290));
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JPanel panelTabel = buatKartuUI(new BorderLayout());
        panelTabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(222, 234, 233), 1, true),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        panelTabel.add(scrollPane, BorderLayout.CENTER);
        panelTabel.setMinimumSize(new Dimension(400, 290));

        // PAGINATION
        JPanel panelPagination = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 12, 8)
        );
        panelPagination.setOpaque(false);

        btnSebelumnya = new JButton("Sebelumnya");
        btnBerikutnya = new JButton("Berikutnya");
        lblHalaman = new JLabel("Halaman 1");

        aturTombolUI(
            btnSebelumnya,
            new Color(235, 244, 243),
            new Color(45, 83, 82)
        );
        aturTombolUI(
            btnBerikutnya,
            new Color(20, 125, 115),
            Color.WHITE
        );

        lblHalaman.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblHalaman.setForeground(new Color(77, 100, 104));

        panelPagination.add(btnSebelumnya);
        panelPagination.add(lblHalaman);
        panelPagination.add(btnBerikutnya);

        JPanel areaTabel = new JPanel(new BorderLayout(0, 4));
        areaTabel.setOpaque(false);
        areaTabel.add(panelTabel, BorderLayout.CENTER);
        areaTabel.add(panelPagination, BorderLayout.SOUTH);

        areaTengah.add(panelAtas, BorderLayout.NORTH);
        areaTengah.add(areaTabel, BorderLayout.CENTER);

        add(areaTengah, BorderLayout.CENTER);

        // =====================================================
        // TOMBOL AKSI
        // =====================================================
        JPanel panelBawah = buatKartuUI(
            new FlowLayout(FlowLayout.RIGHT, 9, 8)
        );
        panelBawah.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(222, 234, 233), 1, true),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        btnTambah = new JButton("Tambah Dokter");
        btnDetail = new JButton("Detail");
        btnUbah = new JButton("Ubah");
        btnHapus = new JButton("Hapus");
        btnRefresh = new JButton("Refresh");

        aturTombolUI(btnTambah, new Color(20, 125, 115), Color.WHITE);
        aturTombolUI(btnDetail, new Color(229, 242, 240), new Color(35, 91, 86));
        aturTombolUI(btnUbah, new Color(226, 237, 250), new Color(45, 91, 150));
        aturTombolUI(btnHapus, new Color(251, 232, 231), new Color(174, 65, 62));
        aturTombolUI(btnRefresh, new Color(239, 244, 246), new Color(72, 91, 99));

        panelBawah.add(btnTambah);
        panelBawah.add(btnDetail);
        panelBawah.add(btnUbah);
        panelBawah.add(btnHapus);
        panelBawah.add(btnRefresh);

        add(panelBawah, BorderLayout.SOUTH);

        // =====================================================
        // EVENT TOMBOL - LOGIKA ASLI DIPERTAHANKAN
        // =====================================================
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

        btnTambah.addActionListener(e -> tampilkanFormTambah());
        btnDetail.addActionListener(e -> tampilkanDetailDokter());
        btnUbah.addActionListener(e -> tampilkanFormUbah());
        btnHapus.addActionListener(e -> tampilkanFormHapus());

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

        // Muat data awal seperti perilaku sebelumnya.
        muatDataDokter("");
    }

    // Panel card dengan bayangan lembut.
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
                g2.fillRoundRect(
                    3, 5, getWidth() - 7, getHeight() - 7, 18, 18
                );
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(
                    0, 0, getWidth() - 8, getHeight() - 10, 18, 18
                );
                g2.setColor(new Color(224, 235, 234));
                g2.drawRoundRect(
                    0, 0, getWidth() - 8, getHeight() - 10, 18, 18
                );
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        return panel;
    }

    private void aturTombolUI(
        JButton tombol,
        Color latar,
        Color teks
    ) {
        tombol.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tombol.setForeground(teks);
        tombol.setBackground(latar);
        tombol.setFocusPainted(false);
        tombol.setBorderPainted(false);
        tombol.setOpaque(true);
        tombol.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tombol.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(220, 232, 231), 1, true
            ),
            BorderFactory.createEmptyBorder(9, 15, 9, 15)
        ));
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

    if (e == null) {
        return "Terjadi kesalahan yang tidak diketahui.";
    }

    return e.getMessage() != null
        ? e.getMessage()
        : e.toString();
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
