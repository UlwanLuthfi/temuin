package temuin.model;

import java.time.LocalDate;

public class SerahTerima {
    private int idSerahTerima;
    private int idLaporan;
    private int idPetugas;
    private String namaPenerima;
    private LocalDate tanggalSerah;
    private String catatan;

    public SerahTerima() { }

    public SerahTerima(int idSerahTerima, int idLaporan, int idPetugas,
                       String namaPenerima, LocalDate tanggalSerah, String catatan) {
        this.idSerahTerima = idSerahTerima;
        this.idLaporan = idLaporan;
        this.idPetugas = idPetugas;
        this.namaPenerima = namaPenerima;
        this.tanggalSerah = tanggalSerah;
        this.catatan = catatan;
    }

    public int getIdSerahTerima()               { return idSerahTerima; }
    public void setIdSerahTerima(int v)         { this.idSerahTerima = v; }
    public int getIdLaporan()                   { return idLaporan; }
    public void setIdLaporan(int v)             { this.idLaporan = v; }
    public int getIdPetugas()                   { return idPetugas; }
    public void setIdPetugas(int v)             { this.idPetugas = v; }
    public String getNamaPenerima()             { return namaPenerima; }
    public void setNamaPenerima(String v)       { this.namaPenerima = v; }
    public LocalDate getTanggalSerah()          { return tanggalSerah; }
    public void setTanggalSerah(LocalDate v)    { this.tanggalSerah = v; }
    public String getCatatan()                  { return catatan; }
    public void setCatatan(String v)            { this.catatan = v; }
}
