package com.example.absensipegawaikantordesa;

public class Pegawai {
    private String id, nama, nip, jabatan, no_hp;

    public Pegawai(String id, String nama, String nip, String jabatan, String no_hp) {
        this.id = id;
        this.nama = nama;
        this.nip = nip;
        this.jabatan = jabatan;
        this.no_hp = no_hp;
    }

    public String getId() { return id; }
    public String getNama() { return nama; }
    public String getNip() { return nip; }
    public String getJabatan() { return jabatan; }
    public String getNo_hp() { return no_hp; }
}
