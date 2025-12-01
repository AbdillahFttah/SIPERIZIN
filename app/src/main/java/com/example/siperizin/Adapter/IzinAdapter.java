package com.example.siperizin.Adapter;

import android.graphics.Color;                 // 🔥 tambahkan ini
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.siperizin.Model.Izin;
import com.example.siperizin.R;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class IzinAdapter extends RecyclerView.Adapter<IzinAdapter.IzinViewHolder> {

    private final List<Izin> data;
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    // ⭐ mode admin / user
    private final boolean isAdmin;

    // ⭐ konstruktor baru
    public IzinAdapter(List<Izin> data, boolean isAdmin) {
        this.data = data;
        this.isAdmin = isAdmin;
    }

    @NonNull
    @Override
    public IzinViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_izin, parent, false);
        return new IzinViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IzinViewHolder holder, int position) {
        Izin izin = data.get(position);

        holder.tvJudul.setText(izin.getJudul());
        holder.tvTanggal.setText(izin.getTanggal());
        holder.tvAlasan.setText(izin.getAlasan());
        holder.tvUser.setText("User: " + izin.getUserId());

        // --- STATUS ---
        String status;
        if (izin.getStatus() == null || izin.getStatus().isEmpty()) {
            status = "MENUNGGU";
        } else {
            status = izin.getStatus();
        }
        holder.tvStatus.setText("Status: " + status);

        // 🔥 Atur warna text status (BERLAKU untuk admin & user)
        if ("MENUNGGU".equalsIgnoreCase(status)) {
            holder.tvStatus.setTextColor(Color.parseColor("#FFC107"));  // kuning
        } else if ("DITERIMA".equalsIgnoreCase(status)) {
            holder.tvStatus.setTextColor(Color.parseColor("#4CAF50"));  // hijau
        } else if ("DITOLAK".equalsIgnoreCase(status)) {
            holder.tvStatus.setTextColor(Color.parseColor("#F44336"));  // merah
        } else {
            holder.tvStatus.setTextColor(Color.WHITE);                  // default
        }

        // =========================
        //   VISIBILITAS TOMBOL
        // =========================
        if (!isAdmin) {
            // ⭐ mode USER → tombol selalu hilang
            holder.btnTerima.setVisibility(View.GONE);
            holder.btnTolak.setVisibility(View.GONE);
        } else {
            // ⭐ mode ADMIN → tombol hanya muncul kalau MENUNGGU
            if ("MENUNGGU".equalsIgnoreCase(status)) {
                holder.btnTerima.setVisibility(View.VISIBLE);
                holder.btnTolak.setVisibility(View.VISIBLE);
            } else {
                holder.btnTerima.setVisibility(View.GONE);
                holder.btnTolak.setVisibility(View.GONE);
            }
        }

        // kalau bukan admin, stop di sini (user cuma melihat)
        if (!isAdmin) return;

        // --- AKSI TOMBOL TERIMA (untuk admin) ---
        holder.btnTerima.setOnClickListener(v -> {
            if (izin.getId() == null) return;

            db.collection("izin")
                    .document(izin.getId())
                    .update("status", "DITERIMA")
                    .addOnSuccessListener(a ->
                            Toast.makeText(v.getContext(), "Izin diterima", Toast.LENGTH_SHORT).show()
                    )
                    .addOnFailureListener(e ->
                            Toast.makeText(v.getContext(), "Gagal: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });

        // --- AKSI TOMBOL TOLAK (untuk admin) ---
        holder.btnTolak.setOnClickListener(v -> {
            if (izin.getId() == null) return;

            db.collection("izin")
                    .document(izin.getId())
                    .update("status", "DITOLAK")
                    .addOnSuccessListener(a ->
                            Toast.makeText(v.getContext(), "Izin ditolak", Toast.LENGTH_SHORT).show()
                    )
                    .addOnFailureListener(e ->
                            Toast.makeText(v.getContext(), "Gagal: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class IzinViewHolder extends RecyclerView.ViewHolder {
        TextView tvJudul, tvTanggal, tvAlasan, tvUser, tvStatus;
        Button btnTerima, btnTolak;

        public IzinViewHolder(@NonNull View itemView) {
            super(itemView);
            tvJudul   = itemView.findViewById(R.id.tvJudulIzin);
            tvTanggal = itemView.findViewById(R.id.tvTanggalIzin);
            tvAlasan  = itemView.findViewById(R.id.tvAlasanIzin);
            tvUser    = itemView.findViewById(R.id.tvUserIzin);
            tvStatus  = itemView.findViewById(R.id.tvStatusIzin);
            btnTerima = itemView.findViewById(R.id.btnTerima);
            btnTolak  = itemView.findViewById(R.id.btnTolak);
        }
    }
}
