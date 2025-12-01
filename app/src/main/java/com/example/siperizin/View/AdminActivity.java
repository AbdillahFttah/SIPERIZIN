package com.example.siperizin.View;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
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
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AdminActivity extends AppCompatActivity {

    private RecyclerView rvIzin;
    private IzinAdapter adapter;
    private List<Izin> izinList = new ArrayList<>();

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private ImageView btnLogoutAdmin;
    private LinearLayout menuHalaman, menuRiwayat;
    private TextView tvTitleAdmin;

    private final String ADMIN_EMAIL = "admin@gmail.com";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // cek admin
        FirebaseUser user = auth.getCurrentUser();
        if (user == null || !ADMIN_EMAIL.equals(user.getEmail())) {
            Toast.makeText(this, "Bukan akun admin", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        // inisialisasi view
        rvIzin       = findViewById(R.id.rvIzin);
        btnLogoutAdmin = findViewById(R.id.btnLogoutAdmin);
        menuHalaman  = findViewById(R.id.menuHalaman);
        menuRiwayat  = findViewById(R.id.menuRiwayat);
        tvTitleAdmin = findViewById(R.id.tvTitleAdmin);

        rvIzin.setLayoutManager(new LinearLayoutManager(this));
        adapter = new IzinAdapter(izinList, true);
        rvIzin.setAdapter(adapter);

        // logout
        btnLogoutAdmin.setOnClickListener(v -> {
            auth.signOut();
            Intent intent = new Intent(AdminActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        // 👇 default tampilan: Halaman (izin belum diproses)
        tvTitleAdmin.setText("Halaman Admin SIPERIZIN");
        loadDataPending();

        // klik menu Halaman
        menuHalaman.setOnClickListener(v -> {
            tvTitleAdmin.setText("Halaman Admin SIPERIZIN");
            loadDataPending();
        });

        // klik menu Riwayat
        menuRiwayat.setOnClickListener(v -> {
            tvTitleAdmin.setText("Riwayat Izin SIPERIZIN");
            loadDataRiwayat();
        });
    }

    // ====== DATA IZIN BELUM DIPROSES (status = "") ======
    private void loadDataPending() {
        db.collection("izin")
                .whereEqualTo("status", "MENUNGGU")
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value,
                                        @Nullable FirebaseFirestoreException error) {

                        if (error != null) {
                            Toast.makeText(AdminActivity.this,
                                    "Gagal mengambil data: " + error.getMessage(),
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        izinList.clear();
                        if (value != null) {
                            for (DocumentSnapshot doc : value.getDocuments()) {
                                Izin izin = doc.toObject(Izin.class);
                                if (izin != null) {
                                    izin.setId(doc.getId());
                                    izinList.add(izin);
                                }
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    // ====== DATA RIWAYAT (status DITERIMA / DITOLAK) ======
    private void loadDataRiwayat() {
        db.collection("izin")
                .whereIn("status", Arrays.asList("DITERIMA", "DITOLAK"))
                .addSnapshotListener(new EventListener<QuerySnapshot>() {
                    @Override
                    public void onEvent(@Nullable QuerySnapshot value,
                                        @Nullable FirebaseFirestoreException error) {

                        if (error != null) {
                            Toast.makeText(AdminActivity.this,
                                    "Gagal mengambil data: " + error.getMessage(),
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        izinList.clear();
                        if (value != null) {
                            for (DocumentSnapshot doc : value.getDocuments()) {
                                Izin izin = doc.toObject(Izin.class);
                                if (izin != null) {
                                    izin.setId(doc.getId());
                                    izinList.add(izin);
                                }
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }
}
