package temuin.model;

public class Petugas extends Pengguna {
    public Petugas() { }

    public Petugas(int id, String nama, String email, String password, String noHp) {
        super(id, nama, email, password, noHp);
    }

    @Override
    public String getRole() { return "PETUGAS"; }

    @Override
    public String getHakAkses() {
        return "Mengelola semua laporan, kategori, lokasi, dan serah terima barang.";
    }
}
