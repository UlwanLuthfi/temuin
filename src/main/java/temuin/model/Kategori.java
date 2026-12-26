package temuin.model;

public class Kategori {
    private int idKategori;
    private String namaKategori;

    public Kategori() { }

    public Kategori(int idKategori, String namaKategori) {
        this.idKategori = idKategori;
        this.namaKategori = namaKategori;
    }

    public int getIdKategori()                 { return idKategori; }
    public void setIdKategori(int id)          { this.idKategori = id; }
    public String getNamaKategori()            { return namaKategori; }
    public void setNamaKategori(String nama)   { this.namaKategori = nama; }

    /** Dipakai JComboBox untuk menampilkan nama. */
    @Override
    public String toString() { return namaKategori; }
}
