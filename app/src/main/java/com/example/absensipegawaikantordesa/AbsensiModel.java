package com.example.absensipegawaikantordesa;

public class AbsensiModel {
    private String nip;
    private String nama;
    private String tanggal;
    private String waktu;
    private String lokasi;
    private String keterangan;
    private String kodeQr;

    public AbsensiModel(String nip, String nama, String tanggal, String waktu, String lokasi, String keterangan, String kodeQr) {
        this.nip = nip;
        this.nama = nama;
        this.tanggal = tanggal;
        this.waktu = waktu;
        this.lokasi = lokasi;
        this.keterangan = keterangan;
        this.kodeQr = kodeQr;
    }

    // Getter
    public String getNip() {
        return nip;
    }

    public String getNama() {
        return nama;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getWaktu() {
        return waktu;
    }

    public String getLokasi() {
        return lokasi;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public String getKodeQr() {
        return kodeQr;
    }
}
