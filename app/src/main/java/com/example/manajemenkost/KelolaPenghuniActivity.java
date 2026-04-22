package com.example.manajemenkost;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.WindowManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class KelolaPenghuniActivity extends AppCompatActivity {

    private TextView tvJudul;
    private EditText etId, etNama, etNoHp, etUsername, etPassword;
    private Spinner spinnerKamar;
    private RadioGroup rgStatusBayar;
    private RadioButton rbLunas, rbBelum;
    private Button btnSimpan, btnBatal;

    private DatabaseReference penghuniRef;
    private boolean isEdit = false;
    private String oldId = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kelola_penghuni);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        tvJudul = findViewById(R.id.tvJudulPenghuni);
        etId = findViewById(R.id.etIdPenghuni);
        etNama = findViewById(R.id.etNamaPenghuni);
        etNoHp = findViewById(R.id.etNoHpPenghuni);
        etUsername = findViewById(R.id.etUsernamePenghuni);
        etPassword = findViewById(R.id.etPasswordPenghuni);
        spinnerKamar = findViewById(R.id.spinnerKamarPenghuni);
        rgStatusBayar = findViewById(R.id.rgStatusBayar);
        rbLunas = findViewById(R.id.rbLunas);
        rbBelum = findViewById(R.id.rbBelumLunas);
        btnSimpan = findViewById(R.id.btnSimpanPenghuni);
        btnBatal = findViewById(R.id.btnBatalPenghuni);

        penghuniRef = FirebaseDatabase.getInstance()
                .getReference("Daftar Penghuni")
                .child("penghuni");

        String[] daftarKamar = {"K-101", "K-102", "K-103", "K-104", "K-105"};
        ArrayAdapter<String> kamarAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                daftarKamar
        );
        kamarAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerKamar.setAdapter(kamarAdapter);

        String mode = getIntent().getStringExtra("mode");
        isEdit = "edit".equalsIgnoreCase(mode);

        if (isEdit) {
            tvJudul.setText("Edit Penghuni");

            oldId = getIntent().getStringExtra("id");
            etId.setText(oldId);
            etId.setEnabled(false);

            etNama.setText(getIntent().getStringExtra("nama"));
            etNoHp.setText(getIntent().getStringExtra("noHp"));

            String nomorKamar = getIntent().getStringExtra("nomorKamar");
            for (int i = 0; i < daftarKamar.length; i++) {
                if (daftarKamar[i].equals(nomorKamar)) {
                    spinnerKamar.setSelection(i);
                    break;
                }
            }

            String statusBayar = getIntent().getStringExtra("statusBayar");
            if ("Lunas".equalsIgnoreCase(statusBayar)) {
                rbLunas.setChecked(true);
            } else {
                rbBelum.setChecked(true);
            }

            String username = getIntent().getStringExtra("username");
            if (username != null) {
                etUsername.setText(username);
            }
        } else {
            tvJudul.setText("Tambah Penghuni");
        }

        btnSimpan.setOnClickListener(v -> simpanPenghuni());
        btnBatal.setOnClickListener(v -> finish());
    }

    private void simpanPenghuni() {
        String id = etId.getText().toString().trim().toUpperCase();
        String nama = etNama.getText().toString().trim();
        String noHp = etNoHp.getText().toString().trim();
        String kamar = spinnerKamar.getSelectedItem().toString();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(id)) {
            etId.setError("ID wajib diisi");
            etId.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(nama)) {
            etNama.setError("Nama wajib diisi");
            etNama.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(noHp)) {
            etNoHp.setError("No HP wajib diisi");
            etNoHp.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(username)) {
            etUsername.setError("Username wajib diisi");
            etUsername.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            etPassword.setError("Password wajib diisi");
            etPassword.requestFocus();
            return;
        }

        int selected = rgStatusBayar.getCheckedRadioButtonId();
        if (selected == -1) {
            Toast.makeText(this, "Pilih status bayar", Toast.LENGTH_SHORT).show();
            return;
        }

        String statusBayar = selected == R.id.rbLunas ? "Lunas" : "Belum Lunas";
        String passwordHash = hashPassword(password);

        Penghuni.Akun akun = new Penghuni.Akun(
                username,
                passwordHash,
                "penghuni",
                "aktif"
        );

        Penghuni penghuni = new Penghuni(id, nama, noHp, kamar, statusBayar, akun);

        if (isEdit) {
            penghuniRef.child(oldId).setValue(penghuni)
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Data penghuni berhasil diupdate", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Gagal update: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        } else {
            penghuniRef.child(id).get()
                    .addOnSuccessListener(snapshot -> {
                        if (snapshot.exists()) {
                            etId.setError("ID sudah ada");
                            etId.requestFocus();
                        } else {
                            penghuniRef.child(id).setValue(penghuni)
                                    .addOnSuccessListener(unused -> {
                                        Toast.makeText(this, "Penghuni berhasil ditambahkan", Toast.LENGTH_SHORT).show();
                                        finish();
                                    })
                                    .addOnFailureListener(e ->
                                            Toast.makeText(this, "Gagal simpan: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                                    );
                        }
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Gagal cek data: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        }
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));

            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            return password;
        }
    }
}