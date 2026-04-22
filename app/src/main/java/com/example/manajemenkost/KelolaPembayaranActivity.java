package com.example.manajemenkost;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class KelolaPembayaranActivity extends AppCompatActivity {

    private Spinner spinnerPenghuni;
    private RadioGroup rgStatus;
    private EditText etTanggal;
    private Button btnSimpan, btnBatal;

    private final List<Penghuni> listPenghuni = new ArrayList<>();
    private final List<String> listSpinner = new ArrayList<>();

    private DatabaseReference penghuniRef;
    private DatabaseReference pembayaranRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kelola_pembayaran);

        spinnerPenghuni = findViewById(R.id.spinnerPenghuniPembayaran);
        rgStatus = findViewById(R.id.rgStatusPembayaran);
        etTanggal = findViewById(R.id.etTanggalPembayaran);
        btnSimpan = findViewById(R.id.btnSimpanPembayaran);
        btnBatal = findViewById(R.id.btnBatalPembayaran);

        penghuniRef = FirebaseDatabase.getInstance()
                .getReference("Daftar Penghuni")
                .child("penghuni");

        pembayaranRef = FirebaseDatabase.getInstance()
                .getReference("Daftar Pembayaran")
                .child("pembayaran");

        loadPenghuni();

        etTanggal.setOnClickListener(v -> showDatePicker());
        btnBatal.setOnClickListener(v -> finish());
        btnSimpan.setOnClickListener(v -> simpanPembayaran());
    }

    private void loadPenghuni() {
        penghuniRef.get().addOnSuccessListener(snapshot -> {
            listPenghuni.clear();
            listSpinner.clear();

            for (DataSnapshot ds : snapshot.getChildren()) {
                Penghuni penghuni = ds.getValue(Penghuni.class);
                if (penghuni != null) {
                    listPenghuni.add(penghuni);
                    listSpinner.add(penghuni.getNama() + " / " + penghuni.getNomorKamar());
                }
            }

            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_spinner_item,
                    listSpinner
            );
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinnerPenghuni.setAdapter(adapter);
        }).addOnFailureListener(e ->
                Toast.makeText(this, "Gagal load penghuni", Toast.LENGTH_SHORT).show()
        );
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    Calendar pickedDate = Calendar.getInstance();
                    pickedDate.set(year, month, dayOfMonth);

                    SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yy", Locale.getDefault());
                    etTanggal.setText(sdf.format(pickedDate.getTime()));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );

        dialog.show();
    }

    private void simpanPembayaran() {
        if (listPenghuni.isEmpty()) {
            Toast.makeText(this, "Data penghuni kosong", Toast.LENGTH_SHORT).show();
            return;
        }

        int checkedId = rgStatus.getCheckedRadioButtonId();
        if (checkedId == -1) {
            Toast.makeText(this, "Pilih status pembayaran", Toast.LENGTH_SHORT).show();
            return;
        }

        String tanggal = etTanggal.getText().toString().trim();
        if (TextUtils.isEmpty(tanggal)) {
            etTanggal.setError("Tanggal wajib diisi");
            etTanggal.requestFocus();
            return;
        }

        Penghuni penghuni = listPenghuni.get(spinnerPenghuni.getSelectedItemPosition());
        String statusBayar = checkedId == R.id.rbLunasPembayaran ? "Lunas" : "Belum Lunas";

        String idPembayaran = pembayaranRef.push().getKey();
        if (idPembayaran == null) {
            Toast.makeText(this, "Gagal membuat id pembayaran", Toast.LENGTH_SHORT).show();
            return;
        }

        Pembayaran pembayaran = new Pembayaran(
                idPembayaran,
                penghuni.getId(),
                penghuni.getNama(),
                penghuni.getNomorKamar(),
                statusBayar,
                tanggal
        );

        pembayaranRef.child(idPembayaran).setValue(pembayaran)
                .addOnSuccessListener(unused -> {
                    penghuniRef.child(penghuni.getId()).child("statusBayar").setValue(statusBayar);
                    Toast.makeText(this, "Pembayaran berhasil disimpan", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Gagal simpan pembayaran", Toast.LENGTH_SHORT).show()
                );
    }
}