package temuin.util;

import temuin.model.Pengguna;

/** Menyimpan pengguna yang sedang login. */
public class Sesi {
    private static Pengguna penggunaAktif;

    private Sesi() { }

    public static Pengguna getPenggunaAktif()           { return penggunaAktif; }
    public static void setPenggunaAktif(Pengguna p)     { penggunaAktif = p; }
    public static boolean isPetugas() {
        return penggunaAktif != null && "PETUGAS".equals(penggunaAktif.getRole());
    }
}
