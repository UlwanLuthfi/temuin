package temuin.model;

import java.time.LocalDate;

public class Laporan {
    private int idLaporan;
    private int idPengguna;
    private int idKategori;
    private int idLokasi;
    private String jenis;       // HILANG / TEMUAN
    private String namaBarang;
    private String deskripsi;
    private LocalDate tanggal;
    private String fotoPath;
    private String status;      // DILAPORKAN / DITEMUKAN / DISERAHKAN

    public Laporan() { }

    public Laporan(int idLaporan, int idPengguna, int idKategori, int idLokasi, String jenis,
                   String namaBarang, String deskripsi, LocalDate tanggal, String fotoPath, String status) {
        this.idLaporan = idLaporan;
        this.idPengguna = idPengguna;
        this.idKategori = idKategori;
        this.idLokasi = idLokasi;
        this.jenis = jenis;
        this.namaBarang = namaBarang;
        this.deskripsi = deskripsi;
        this.tanggal = tanggal;
        this.fotoPath = fotoPath;
        this.status = status;
    }

    public int getIdLaporan()               { return idLaporan; }
    public void setIdLaporan(int v)         { this.idLaporan = v; }
    public int getIdPengguna()              { return idPengguna; }
    public void setIdPengguna(int v)        { this.idPengguna = v; }
    public int getIdKategori()              { return idKategori; }
    public void setIdKategori(int v)        { this.idKategori = v; }
    public int getIdLokasi()                { return idLokasi; }
    public void setIdLokasi(int v)          { this.idLokasi = v; }
    public String getJenis()                { return jenis; }
    public void setJenis(String v)          { this.jenis = v; }
    public String getNamaBarang()           { return namaBarang; }
    public void setNamaBarang(String v)     { this.namaBarang = v; }
    public String getDeskripsi()            { return deskripsi; }
    public void setDeskripsi(String v)      { this.deskripsi = v; }
    public LocalDate getTanggal()           { return tanggal; }
    public void setTanggal(LocalDate v)     { this.tanggal = v; }
    public String getFotoPath()             { return fotoPath; }
    public void setFotoPath(String v)       { this.fotoPath = v; }
    public String getStatus()               { return status; }
    public void setStatus(String v)         { this.status = v; }
}
