package com.example.absensipegawaikantordesa;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class AdminHomeActivity extends AppCompatActivity {

    Button btnTambahDataPegawai, btnGenerateQR, btnLihatRekap, btnKelolaPegawai, btnLokasi, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home);

        btnTambahDataPegawai = findViewById(R.id.btnTambahDataPegawai);
        btnGenerateQR = findViewById(R.id.btnGenerateQR);
        btnLihatRekap = findViewById(R.id.btnLihatRekap);
        btnKelolaPegawai = findViewById(R.id.btnKelolaPegawai);
        btnLokasi = findViewById(R.id.btnLokasi);
        btnLogout = findViewById(R.id.btnLogout);

        btnTambahDataPegawai.setOnClickListener(v -> {
            // arahkan ke halaman generate QR
            startActivity(new Intent(this, TambahDataPegawaiActivity.class));
        });

        btnGenerateQR.setOnClickListener(v -> {
            // arahkan ke halaman generate QR
            startActivity(new Intent(this, GanerateQRActivity.class));
        });

        btnLihatRekap.setOnClickListener(v -> {
            // arahkan ke halaman rekap absensi
            startActivity(new Intent(this, RekapAbsensiActivity.class));
        });

        btnKelolaPegawai.setOnClickListener(v -> {
            // arahkan ke halaman kelola pegawai
            startActivity(new Intent(this, KelolaPegawaiActivity.class));
        });

        btnLokasi.setOnClickListener(v -> {
            // arahkan ke halaman rekap absensi
            startActivity(new Intent(this, EditLokasiActivity.class));
        });

        btnLogout.setOnClickListener(v -> {
            // Ini arah ke logout yaaaa!
            startActivity(new Intent(this, LoginActivity.class));
        });
    }
}
