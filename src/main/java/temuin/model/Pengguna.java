package temuin.model;

/** Abstract class: induk dari Mahasiswa dan Petugas. */
public abstract class Pengguna {
    private int idPengguna;
    private String nama;
    private String email;
    private String password;
    private String noHp;

    public Pengguna() { }

    public Pengguna(int idPengguna, String nama, String email, String password, String noHp) {
        this.idPengguna = idPengguna;
        this.nama = nama;
        this.email = email;
        this.password = password;
        this.noHp = noHp;
    }

    /** Method abstract: wajib diimplementasikan subclass. */
    public abstract String getRole();

    /** Method abstract: deskripsi hak akses tiap peran. */
    public abstract String getHakAkses();

    public int getIdPengguna()            { return idPengguna; }
    public void setIdPengguna(int id)     { this.idPengguna = id; }
    public String getNama()               { return nama; }
    public void setNama(String nama)      { this.nama = nama; }
    public String getEmail()              { return email; }
    public void setEmail(String email)    { this.email = email; }
    public String getPassword()           { return password; }
    public void setPassword(String p)     { this.password = p; }
    public String getNoHp()               { return noHp; }
    public void setNoHp(String noHp)      { this.noHp = noHp; }

    @Override
    public String toString() { return nama + " (" + getRole() + ")"; }
}
