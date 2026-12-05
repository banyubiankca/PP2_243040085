package inventaris;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class BarangTableModel extends AbstractTableModel {
    private final String[] kolom = {"Kode", "Nama", "Kategori", "Jumlah", "Harga", "Nilai Persediaan"};
    private List<Barang> data = new ArrayList<>();

    public void setData(List<Barang> barang) {
        data = new ArrayList<>(barang);
        fireTableDataChanged();
    }

    public Barang getBarang(int row) { return data.get(row); }
    @Override public int getRowCount() { return data.size(); }
    @Override public int getColumnCount() { return kolom.length; }
    @Override public String getColumnName(int col) { return kolom[col]; }

    @Override
    public Object getValueAt(int row, int col) {
        Barang b = data.get(row);
        return switch (col) {
            case 0 -> b.getKode();
            case 1 -> b.getNama();
            case 2 -> b.getKategori();
            case 3 -> b.getJumlah();
            case 4 -> String.format("%,.2f", b.getHarga());
            case 5 -> String.format("%,.2f", b.getPersediaan());
            default -> null;
        };
    }
}
