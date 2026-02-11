package com.example.absensipegawaikantordesa;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    EditText editUsername, editPassword;
    Button btnLogin;

    String apiUrl = ApiConfig.URL_LOGIN; // URL API login dari ApiConfig.java

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        editUsername = findViewById(R.id.editUsername);
        editPassword = findViewById(R.id.editPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            String username = editUsername.getText().toString().trim();
            String password = editPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Username dan password wajib diisi", Toast.LENGTH_SHORT).show();
            } else {
                loginUser(username, password);
            }
        });
    }

    private void loginUser(String username, String password) {
        StringRequest request = new StringRequest(Request.Method.POST, apiUrl,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        if (obj.getBoolean("status")) {
                            JSONObject data = obj.getJSONObject("data");
                            String role = data.getString("role");
                            String nama = data.getString("nama");
                            String nip = data.optString("nip", "0");

                            // Simpan ke SharedPreferences
                            SharedPreferences pref = getSharedPreferences("user", MODE_PRIVATE);
                            SharedPreferences.Editor editor = pref.edit();
                            editor.putString("nama", nama);
                            editor.putString("nip", nip);
                            editor.putString("role", role);
                            editor.apply();

                            Toast.makeText(this, "Login berhasil sebagai " + role, Toast.LENGTH_SHORT).show();

                            if (role.equalsIgnoreCase("admin")) {
                                startActivity(new Intent(this, AdminHomeActivity.class));
                            } else if (role.equalsIgnoreCase("pegawai")) {
                                startActivity(new Intent(this, PegawaiHomeActivity.class));
                            } else {
                                Toast.makeText(this, "Role tidak dikenal: " + role, Toast.LENGTH_SHORT).show();
                            }

                            finish();
                        } else {
                            String msg = obj.optString("message", "Login gagal");
                            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Kesalahan parsing: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                },
                error -> Toast.makeText(this, "Gagal koneksi ke server: " + error.getMessage(), Toast.LENGTH_LONG).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("username", username);
                params.put("password", password); // Jika server pakai MD5, dilakukan di PHP
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}
