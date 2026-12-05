
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;

public class InventarisBarang extends JFrame {

    private JTextField txtKode, txtNama, txtJumlah, txtHarga;
    private JComboBox<String> cmbKategori;
    private JTable tabel;
    private BarangTableModel model;

    public InventarisBarang() {
        setTitle("Aplikasi Inventaris Barang");
        setSize(1000, 700);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        model = new BarangTableModel();
        isiDataAwal();

        buatTampilan();
    }

    // Membuat tampilan aplikasi
    private void buatTampilan() {

        // Panel utama
        JPanel panelUtama = new JPanel(new BorderLayout(10, 15));
        panelUtama.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        // Judul aplikasi
        JLabel judul = new JLabel(
                "APLIKASI INVENTARIS BARANG",
                SwingConstants.CENTER
        );

        judul.setFont(new Font("Arial", Font.BOLD, 24));
        judul.setBorder(
                BorderFactory.createEmptyBorder(5, 5, 15, 5)
        );

        panelUtama.add(judul, BorderLayout.NORTH);

        // Form input barang
        JPanel panelForm = new JPanel(new GridLayout(5, 2, 10, 10));

        panelForm.setBorder(
                BorderFactory.createTitledBorder("Form Data Barang")
        );

        txtKode = new JTextField();
        txtNama = new JTextField();
        txtJumlah = new JTextField();
        txtHarga = new JTextField();

        cmbKategori = new JComboBox<>(new String[]{
            "Elektronik",
            "Alat Tulis",
            "Perlengkapan"
        });

        panelForm.add(new JLabel("Kode Barang"));
        panelForm.add(txtKode);

        panelForm.add(new JLabel("Nama Barang"));
        panelForm.add(txtNama);

        panelForm.add(new JLabel("Kategori"));
        panelForm.add(cmbKategori);

        panelForm.add(new JLabel("Jumlah"));
        panelForm.add(txtJumlah);

        panelForm.add(new JLabel("Harga"));
        panelForm.add(txtHarga);

        // Tombol aksi
        JButton btnTambah = new JButton("Tambah");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan");

        JPanel panelTombol = new JPanel(new FlowLayout());

        panelTombol.add(btnTambah);
        panelTombol.add(btnUbah);
        panelTombol.add(btnHapus);
        panelTombol.add(btnBersihkan);

        // Panel form dan tombol
        JPanel panelAtas = new JPanel(new BorderLayout(5, 5));

        panelAtas.add(panelForm, BorderLayout.CENTER);
        panelAtas.add(panelTombol, BorderLayout.SOUTH);

        // Membuat tabel
        tabel = new JTable(model);

        tabel.setRowHeight(28);
        tabel.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tabel.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JScrollPane scrollPane = new JScrollPane(tabel);

        // Mengatur posisi form dan tabel
        JPanel panelIsi = new JPanel(new BorderLayout(10, 10));

        panelIsi.add(panelAtas, BorderLayout.NORTH);
        panelIsi.add(scrollPane, BorderLayout.CENTER);

        panelUtama.add(panelIsi, BorderLayout.CENTER);

        setContentPane(panelUtama);

        // Event tombol
        btnTambah.addActionListener(e -> tambahBarang());
        btnUbah.addActionListener(e -> ubahBarang());
        btnHapus.addActionListener(e -> hapusBarang());
        btnBersihkan.addActionListener(e -> bersihkanForm());

        // Memilih baris tabel untuk mengisi form
        tabel.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int baris = tabel.getSelectedRow();

                if (baris != -1) {

                    Barang b = model.getBarang(baris);

                    txtKode.setText(b.getKode());
                    txtNama.setText(b.getNama());

                    cmbKategori.setSelectedItem(
                            b.getKategori()
                    );

                    txtJumlah.setText(
                            String.valueOf(b.getJumlah())
                    );

                    txtHarga.setText(
                            String.valueOf(b.getHarga())
                    );
                }
            }
        });
    }

    // Mengambil dan memvalidasi data dari form
    private Barang ambilDataForm() {

        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        String kategori = (String) cmbKategori.getSelectedItem();

        if (kode.isEmpty() || nama.isEmpty()) {
            throw new IllegalArgumentException(
                    "Kode dan nama barang tidak boleh kosong!"
            );
        }

        if (!txtJumlah.getText().trim().matches("\\d+")) {
            throw new IllegalArgumentException(
                    "Jumlah harus berupa angka bulat >= 0!"
            );
        }

        if (!txtHarga.getText().trim().matches("\\d+(\\.\\d+)?")) {
            throw new IllegalArgumentException(
                    "Harga harus berupa angka >= 0!"
            );
        }

        int jumlah = Integer.parseInt(
                txtJumlah.getText().trim()
        );

        double harga = Double.parseDouble(
                txtHarga.getText().trim()
        );

        if (!Double.isFinite(harga)) {
            throw new IllegalArgumentException(
                    "Harga tidak valid!"
            );
        }

        return new Barang(
                kode, nama, kategori, jumlah, harga
        );
    }

    // Menambahkan barang
    private void tambahBarang() {

        try {

            Barang b = ambilDataForm();

            if (model.kodeSudahAda(b.getKode(), -1)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Kode barang sudah digunakan!"
                );

                return;
            }

            model.tambahBarang(b);
            bersihkanForm();

            JOptionPane.showMessageDialog(
                    this,
                    "Barang berhasil ditambahkan!"
            );

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Jumlah atau harga terlalu besar!"
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage()
            );
        }
    }

    // Mengubah barang
    private void ubahBarang() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih baris barang yang ingin diubah!"
            );

            return;
        }

        try {

            Barang b = ambilDataForm();

            if (model.kodeSudahAda(b.getKode(), baris)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Kode barang sudah digunakan!"
                );

                return;
            }

            model.ubahBarang(baris, b);
            bersihkanForm();

            JOptionPane.showMessageDialog(
                    this,
                    "Data barang berhasil diubah!"
            );

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Jumlah atau harga terlalu besar!"
            );

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage()
            );
        }
    }

    // Menghapus barang
    private void hapusBarang() {

        int baris = tabel.getSelectedRow();

        if (baris == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih baris barang yang ingin dihapus!"
            );

            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus barang ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {

            model.hapusBarang(baris);
            bersihkanForm();

            JOptionPane.showMessageDialog(
                    this,
                    "Barang berhasil dihapus!"
            );
        }
    }

    // Membersihkan form
    private void bersihkanForm() {

        tabel.clearSelection();

        txtKode.setText("");
        txtNama.setText("");
        txtJumlah.setText("");
        txtHarga.setText("");

        cmbKategori.setSelectedIndex(0);

        txtKode.requestFocus();
    }

    // Data awal minimal 10 barang
    private void isiDataAwal() {

        model.tambahBarang(
                new Barang("B001", "Laptop", "Elektronik", 5, 7500000)
        );

        model.tambahBarang(
                new Barang("B002", "Mouse", "Elektronik", 10, 75000)
        );

        model.tambahBarang(
                new Barang("B003", "Keyboard", "Elektronik", 8, 150000)
        );

        model.tambahBarang(
                new Barang("B004", "Monitor", "Elektronik", 4, 1200000)
        );

        model.tambahBarang(
                new Barang("B005", "Buku Tulis", "Alat Tulis", 20, 5000)
        );

        model.tambahBarang(
                new Barang("B006", "Pulpen", "Alat Tulis", 30, 3000)
        );

        model.tambahBarang(
                new Barang("B007", "Pensil", "Alat Tulis", 25, 2500)
        );

        model.tambahBarang(
                new Barang("B008", "Meja", "Perlengkapan", 6, 450000)
        );

        model.tambahBarang(
                new Barang("B009", "Kursi", "Perlengkapan", 10, 200000)
        );

        model.tambahBarang(
                new Barang("B010", "Lemari", "Perlengkapan", 3, 1500000)
        );
    }

    // Menjalankan aplikasi
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new InventarisBarang().setVisible(true);
        });
    }
}

// Class Barang sebagai objek data
class Barang {

    private String kode;
    private String nama;
    private String kategori;
    private int jumlah;
    private double harga;

    public Barang(
            String kode,
            String nama,
            String kategori,
            int jumlah,
            double harga
    ) {

        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.jumlah = jumlah;
        this.harga = harga;
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public String getKategori() {
        return kategori;
    }

    public int getJumlah() {
        return jumlah;
    }

    public double getHarga() {
        return harga;
    }

    public double getPersediaan() {
        return jumlah * harga;
    }
}

// Class TableModel untuk mengatur data JTable
class BarangTableModel extends AbstractTableModel {

    private final String[] kolom = {
        "Kode",
        "Nama",
        "Kategori",
        "Jumlah",
        "Harga",
        "Nilai Persediaan"
    };

    private final List<Barang> daftarBarang = new ArrayList<>();

    @Override
    public int getRowCount() {
        return daftarBarang.size();
    }

    @Override
    public int getColumnCount() {
        return kolom.length;
    }

    @Override
    public String getColumnName(int column) {
        return kolom[column];
    }

    @Override
    public Object getValueAt(int baris, int kolom) {

        Barang b = daftarBarang.get(baris);

        switch (kolom) {

            case 0:
                return b.getKode();

            case 1:
                return b.getNama();

            case 2:
                return b.getKategori();

            case 3:
                return b.getJumlah();

            case 4:
                return String.format("%.2f", b.getHarga());

            case 5:
                return String.format("%.2f", b.getPersediaan());

            default:
                return null;
        }
    }

    public Barang getBarang(int baris) {
        return daftarBarang.get(baris);
    }

    // Menambahkan barang
    public void tambahBarang(Barang b) {

        daftarBarang.add(b);

        int baris = daftarBarang.size() - 1;

        fireTableRowsInserted(baris, baris);
    }

    // Mengubah barang
    public void ubahBarang(int baris, Barang b) {

        daftarBarang.set(baris, b);

        fireTableRowsUpdated(baris, baris);
    }

    // Menghapus barang
    public void hapusBarang(int baris) {

        daftarBarang.remove(baris);

        fireTableRowsDeleted(baris, baris);
    }

    // Memeriksa kode duplikat
    public boolean kodeSudahAda(
            String kode,
            int indeksDiabaikan
    ) {

        for (int i = 0; i < daftarBarang.size(); i++) {

            if (i != indeksDiabaikan
                    && daftarBarang.get(i).getKode().equalsIgnoreCase(kode)) {

                return true;
            }
        }

        return false;
    }
}
