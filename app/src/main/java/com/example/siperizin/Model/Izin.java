package com.example.siperizin.Model;

public class Izin {
    private String id;
    private String judul;
    private String tanggal;
    private String alasan;
    private String userId;
    private String userName;
    private String status;

    public Izin() {
        // diperlukan Firestore
    }

    public Izin(String id, String judul, String tanggal, String alasan, String userId, String userName) {
        this.id = id;
        this.judul = judul;
        this.tanggal = tanggal;
        this.alasan = alasan;
        this.userId = userId;
        this.userName = userName;
        this.status = status;
    }

    // Getter
    public String getId() { return id; }
    public String getJudul() { return judul; }
    public String getTanggal() { return tanggal; }
    public String getAlasan() { return alasan; }
    public String getUserId() { return userId; }
    public String getUserName() { return userName; }
    public String getStatus() { return status; }

    // Setter
    public void setId(String id) { this.id = id; }
    public void setJudul(String judul) { this.judul = judul; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }
    public void setAlasan(String alasan) { this.alasan = alasan; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setUserName(String userName) { this.userName = userName; }
    public void setStatus(String status) { this.status = status; }
}
