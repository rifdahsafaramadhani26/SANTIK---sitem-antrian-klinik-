package view.pasien;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import java.awt.*;
import java.time.LocalDate;
import java.util.concurrent.ExecutionException;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import api.PasienApi;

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

        // =====================================================
        // KERANGKA HALAMAN DATA PASIEN - UI ONLY
        // =====================================================
        setLayout(new BorderLayout(0, 16));
        setBackground(new Color(242, 248, 248));
        setBorder(BorderFactory.createEmptyBorder(22, 24, 20, 24));

        // HEADER HALAMAN
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel judulPanel = new JPanel();
        judulPanel.setOpaque(false);
        judulPanel.setLayout(new BoxLayout(judulPanel, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Data Pasien");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 27));
        judul.setForeground(new Color(27, 69, 72));
        judul.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subjudul = new JLabel(
            "Kelola informasi dan identitas pasien yang terdaftar di SANTIK."
        );
        subjudul.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subjudul.setForeground(new Color(105, 126, 132));
        subjudul.setAlignmentX(Component.LEFT_ALIGNMENT);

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
        // TABEL DAN PENCARIAN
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

        JLabel labelCari = new JLabel("Cari pasien");
        labelCari.setFont(new Font("Segoe UI", Font.BOLD, 13));
        labelCari.setForeground(new Color(48, 70, 75));

        JLabel petunjukCari = new JLabel("Masukkan nama, nomor rekam medis, atau kata kunci.");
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

        // MODEL DAN TABEL TETAP SAMA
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
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelPasien = new JTable(model);
        tabelPasien.setRowHeight(39);
        tabelPasien.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabelPasien.setForeground(new Color(48, 65, 70));
        tabelPasien.setBackground(Color.WHITE);
        tabelPasien.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelPasien.setSelectionBackground(new Color(218, 241, 235));
        tabelPasien.setSelectionForeground(new Color(27, 69, 72));
        tabelPasien.setGridColor(new Color(231, 238, 238));
        tabelPasien.setShowVerticalLines(false);
        tabelPasien.setShowHorizontalLines(true);
        tabelPasien.setFillsViewportHeight(true);
        tabelPasien.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader headerTabel = tabelPasien.getTableHeader();
        headerTabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        headerTabel.setForeground(new Color(45, 76, 78));
        headerTabel.setBackground(new Color(229, 243, 240));
        headerTabel.setPreferredSize(new Dimension(0, 43));
        headerTabel.setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(tabelPasien);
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
        JPanel panelPagination = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        panelPagination.setOpaque(false);

        btnSebelumnya = new JButton("Sebelumnya");
        btnBerikutnya = new JButton("Berikutnya");
        lblHalaman = new JLabel("Halaman 1");

        aturTombolUI(btnSebelumnya, new Color(235, 244, 243), new Color(45, 83, 82));
        aturTombolUI(btnBerikutnya, new Color(20, 125, 115), Color.WHITE);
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
        JPanel panelBawah = buatKartuUI(new FlowLayout(FlowLayout.RIGHT, 9, 8));
        panelBawah.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(222, 234, 233), 1, true),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        btnTambah = new JButton("Tambah Pasien");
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
        btnCari.addActionListener(e -> muatDataPasien(txtCari.getText().trim()));
        txtCari.addActionListener(e -> muatDataPasien(txtCari.getText().trim()));

        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            halamanSekarang = 1;
            muatDataPasien("");
        });

        btnTambah.addActionListener(e -> tampilkanFormTambah());
        btnDetail.addActionListener(e -> tampilkanDetailPasien());
        btnUbah.addActionListener(e -> tampilkanFormUbah());
        btnHapus.addActionListener(e -> tampilkanFormHapus());

        btnSebelumnya.addActionListener(e -> {
            if (halamanSekarang > 1) {
                halamanSekarang--;
                muatHalamanPasien();
            }
        });

        btnBerikutnya.addActionListener(e -> {
            halamanSekarang++;
            muatHalamanPasien();
        });

        lblHalaman.setText("Halaman 1");
        btnSebelumnya.setEnabled(false);
        btnBerikutnya.setEnabled(false);

        // Muat data saat halaman dibuka (perilaku asli).
        muatDataPasien("");
    }

    // Panel putih dengan bayangan lembut untuk membedakan kartu dari latar.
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
            BorderFactory.createEmptyBorder(9, 15, 9, 15)
        ));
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
