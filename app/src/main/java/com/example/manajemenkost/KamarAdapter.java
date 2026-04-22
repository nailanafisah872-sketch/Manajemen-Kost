package com.example.manajemenkost;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class KamarAdapter extends RecyclerView.Adapter<KamarAdapter.KamarViewHolder> {

    public interface OnKamarActionListener {
        void onEdit(Kamar kamar);
        void onDelete(Kamar kamar);
    }

    private final List<Kamar> listKamar = new ArrayList<>();
    private final OnKamarActionListener listener;

    public KamarAdapter(OnKamarActionListener listener) {
        this.listener = listener;
    }

    public void setData(List<Kamar> data) {
        listKamar.clear();
        if (data != null) {
            listKamar.addAll(data);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public KamarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_kamar, parent, false);
        return new KamarViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull KamarViewHolder holder, int position) {
        Kamar kamar = listKamar.get(position);

        holder.tvNo.setText(String.valueOf(position + 1));
        holder.tvNomorKamar.setText(kamar.getNomorKamar());

        NumberFormat formatRupiah = NumberFormat.getCurrencyInstance(new Locale("in", "ID"));
        holder.tvHargaSewa.setText(formatRupiah.format(kamar.getHargaSewa()) + "/bln");

        holder.tvStatus.setText(kamar.getStatus());
        if ("Terisi".equalsIgnoreCase(kamar.getStatus())) {
            holder.tvStatus.setBackgroundResource(android.R.color.holo_green_dark);
        } else {
            holder.tvStatus.setBackgroundResource(android.R.color.holo_red_dark);
        }

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(kamar));
        holder.btnHapus.setOnClickListener(v -> listener.onDelete(kamar));
    }

    @Override
    public int getItemCount() {
        return listKamar.size();
    }

    static class KamarViewHolder extends RecyclerView.ViewHolder {
        TextView tvNo, tvNomorKamar, tvHargaSewa, tvStatus;
        Button btnEdit, btnHapus;

        public KamarViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNo = itemView.findViewById(R.id.tvNo);
            tvNomorKamar = itemView.findViewById(R.id.tvNomorKamar);
            tvHargaSewa = itemView.findViewById(R.id.tvHargaSewa);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnHapus = itemView.findViewById(R.id.btnHapus);
        }
    }
}