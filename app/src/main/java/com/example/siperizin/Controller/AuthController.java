package com.example.siperizin.Controller;

import android.app.Activity;
import android.widget.Toast;

import com.example.siperizin.Model.User;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class AuthController {

    private final FirebaseAuth auth;
    private final FirebaseFirestore db;

    public AuthController() {
        auth = FirebaseAuth.getInstance();
        db   = FirebaseFirestore.getInstance();
    }

    // Fungsi REGISTER
    public void register(String nama, String email, String pass, Activity activity) {

        auth.createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener(result -> {
                    String uid = result.getUser().getUid();

                    // default role = "user"
                    User user = new User(uid, nama, email, "user");

                    db.collection("users")
                            .document(uid)
                            .set(user)
                            .addOnSuccessListener(unused ->
                                    Toast.makeText(activity,
                                            "Registrasi berhasil",
                                            Toast.LENGTH_SHORT).show())
                            .addOnFailureListener(e ->
                                    Toast.makeText(activity,
                                            "Gagal simpan user: " + e.getMessage(),
                                            Toast.LENGTH_SHORT).show());
                })
                .addOnFailureListener(e ->
                        Toast.makeText(activity,
                                "Gagal daftar: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show());
    }
}
