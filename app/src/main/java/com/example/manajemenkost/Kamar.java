package com.example.manajemenkost;

public class Kamar {
    private long hargaSewa;
    private String nomorKamar;
    private String status;

    public Kamar() {
    }

    public Kamar(long hargaSewa, String nomorKamar, String status) {
        this.hargaSewa = hargaSewa;
        this.nomorKamar = nomorKamar;
        this.status = status;
    }

    public long getHargaSewa() {
        return hargaSewa;
    }

    public void setHargaSewa(long hargaSewa) {
        this.hargaSewa = hargaSewa;
    }

    public String getNomorKamar() {
        return nomorKamar;
    }

    public void setNomorKamar(String nomorKamar) {
        this.nomorKamar = nomorKamar;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}