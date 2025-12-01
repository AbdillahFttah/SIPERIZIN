package com.example.siperizin.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.siperizin.Adapter.IzinAdapter;
import com.example.siperizin.Model.Izin;
import com.example.siperizin.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvIzinUser;
    private IzinAdapter adapter;
    private final List<Izin> izinList = new ArrayList<>();

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private FirebaseUser user;

    private ImageView btnLogoutUser;
    private LinearLayout menuHalamanUser, menuRiwayatUser;
    private Button btnAjukanIzin;
    private TextView tvTitleUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // ====== Firebase ======
        auth = FirebaseAuth.getInstance();
        user = auth.getCurrentUser();
        db   = FirebaseFirestore.getInstance();

        // Kalau belum login, balik ke LoginActivity
        if (user == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // ====== Inisialisasi View ======
        rvIzinUser      = findViewById(R.id.rvIzinUser);
        btnAjukanIzin   = findViewById(R.id.btnAjukanIzin);
        btnLogoutUser   = findViewById(R.id.btnLogoutUser);
        menuHalamanUser = findViewById(R.id.menuHalamanUser);
        menuRiwayatUser = findViewById(R.id.menuRiwayatUser);
        tvTitleUser     = findViewById(R.id.tvTitleUser);

        // ====== RecyclerView ======
        rvIzinUser.setLayoutManager(new LinearLayoutManager(this));
        // isAdmin = false → mode user (tombol terima/tolak selalu hilang)
        adapter = new IzinAdapter(izinList, false);
        rvIzinUser.setAdapter(adapter);

        // ====== Logout icon ======
        btnLogoutUser.setOnClickListener(v -> {
            auth.signOut();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // ====== Tombol Ajukan Izin ======
        btnAjukanIzin.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AddIzinActivity.class))
        );

        // ====== Default tampilan: HALAMAN (izin MENUNGGU) ======
        tvTitleUser.setText("Halaman User SIPERIZIN");
        btnAjukanIzin.setVisibility(View.VISIBLE);
        loadDataHalaman();

        // Klik menu HALAMAN
        menuHalamanUser.setOnClickListener(v -> {
            tvTitleUser.setText("Halaman User SIPERIZIN");
            btnAjukanIzin.setVisibility(View.VISIBLE);
            loadDataHalaman();
        });

        // Klik menu RIWAYAT
        menuRiwayatUser.setOnClickListener(v -> {
            tvTitleUser.setText("Riwayat Izin Saya");
            btnAjukanIzin.setVisibility(View.GONE);   // di riwayat tidak perlu ajukan izin
            loadRiwayatUser();
        });
    }

    // ===============================
    //  Izin MENUNGGU milik user
    // ===============================
    private void loadDataHalaman() {
        db.collection("izin")
                .whereEqualTo("userId", user.getUid())
                .whereEqualTo("status", "MENUNGGU")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Gagal mengambil data: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    izinList.clear();
                    if (value != null) {
                        for (DocumentSnapshot d : value.getDocuments()) {
                            Izin izin = d.toObject(Izin.class);
                            if (izin != null) {
                                izin.setId(d.getId());
                                izinList.add(izin);
                            }
                        }
                    }
                    adapter.notifyDataSetChanged();
                });
    }

    // ===============================
    //  Riwayat izin user
    //  (DITERIMA / DITOLAK)
    // ===============================
    private void loadRiwayatUser() {
        db.collection("izin")
                .whereEqualTo("userId", user.getUid())
                .whereIn("status", Arrays.asList("DITERIMA", "DITOLAK"))
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "Gagal mengambil data: " + error.getMessage(),
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    izinList.clear();
                    if (value != null) {
                        for (DocumentSnapshot d : value.getDocuments()) {
                            Izin izin = d.toObject(Izin.class);
                            if (izin != null) {
                                izin.setId(d.getId());
                                izinList.add(izin);
                            }
                        }
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}
