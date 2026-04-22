package com.example.manajemenkost;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.LinearLayout;

public class DashboardActivity extends AppCompatActivity {

    private LinearLayout btnKamar, btnPenghuni, btnPembayaran, btnLaporan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
        );

        btnKamar = findViewById(R.id.btnKamar);
        btnPenghuni = findViewById(R.id.btnPenghuni);
        btnPembayaran = findViewById(R.id.btnPembayaran);
        btnLaporan = findViewById(R.id.btnLaporan);

        btnKamar.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, DaftarKamarActivity.class))
        );

        btnPenghuni.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, DaftarPenghuniActivity.class))
        );

        btnPembayaran.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, KelolaPembayaranActivity.class))
        );

        btnLaporan.setOnClickListener(v ->
                startActivity(new Intent(DashboardActivity.this, LaporanActivity.class))
        );
    }
}