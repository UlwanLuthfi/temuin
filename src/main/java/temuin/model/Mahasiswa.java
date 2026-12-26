package temuin.model;

public class Mahasiswa extends Pengguna {
    public Mahasiswa() { }

    public Mahasiswa(int id, String nama, String email, String password, String noHp) {
        super(id, nama, email, password, noHp);
    }

    @Override
    public String getRole() { return "MAHASISWA"; }

    @Override
    public String getHakAkses() {
        return "Membuat laporan, serta mengubah/menghapus laporan milik sendiri.";
    }
}
