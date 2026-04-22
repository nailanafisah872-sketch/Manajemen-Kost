package com.example.manajemenkost;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class KelolaKamarActivity extends AppCompatActivity {

    private TextView tvJudulForm;
    private EditText etNomorKamar, etHargaSewa;
    private RadioGroup radioGroupStatus;
    private RadioButton rbTerisi, rbKosong;
    private Button btnSimpan, btnHapus, btnBatal;

    private DatabaseReference kamarRef;

    private boolean isEdit = false;
    private String originalNomorKamar = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kelola_kamar);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        tvJudulForm = findViewById(R.id.tvJudulForm);
        etNomorKamar = findViewById(R.id.etNomorKamar);
        etHargaSewa = findViewById(R.id.etHargaSewa);
        radioGroupStatus = findViewById(R.id.radioGroupStatus);
        rbTerisi = findViewById(R.id.rbTerisi);
        rbKosong = findViewById(R.id.rbKosong);
        btnSimpan = findViewById(R.id.btnSimpan);
        btnHapus = findViewById(R.id.btnHapus);
        btnBatal = findViewById(R.id.btnBatal);

        kamarRef = FirebaseDatabase.getInstance()
                .getReference("Daftar Kamar")
                .child("kamar");

        String mode = getIntent().getStringExtra("mode");
        isEdit = "edit".equalsIgnoreCase(mode);

        if (isEdit) {
            tvJudulForm.setText("Edit Kamar");
            originalNomorKamar = getIntent().getStringExtra("nomorKamar");
            long hargaSewa = getIntent().getLongExtra("hargaSewa", 0);
            String status = getIntent().getStringExtra("status");

            etNomorKamar.setText(originalNomorKamar);
            etNomorKamar.setEnabled(false);
            etHargaSewa.setText(String.valueOf(hargaSewa));

            if ("Terisi".equalsIgnoreCase(status)) {
                rbTerisi.setChecked(true);
            } else if ("Kosong".equalsIgnoreCase(status)) {
                rbKosong.setChecked(true);
            }

            btnHapus.setVisibility(Button.VISIBLE);
        } else {
            tvJudulForm.setText("Tambah Kamar");
            btnHapus.setVisibility(Button.GONE);
        }

        btnSimpan.setOnClickListener(v -> simpanData());
        btnHapus.setOnClickListener(v -> konfirmasiHapus());
        btnBatal.setOnClickListener(v -> finish());
    }

    private void simpanData() {
        String nomorKamar = etNomorKamar.getText().toString().trim().toUpperCase();
        String hargaStr = etHargaSewa.getText().toString().trim();

        if (TextUtils.isEmpty(nomorKamar)) {
            etNomorKamar.setError("Nomor kamar wajib diisi");
            etNomorKamar.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(hargaStr)) {
            etHargaSewa.setError("Harga sewa wajib diisi");
            etHargaSewa.requestFocus();
            return;
        }

        int selectedId = radioGroupStatus.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Pilih status kamar", Toast.LENGTH_SHORT).show();
            return;
        }

        long hargaSewa;
        try {
            hargaSewa = Long.parseLong(hargaStr);
        } catch (NumberFormatException e) {
            etHargaSewa.setError("Harga sewa harus berupa angka bulat");
            etHargaSewa.requestFocus();
            return;
        }

        String status = (selectedId == R.id.rbTerisi) ? "Terisi" : "Kosong";
        Kamar kamar = new Kamar(hargaSewa, nomorKamar, status);

        if (isEdit) {
            kamarRef.child(originalNomorKamar).setValue(kamar)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Data kamar berhasil diupdate", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Gagal update data: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        } else {
            kamarRef.child(nomorKamar).get()
                    .addOnSuccessListener(snapshot -> {
                        if (snapshot.exists()) {
                            etNomorKamar.setError("Nomor kamar sudah ada");
                            etNomorKamar.requestFocus();
                        } else {
                            kamarRef.child(nomorKamar).setValue(kamar)
                                    .addOnSuccessListener(unused -> {
                                        Toast.makeText(this, "Kamar berhasil ditambahkan", Toast.LENGTH_SHORT).show();
                                        finish();
                                    })
                                    .addOnFailureListener(e ->
                                            Toast.makeText(this, "Gagal simpan data: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                                    );
                        }
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Gagal cek data: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        }
    }

    private void konfirmasiHapus() {
        if (TextUtils.isEmpty(originalNomorKamar)) return;

        new AlertDialog.Builder(this)
                .setTitle("Hapus Kamar")
                .setMessage("Yakin ingin menghapus kamar " + originalNomorKamar + "?")
                .setPositiveButton("Ya", (dialog, which) -> hapusData())
                .setNegativeButton("Batal", null)
                .show();
    }

    private void hapusData() {
        kamarRef.child(originalNomorKamar).removeValue()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Kamar berhasil dihapus", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Gagal hapus kamar: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                );
    }
}