package com.example.manajemenkost;

public class Pembayaran {
    private String id;
    private String idPenghuni;
    private String nama;
    private String nomorKamar;
    private String statusBayar;
    private String tanggal;

    public Pembayaran() {
    }

    // 🔥 WAJIB ADA INI
    public Pembayaran(String id, String idPenghuni, String nama, String nomorKamar, String statusBayar, String tanggal) {
        this.id = id;
        this.idPenghuni = idPenghuni;
        this.nama = nama;
        this.nomorKamar = nomorKamar;
        this.statusBayar = statusBayar;
        this.tanggal = tanggal;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getIdPenghuni() { return idPenghuni; }
    public void setIdPenghuni(String idPenghuni) { this.idPenghuni = idPenghuni; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getNomorKamar() { return nomorKamar; }
    public void setNomorKamar(String nomorKamar) { this.nomorKamar = nomorKamar; }

    public String getStatusBayar() { return statusBayar; }
    public void setStatusBayar(String statusBayar) { this.statusBayar = statusBayar; }

    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }
}