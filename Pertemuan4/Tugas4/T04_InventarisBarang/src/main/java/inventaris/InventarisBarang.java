package inventaris;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.Collections;

public class InventarisBarang extends JFrame {
    private JTextField txtKode, txtNama, txtJumlah, txtHarga, txtCari;
    private JComboBox<String> cmbKategori;
    private JTable tabel;
    private final BarangTableModel model = new BarangTableModel();
    private final BarangDAO dao = new BarangDAO();

    public InventarisBarang() {
        setTitle("Aplikasi Inventaris Barang - Tugas 4 JDBC");
        setSize(1000, 700);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        buatTampilan();
        refreshTabel();
    }

    private void buatTampilan() {
        JPanel utama = new JPanel(new BorderLayout(10, 15));
        utama.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel judul = new JLabel("APLIKASI INVENTARIS BARANG", SwingConstants.CENTER);
        judul.setFont(new Font("Arial", Font.BOLD, 24));
        utama.add(judul, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Form Data Barang"));
        txtKode = new JTextField();
        txtNama = new JTextField();
        txtJumlah = new JTextField();
        txtHarga = new JTextField();
        cmbKategori = new JComboBox<>(new String[]{"Elektronik", "Alat Tulis", "Perlengkapan"});
        form.add(new JLabel("Kode Barang")); form.add(txtKode);
        form.add(new JLabel("Nama Barang")); form.add(txtNama);
        form.add(new JLabel("Kategori")); form.add(cmbKategori);
        form.add(new JLabel("Jumlah")); form.add(txtJumlah);
        form.add(new JLabel("Harga")); form.add(txtHarga);

        JButton tambah = new JButton("Tambah");
        JButton ubah = new JButton("Ubah");
        JButton hapus = new JButton("Hapus");
        JButton bersihkan = new JButton("Bersihkan");
        JPanel tombol = new JPanel(new FlowLayout());
        tombol.add(tambah); tombol.add(ubah); tombol.add(hapus); tombol.add(bersihkan);

        JPanel formAtas = new JPanel(new BorderLayout(5, 5));
        formAtas.add(form, BorderLayout.CENTER);
        formAtas.add(tombol, BorderLayout.SOUTH);

        txtCari = new JTextField(22);
        JButton cari = new JButton("Cari Kode/Nama");
        JButton semua = new JButton("Tampilkan Semua");
        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelCari.setBorder(BorderFactory.createTitledBorder("Pencarian Barang"));
        panelCari.add(new JLabel("Kata kunci:"));
        panelCari.add(txtCari); panelCari.add(cari); panelCari.add(semua);

        JPanel panelAtas = new JPanel(new BorderLayout(5, 5));
        panelAtas.add(formAtas, BorderLayout.CENTER);
        panelAtas.add(panelCari, BorderLayout.SOUTH);

        tabel = new JTable(model);
        tabel.setRowHeight(28);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JPanel isi = new JPanel(new BorderLayout(10, 10));
        isi.add(panelAtas, BorderLayout.NORTH);
        isi.add(new JScrollPane(tabel), BorderLayout.CENTER);
        utama.add(isi, BorderLayout.CENTER);
        setContentPane(utama);

        tambah.addActionListener(e -> tambahBarang());
        ubah.addActionListener(e -> ubahBarang());
        hapus.addActionListener(e -> hapusBarang());
        bersihkan.addActionListener(e -> bersihkanForm());
        cari.addActionListener(e -> cariBarang());
        txtCari.addActionListener(e -> cariBarang());
        semua.addActionListener(e -> { txtCari.setText(""); refreshTabel(); });

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabel.getSelectedRow() >= 0) {
                Barang b = model.getBarang(tabel.convertRowIndexToModel(tabel.getSelectedRow()));
                txtKode.setText(b.getKode());
                txtNama.setText(b.getNama());
                cmbKategori.setSelectedItem(b.getKategori());
                txtJumlah.setText(String.valueOf(b.getJumlah()));
                txtHarga.setText(String.valueOf(b.getHarga()));
            }
        });
    }

    private Barang ambilDataForm() {
        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        String jumlahText = txtJumlah.getText().trim();
        String hargaText = txtHarga.getText().trim();

        if (kode.isEmpty() || nama.isEmpty())
            throw new IllegalArgumentException("Kode dan nama barang tidak boleh kosong!");
        if (kode.length() > 20)
            throw new IllegalArgumentException("Kode maksimal 20 karakter.");
        if (!jumlahText.matches("\\d+"))
            throw new IllegalArgumentException("Jumlah harus berupa angka bulat >= 0!");
        if (!hargaText.matches("\\d+(\\.\\d{1,2})?"))
            throw new IllegalArgumentException("Harga harus angka >= 0 dengan maksimal 2 desimal!");

        int jumlah = Integer.parseInt(jumlahText);
        double harga = Double.parseDouble(hargaText);
        if (!Double.isFinite(harga)) throw new IllegalArgumentException("Harga tidak valid!");
        return new Barang(kode, nama, (String)cmbKategori.getSelectedItem(), jumlah, harga);
    }

    private void tambahBarang() {
        try {
            if (dao.insert(ambilDataForm())) {
                refreshTabel(); bersihkanForm();
                JOptionPane.showMessageDialog(this, "Barang berhasil ditambahkan!");
            } else JOptionPane.showMessageDialog(this, "Data tidak berhasil ditambahkan.");
        } catch (SQLException ex) {
            errorDb("Gagal menambahkan barang. Periksa kemungkinan kode duplikat.", ex);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void ubahBarang() {
        if (tabel.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris barang yang ingin diubah!");
            return;
        }
        try {
            if (dao.update(ambilDataForm())) {
                refreshTabel(); bersihkanForm();
                JOptionPane.showMessageDialog(this, "Data barang berhasil diubah!");
            } else JOptionPane.showMessageDialog(this, "Data tidak ditemukan.");
        } catch (SQLException ex) {
            errorDb("Gagal mengubah data barang.", ex);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void hapusBarang() {
        if (tabel.getSelectedRow() < 0) {
            JOptionPane.showMessageDialog(this, "Pilih baris barang yang ingin dihapus!");
            return;
        }
        int row = tabel.convertRowIndexToModel(tabel.getSelectedRow());
        String kode = model.getBarang(row).getKode();
        int pilih = JOptionPane.showConfirmDialog(this,
            "Apakah Anda yakin ingin menghapus barang " + kode + "?",
            "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (pilih == JOptionPane.YES_OPTION) {
            try {
                if (dao.delete(kode)) {
                    refreshTabel(); bersihkanForm();
                    JOptionPane.showMessageDialog(this, "Barang berhasil dihapus!");
                } else JOptionPane.showMessageDialog(this, "Data tidak ditemukan.");
            } catch (SQLException ex) {
                errorDb("Gagal menghapus data barang.", ex);
            }
        }
    }

    private void cariBarang() {
        try {
            model.setData(dao.search(txtCari.getText().trim()));
        } catch (SQLException ex) {
            errorDb("Pencarian gagal.", ex);
        }
    }

    private void refreshTabel() {
        try {
            model.setData(dao.getAll());
        } catch (SQLException ex) {
            model.setData(Collections.emptyList());
            errorDb("Gagal memuat data dari database.", ex);
        }
    }

    private void errorDb(String pesan, SQLException ex) {
        JOptionPane.showMessageDialog(this, pesan + "\nDetail: " + ex.getMessage(),
            "Kesalahan Database", JOptionPane.ERROR_MESSAGE);
    }

    private void bersihkanForm() {
        tabel.clearSelection();
        txtKode.setText(""); txtNama.setText("");
        txtJumlah.setText(""); txtHarga.setText("");
        cmbKategori.setSelectedIndex(0);
        txtKode.requestFocus();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new InventarisBarang().setVisible(true));
    }
}