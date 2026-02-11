package com.example.absensipegawaikantordesa;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class PegawaiHomeActivity extends AppCompatActivity {

    Button btnScanAbsen, btnAjukanIzin, btnLogout;
    TextView textNamaUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pegawai_home);

        // Inisialisasi tombol
        btnScanAbsen = findViewById(R.id.btnScanAbsen);
        btnAjukanIzin = findViewById(R.id.btnAjukanIzin);
        btnLogout = findViewById(R.id.btnLogout);

        // Inisialisasi TextView untuk nama user
        textNamaUser = findViewById(R.id.textNamaUser);

        // Ambil data dari SharedPreferences
        SharedPreferences pref = getSharedPreferences("user", MODE_PRIVATE);
        String nama = pref.getString("nama", "User");

        // Tampilkan nama di TextView
        textNamaUser.setText("Selamat datang, " + nama);

        // Aksi tombol Scan Absen
        btnScanAbsen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PegawaiHomeActivity.this, ScanActivity.class);
                startActivity(intent);
            }
        });

        // Aksi tombol Ajukan Izin
        btnAjukanIzin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(PegawaiHomeActivity.this, IzinActivity.class);
                startActivity(intent);
            }
        });

        // Aksi tombol Logout
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SharedPreferences.Editor editor = pref.edit();
                editor.clear();
                editor.apply();

                Intent intent = new Intent(PegawaiHomeActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });
    }
}
