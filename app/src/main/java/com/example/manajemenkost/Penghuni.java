package com.example.manajemenkost;

public class Penghuni {
    private String id;
    private String nama;
    private String noHp;
    private String nomorKamar;
    private String statusBayar;
    private Akun akun;

    public Penghuni() {
    }

    public Penghuni(String id, String nama, String noHp, String nomorKamar, String statusBayar, Akun akun) {
        this.id = id;
        this.nama = nama;
        this.noHp = noHp;
        this.nomorKamar = nomorKamar;
        this.statusBayar = statusBayar;
        this.akun = akun;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getNomorKamar() {
        return nomorKamar;
    }

    public void setNomorKamar(String nomorKamar) {
        this.nomorKamar = nomorKamar;
    }

    public String getStatusBayar() {
        return statusBayar;
    }

    public void setStatusBayar(String statusBayar) {
        this.statusBayar = statusBayar;
    }

    public Akun getAkun() {
        return akun;
    }

    public void setAkun(Akun akun) {
        this.akun = akun;
    }

    public static class Akun {
        private String username;
        private String passwordHash;
        private String role;
        private String statusAkun;

        public Akun() {
        }

        public Akun(String username, String passwordHash, String role, String statusAkun) {
            this.username = username;
            this.passwordHash = passwordHash;
            this.role = role;
            this.statusAkun = statusAkun;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPasswordHash() {
            return passwordHash;
        }

        public void setPasswordHash(String passwordHash) {
            this.passwordHash = passwordHash;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getStatusAkun() {
            return statusAkun;
        }

        public void setStatusAkun(String statusAkun) {
            this.statusAkun = statusAkun;
        }
    }
}