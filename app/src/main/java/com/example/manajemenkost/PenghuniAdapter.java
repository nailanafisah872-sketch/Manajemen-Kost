package com.example.manajemenkost;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class PenghuniAdapter extends RecyclerView.Adapter<PenghuniAdapter.ViewHolder> {

    public interface OnActionClickListener {
        void onEdit(Penghuni penghuni);
        void onDelete(Penghuni penghuni);
    }

    private final List<Penghuni> list = new ArrayList<>();
    private final OnActionClickListener listener;

    public PenghuniAdapter(OnActionClickListener listener) {
        this.listener = listener;
    }

    public void setData(List<Penghuni> data) {
        list.clear();
        if (data != null) {
            list.addAll(data);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_penghuni, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Penghuni item = list.get(position);

        holder.tvNo.setText(String.valueOf(position + 1));
        holder.tvNama.setText(item.getNama());
        holder.tvNoHp.setText(item.getNoHp());
        holder.tvKamar.setText("Kamar: " + item.getNomorKamar());
        holder.tvStatusBayar.setText(item.getStatusBayar());

        String username = "-";
        if (item.getAkun() != null && item.getAkun().getUsername() != null) {
            username = item.getAkun().getUsername();
        }
        holder.tvUsername.setText("Username: " + username);

        if ("Lunas".equalsIgnoreCase(item.getStatusBayar())) {
            holder.tvStatusBayar.setBackgroundResource(android.R.color.holo_green_dark);
        } else {
            holder.tvStatusBayar.setBackgroundResource(android.R.color.holo_red_dark);
        }

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(item));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(item));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNo, tvNama, tvNoHp, tvKamar, tvStatusBayar, tvUsername;
        Button btnEdit, btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNo = itemView.findViewById(R.id.tvNo);
            tvNama = itemView.findViewById(R.id.tvNama);
            tvNoHp = itemView.findViewById(R.id.tvNoHp);
            tvKamar = itemView.findViewById(R.id.tvKamar);
            tvStatusBayar = itemView.findViewById(R.id.tvStatusBayar);
            tvUsername = itemView.findViewById(R.id.tvUsername);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}