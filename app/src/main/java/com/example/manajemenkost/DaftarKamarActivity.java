package com.example.manajemenkost;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class DaftarKamarActivity extends AppCompatActivity {

    private TextView tvTotalKamar, tvKamarTerisi, tvKamarKosong, tvJumlahKamar;
    private Button btnTambahKamar;
    private RecyclerView rvKamar;

    private DatabaseReference kamarRef;
    private KamarAdapter kamarAdapter;
    private ValueEventListener kamarListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_daftar_kamar);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        tvTotalKamar = findViewById(R.id.tvTotalKamar);
        tvKamarTerisi = findViewById(R.id.tvKamarTerisi);
        tvKamarKosong = findViewById(R.id.tvKamarKosong);
        tvJumlahKamar = findViewById(R.id.tvJumlahKamar);
        btnTambahKamar = findViewById(R.id.btnTambahKamar);
        rvKamar = findViewById(R.id.rvKamar);

        kamarRef = FirebaseDatabase.getInstance()
                .getReference("Daftar Kamar")
                .child("kamar");

        kamarAdapter = new KamarAdapter(new KamarAdapter.OnKamarActionListener() {
            @Override
            public void onEdit(Kamar kamar) {
                Intent intent = new Intent(DaftarKamarActivity.this, KelolaKamarActivity.class);
                intent.putExtra("mode", "edit");
                intent.putExtra("nomorKamar", kamar.getNomorKamar());
                intent.putExtra("hargaSewa", kamar.getHargaSewa());
                intent.putExtra("status", kamar.getStatus());
                startActivity(intent);
            }

            @Override
            public void onDelete(Kamar kamar) {
                konfirmasiHapus(kamar);
            }
        });

        rvKamar.setLayoutManager(new LinearLayoutManager(this));
        rvKamar.setAdapter(kamarAdapter);

        btnTambahKamar.setOnClickListener(v -> {
            Intent intent = new Intent(DaftarKamarActivity.this, KelolaKamarActivity.class);
            intent.putExtra("mode", "tambah");
            startActivity(intent);
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        loadDataKamar();
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (kamarListener != null) {
            kamarRef.removeEventListener(kamarListener);
        }
    }

    private void loadDataKamar() {
        kamarListener = new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                List<Kamar> kamarList = new ArrayList<>();
                int total = 0;
                int terisi = 0;
                int kosong = 0;

                for (DataSnapshot ds : snapshot.getChildren()) {
                    Kamar kamar = ds.getValue(Kamar.class);
                    if (kamar != null) {
                        kamarList.add(kamar);
                        total++;

                        if ("Terisi".equalsIgnoreCase(kamar.getStatus())) {
                            terisi++;
                        } else if ("Kosong".equalsIgnoreCase(kamar.getStatus())) {
                            kosong++;
                        }
                    }
                }

                Collections.sort(kamarList, Comparator.comparing(Kamar::getNomorKamar));

                tvTotalKamar.setText(String.valueOf(total));
                tvKamarTerisi.setText(String.valueOf(terisi));
                tvKamarKosong.setText(String.valueOf(kosong));
                tvJumlahKamar.setText(total + " kamar");

                kamarAdapter.setData(kamarList);
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(DaftarKamarActivity.this,
                        "Gagal mengambil data kamar: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        };

        kamarRef.addValueEventListener(kamarListener);
    }

    private void konfirmasiHapus(Kamar kamar) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Kamar")
                .setMessage("Yakin ingin menghapus kamar " + kamar.getNomorKamar() + "?")
                .setPositiveButton("Ya", (dialog, which) -> hapusKamar(kamar.getNomorKamar()))
                .setNegativeButton("Batal", null)
                .show();
    }

    private void hapusKamar(String nomorKamar) {
        kamarRef.child(nomorKamar).removeValue()
                .addOnSuccessListener(unused ->
                        Toast.makeText(this, "Kamar berhasil dihapus", Toast.LENGTH_SHORT).show()
                )
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Gagal hapus kamar: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}