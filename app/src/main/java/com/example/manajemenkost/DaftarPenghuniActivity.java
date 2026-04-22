package com.example.manajemenkost;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class DaftarPenghuniActivity extends AppCompatActivity {

    private TextView tvTotal, tvLunas, tvBelum, tvJumlahPenghuni;
    private EditText etCari;
    private Button btnTambahPenghuni;
    private RecyclerView rvPenghuni;

    private DatabaseReference penghuniRef;
    private PenghuniAdapter adapter;
    private final List<Penghuni> allPenghuni = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daftar_penghuni);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        tvTotal = findViewById(R.id.tvTotalPenghuni);
        tvLunas = findViewById(R.id.tvLunas);
        tvBelum = findViewById(R.id.tvBelum);
        tvJumlahPenghuni = findViewById(R.id.tvJumlahPenghuni);
        etCari = findViewById(R.id.etCariPenghuni);
        btnTambahPenghuni = findViewById(R.id.btnTambahPenghuni);
        rvPenghuni = findViewById(R.id.rvPenghuni);

        penghuniRef = FirebaseDatabase.getInstance()
                .getReference("Daftar Penghuni")
                .child("penghuni");

        adapter = new PenghuniAdapter(new PenghuniAdapter.OnActionClickListener() {
            @Override
            public void onEdit(Penghuni penghuni) {
                Intent intent = new Intent(DaftarPenghuniActivity.this, KelolaPenghuniActivity.class);
                intent.putExtra("mode", "edit");
                intent.putExtra("id", penghuni.getId());
                intent.putExtra("nama", penghuni.getNama());
                intent.putExtra("noHp", penghuni.getNoHp());
                intent.putExtra("nomorKamar", penghuni.getNomorKamar());
                intent.putExtra("statusBayar", penghuni.getStatusBayar());
                startActivity(intent);
            }

            @Override
            public void onDelete(Penghuni penghuni) {
                konfirmasiHapus(penghuni);
            }
        });

        rvPenghuni.setLayoutManager(new LinearLayoutManager(this));
        rvPenghuni.setAdapter(adapter);

        btnTambahPenghuni.setOnClickListener(v -> {
            Intent intent = new Intent(DaftarPenghuniActivity.this, KelolaPenghuniActivity.class);
            intent.putExtra("mode", "tambah");
            startActivity(intent);
        });

        etCari.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterData(s.toString());
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadPenghuni();
    }

    private void loadPenghuni() {
        penghuniRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                allPenghuni.clear();
                int total = 0;
                int lunas = 0;
                int belum = 0;

                for (DataSnapshot ds : snapshot.getChildren()) {
                    Penghuni penghuni = ds.getValue(Penghuni.class);
                    if (penghuni != null) {
                        allPenghuni.add(penghuni);
                        total++;

                        if ("Lunas".equalsIgnoreCase(penghuni.getStatusBayar())) {
                            lunas++;
                        } else {
                            belum++;
                        }
                    }
                }

                tvTotal.setText(String.valueOf(total));
                tvLunas.setText(String.valueOf(lunas));
                tvBelum.setText(String.valueOf(belum));
                tvJumlahPenghuni.setText(total + " Penghuni");

                filterData(etCari.getText().toString().trim());
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(DaftarPenghuniActivity.this,
                        "Gagal memuat data: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void filterData(String keyword) {
        List<Penghuni> filtered = new ArrayList<>();

        for (Penghuni p : allPenghuni) {
            if (p.getNama() != null && p.getNama().toLowerCase().contains(keyword.toLowerCase())) {
                filtered.add(p);
            }
        }

        adapter.setData(filtered);
    }

    private void konfirmasiHapus(Penghuni penghuni) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Penghuni")
                .setMessage("Yakin ingin menghapus " + penghuni.getNama() + "?")
                .setPositiveButton("Ya", (dialog, which) -> hapusPenghuni(penghuni.getId()))
                .setNegativeButton("Batal", null)
                .show();
    }

    private void hapusPenghuni(String id) {
        penghuniRef.child(id).removeValue()
                .addOnSuccessListener(unused ->
                        Toast.makeText(this, "Penghuni berhasil dihapus", Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Gagal hapus: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}