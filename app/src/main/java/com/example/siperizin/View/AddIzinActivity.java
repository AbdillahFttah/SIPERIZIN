package com.example.siperizin.View;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Toast;

import com.example.siperizin.databinding.ActivityAddIzinBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AddIzinActivity extends AppCompatActivity {

    private ActivityAddIzinBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddIzinBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        binding.btnSimpan.setOnClickListener(v -> simpanIzin());
    }

    private void simpanIzin() {
        String judul   = binding.etJudul.getText().toString().trim();
        String tanggal = binding.etTanggal.getText().toString().trim();
        String alasan  = binding.etAlasan.getText().toString().trim();

        if (judul.isEmpty() || tanggal.isEmpty() || alasan.isEmpty()) {
            Toast.makeText(this, "Semua field wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        // ambil user yang sedang login
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "User belum login", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId   = user.getUid();
        String userName = user.getEmail() != null ? user.getEmail() : "Unknown";

        // data izin yang disimpan
        Map<String, Object> izin = new HashMap<>();
        izin.put("judul", judul);
        izin.put("tanggal", tanggal);
        izin.put("alasan", alasan);
        izin.put("userId", userId);
        izin.put("userName", userName);   // ⬅️ tambahan baru
        izin.put("status", "MENUNGGU");

        db.collection("izin")
                .add(izin)
                .addOnSuccessListener(doc -> {
                    Toast.makeText(this, "Izin berhasil disimpan", Toast.LENGTH_SHORT).show();
                    finish(); // kembali ke halaman sebelumnya
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this,
                            "Gagal menyimpan: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }
}
