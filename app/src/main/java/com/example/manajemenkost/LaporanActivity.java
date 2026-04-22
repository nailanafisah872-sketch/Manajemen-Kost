package com.example.manajemenkost;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;

public class LaporanActivity extends AppCompatActivity {

    private TextView tvTotalLaporan, tvLunasLaporan, tvBelumLaporan, tvJumlahDataLaporan;
    private Button btnTambahPembayaran;
    private EditText etCariLaporan;
    private RecyclerView rvLaporan;

    private LaporanAdapter adapter;
    private final List<Pembayaran> listSemua = new ArrayList<>();

    private DatabaseReference pembayaranRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_laporan);

        tvTotalLaporan = findViewById(R.id.tvTotalLaporan);
        tvLunasLaporan = findViewById(R.id.tvLunasLaporan);
        tvBelumLaporan = findViewById(R.id.tvBelumLaporan);
        tvJumlahDataLaporan = findViewById(R.id.tvJumlahDataLaporan);
        btnTambahPembayaran = findViewById(R.id.btnTambahPembayaran);
        etCariLaporan = findViewById(R.id.etCariLaporan);
        rvLaporan = findViewById(R.id.rvLaporan);

        adapter = new LaporanAdapter();
        rvLaporan.setLayoutManager(new LinearLayoutManager(this));
        rvLaporan.setAdapter(adapter);

        pembayaranRef = FirebaseDatabase.getInstance()
                .getReference("Daftar Pembayaran")
                .child("pembayaran");

        btnTambahPembayaran.setOnClickListener(v -> {
            Intent intent = new Intent(LaporanActivity.this, KelolaPembayaranActivity.class);
            startActivity(intent);
        });

        etCariLaporan.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterData(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        pembayaranRef.get().addOnSuccessListener(snapshot -> {
            listSemua.clear();

            int total = 0;
            int lunas = 0;
            int belum = 0;

            for (DataSnapshot ds : snapshot.getChildren()) {
                Pembayaran pembayaran = ds.getValue(Pembayaran.class);

                if (pembayaran != null) {

                    // 🔥 WAJIB: ambil ID dari Firebase
                    pembayaran.setId(ds.getKey());

                    listSemua.add(pembayaran);
                    total++;

                    if ("Lunas".equalsIgnoreCase(pembayaran.getStatusBayar())) {
                        lunas++;
                    } else {
                        belum++;
                    }
                }
            }

            tvTotalLaporan.setText(String.valueOf(total));
            tvLunasLaporan.setText(String.valueOf(lunas));
            tvBelumLaporan.setText(String.valueOf(belum));
            tvJumlahDataLaporan.setText(total + " Penghuni");

            adapter.setData(listSemua);
        });
    }

    // 🔥 FIX TOTAL (tidak boleh ada Firebase di sini)
    private void filterData(String keyword) {
        List<Pembayaran> filtered = new ArrayList<>();

        for (Pembayaran item : listSemua) {
            if (item.getNama() != null &&
                    item.getNama().toLowerCase().contains(keyword.toLowerCase())) {
                filtered.add(item);
            }
        }

        if (keyword.trim().isEmpty()) {
            adapter.setData(listSemua);
        } else {
            adapter.setData(filtered);
        }
    }
}