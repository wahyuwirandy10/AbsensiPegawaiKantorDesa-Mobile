package com.example.absensipegawaikantordesa;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.HashMap;
import java.util.Map;

public class TambahDataPegawaiActivity extends AppCompatActivity {

    EditText etNama, etNIP, etJabatan, etNoHp, etUsername, etPassword;
    Button btnSimpan;

    String URL_TAMBAH = ApiConfig.URL_TAMBAH_PEGAWAI;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tambah_pegawai);

        etNama = findViewById(R.id.etNama);
        etNIP = findViewById(R.id.etNIP);
        etJabatan = findViewById(R.id.etJabatan);
        etNoHp = findViewById(R.id.etNoHp);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        btnSimpan = findViewById(R.id.btnSimpan);

        btnSimpan.setOnClickListener(v -> {
            String nama = etNama.getText().toString().trim();
            String nip = etNIP.getText().toString().trim();
            String jabatan = etJabatan.getText().toString().trim();
            String no_hp = etNoHp.getText().toString().trim();
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (nama.isEmpty() || nip.isEmpty() || jabatan.isEmpty() || no_hp.isEmpty()
                    || username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Semua kolom harus diisi", Toast.LENGTH_SHORT).show();
                return;
            }

            tambahPegawai(nama, nip, jabatan, no_hp, username, password);
        });
    }

    private void tambahPegawai(String nama, String nip, String jabatan, String no_hp, String username, String password) {
        StringRequest request = new StringRequest(Request.Method.POST, URL_TAMBAH,
                response -> {
                    Toast.makeText(this, "Data pegawai berhasil ditambahkan", Toast.LENGTH_SHORT).show();
                    finish();
                },
                error -> Toast.makeText(this, "Gagal menambah data: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                // Data ke tabel pegawai
                params.put("nama", nama);
                params.put("nip", nip);
                params.put("jabatan", jabatan);
                params.put("no_hp", no_hp);
                // Data ke tabel users
                params.put("username", username);
                params.put("password", password);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}
