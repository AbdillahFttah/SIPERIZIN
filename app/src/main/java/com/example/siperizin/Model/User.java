package com.example.siperizin.Model;

public class User {

    public String uid;
    public String nama;
    public String email;
    public String role;   // nanti bisa "user" atau "admin"

    // Wajib ada constructor kosong untuk Firestore
    public User() {
    }

    public User(String uid, String nama, String email, String role) {
        this.uid = uid;
        this.nama = nama;
        this.email = email;
        this.role = role;
    }
}
