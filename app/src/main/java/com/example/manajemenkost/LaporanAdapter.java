package com.example.manajemenkost;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class LaporanAdapter extends RecyclerView.Adapter<LaporanAdapter.ViewHolder> {

    private final List<Pembayaran> list = new ArrayList<>();
    private Context context;

    public void setData(List<Pembayaran> data) {
        list.clear();
        if (data != null) {
            list.addAll(data);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();

        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_laporan, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pembayaran item = list.get(position);

        holder.tvNo.setText(String.valueOf(position + 1));
        holder.tvNama.setText(item.getNama());
        holder.tvKamar.setText(item.getNomorKamar());
        holder.tvTanggal.setText(item.getTanggal());
        holder.tvStatus.setText(item.getStatusBayar());

        // WARNA STATUS
        if ("Lunas".equalsIgnoreCase(item.getStatusBayar())) {
            holder.tvStatus.setBackgroundResource(android.R.color.holo_green_dark);
        } else {
            holder.tvStatus.setBackgroundResource(android.R.color.holo_red_dark);
        }

        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, KelolaPembayaranActivity.class);
            intent.putExtra("edit", true);
            intent.putExtra("id", item.getId()); // ✅ FIX DI SINI
            context.startActivity(intent);
        });

        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Hapus Data")
                    .setMessage("Yakin ingin menghapus laporan ini?")
                    .setPositiveButton("Ya", (dialog, which) -> {

                        // ✅ FIX DI SINI JUGA
                        FirebaseDatabase.getInstance()
                                .getReference("Daftar Pembayaran")
                                .child("pembayaran")
                                .child(item.getId())
                                .removeValue();

                        int pos = holder.getAdapterPosition();
                        list.remove(pos);
                        notifyItemRemoved(pos);
                        notifyItemRangeChanged(pos, list.size());

                        Toast.makeText(context, "Data dihapus", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvNo, tvNama, tvKamar, tvTanggal, tvStatus;
        Button btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            tvNo = itemView.findViewById(R.id.tvNoLaporan);
            tvNama = itemView.findViewById(R.id.tvNamaLaporan);
            tvKamar = itemView.findViewById(R.id.tvKamarLaporan);
            tvTanggal = itemView.findViewById(R.id.tvTanggalLaporan);
            tvStatus = itemView.findViewById(R.id.tvStatusLaporan);

            btnEdit = itemView.findViewById(R.id.btnEditLaporan);
            btnDelete = itemView.findViewById(R.id.btnDeleteLaporan);
        }
    }
}