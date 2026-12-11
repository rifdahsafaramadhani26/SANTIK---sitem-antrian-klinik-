package view.poli;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import java.awt.*;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

import api.PoliApi;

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

        // =====================================================
        // HALAMAN DATA POLI - REDESAIN UI SAJA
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

        JLabel judul = new JLabel("Data Poli");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 27));
        judul.setForeground(new Color(27, 69, 72));

        JLabel subjudul = new JLabel(
            "Kelola informasi poli dan status layanan klinik."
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
            BorderFactory.createLineBorder(
                new Color(190, 225, 216), 1, true
            ),
            BorderFactory.createEmptyBorder(7, 9, 7, 9)
        ));
        header.add(penanda, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // AREA TENGAH
        JPanel areaTengah = new JPanel(new BorderLayout(0, 12));
        areaTengah.setOpaque(false);

        // CARD PENCARIAN
        JPanel panelAtas = buatKartuUI(new BorderLayout(12, 0));
        panelAtas.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(222, 234, 233), 1, true
            ),
            BorderFactory.createEmptyBorder(13, 17, 13, 17)
        ));

        JPanel infoCari = new JPanel();
        infoCari.setOpaque(false);
        infoCari.setLayout(new BoxLayout(infoCari, BoxLayout.Y_AXIS));

        JLabel labelCari = new JLabel("Cari poli");
        labelCari.setFont(new Font("Segoe UI", Font.BOLD, 13));
        labelCari.setForeground(new Color(48, 70, 75));

        JLabel petunjukCari = new JLabel(
            "Masukkan kode poli, nama poli, atau kata kunci."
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
            BorderFactory.createLineBorder(
                new Color(210, 226, 226), 1, true
            ),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        btnCari = new JButton("Cari");
        aturTombolUI(btnCari, new Color(20, 125, 115), Color.WHITE);
        btnCari.setPreferredSize(new Dimension(90, 40));

        inputCari.add(txtCari, BorderLayout.CENTER);
        inputCari.add(btnCari, BorderLayout.EAST);

        panelAtas.add(infoCari, BorderLayout.CENTER);
        panelAtas.add(inputCari, BorderLayout.EAST);

        // MODEL TABEL DIPERTAHANKAN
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
        tabelPoli.setRowHeight(40);
        tabelPoli.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabelPoli.setForeground(new Color(48, 65, 70));
        tabelPoli.setBackground(Color.WHITE);
        tabelPoli.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelPoli.setSelectionBackground(new Color(218, 241, 235));
        tabelPoli.setSelectionForeground(new Color(27, 69, 72));
        tabelPoli.setGridColor(new Color(231, 238, 238));
        tabelPoli.setShowVerticalLines(false);
        tabelPoli.setShowHorizontalLines(true);
        tabelPoli.setFillsViewportHeight(true);
        tabelPoli.setIntercellSpacing(new Dimension(0, 1));

        JTableHeader headerTabel = tabelPoli.getTableHeader();
        headerTabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        headerTabel.setForeground(new Color(45, 76, 78));
        headerTabel.setBackground(new Color(229, 243, 240));
        headerTabel.setPreferredSize(new Dimension(0, 43));
        headerTabel.setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(tabelPoli);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JPanel panelTabel = buatKartuUI(new BorderLayout());
        panelTabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(222, 234, 233), 1, true
            ),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        panelTabel.add(scrollPane, BorderLayout.CENTER);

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

        // TOMBOL AKSI
        JPanel panelBawah = buatKartuUI(
            new FlowLayout(FlowLayout.RIGHT, 9, 8)
        );
        panelBawah.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(222, 234, 233), 1, true
            ),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        btnTambah = new JButton("Tambah Poli");
        btnDetail = new JButton("Detail");
        btnUbah = new JButton("Ubah");
        btnHapus = new JButton("Hapus");
        btnRefresh = new JButton("Refresh");

        aturTombolUI(btnTambah, new Color(20, 125, 115), Color.WHITE);
        aturTombolUI(
            btnDetail,
            new Color(229, 242, 240),
            new Color(35, 91, 86)
        );
        aturTombolUI(
            btnUbah,
            new Color(226, 237, 250),
            new Color(45, 91, 150)
        );
        aturTombolUI(
            btnHapus,
            new Color(251, 232, 231),
            new Color(174, 65, 62)
        );
        aturTombolUI(
            btnRefresh,
            new Color(239, 244, 246),
            new Color(72, 91, 99)
        );

        panelBawah.add(btnTambah);
        panelBawah.add(btnDetail);
        panelBawah.add(btnUbah);
        panelBawah.add(btnHapus);
        panelBawah.add(btnRefresh);

        add(panelBawah, BorderLayout.SOUTH);

        // Listener tidak ditambahkan/diubah di sini.
        // Aksi tombol dan getter tetap mengikuti implementasi asli.
        btnSebelumnya.setEnabled(false);
        btnBerikutnya.setEnabled(false);

        muatDataPoli("");
    }

    // Card putih dengan efek bayangan lembut.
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
        tombol.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );
        tombol.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(220, 232, 231), 1, true
            ),
            BorderFactory.createEmptyBorder(9, 15, 9, 15)
        ));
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
