package com.example.absensipegawaikantordesa;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.android.volley.*;
import com.android.volley.toolbox.*;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class EditPegawaiActivity extends AppCompatActivity {

    EditText etNama, etNip, etJabatan, etNoHp;
    Button btnSimpan;
    String id, urlUpdate = ApiConfig.URL_UPDATE_PEGAWAI;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_pegawai);

        etNama = findViewById(R.id.etNama);
        etNip = findViewById(R.id.etNip);
        etJabatan = findViewById(R.id.etJabatan);
        etNoHp = findViewById(R.id.etNoHp);
        btnSimpan = findViewById(R.id.btnSimpan);

        // Ambil data dari Intent
        id = getIntent().getStringExtra("id");
        etNama.setText(getIntent().getStringExtra("nama"));
        etNip.setText(getIntent().getStringExtra("nip"));
        etJabatan.setText(getIntent().getStringExtra("jabatan"));
        etNoHp.setText(getIntent().getStringExtra("no_hp"));

        btnSimpan.setOnClickListener(v -> updateDataPegawai());
    }

    private void updateDataPegawai() {
        ProgressDialog pd = new ProgressDialog(this);
        pd.setMessage("Menyimpan...");
        pd.setCancelable(false);
        pd.show();

        StringRequest request = new StringRequest(Request.Method.POST, urlUpdate,
                response -> {
                    pd.dismiss();
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        String status = jsonObject.getString("status");
                        String message = jsonObject.getString("message");

                        Toast.makeText(EditPegawaiActivity.this, message, Toast.LENGTH_SHORT).show();

                        if (status.equals("success")) {
                            finish(); // kembali jika berhasil
                        }

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(EditPegawaiActivity.this, "Gagal parsing respon", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    pd.dismiss();
                    Toast.makeText(EditPegawaiActivity.this, "Gagal koneksi ke server", Toast.LENGTH_SHORT).show();
                }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> param = new HashMap<>();
                param.put("id", id);
                param.put("nama", etNama.getText().toString());
                param.put("nip", etNip.getText().toString());
                param.put("jabatan", etJabatan.getText().toString());
                param.put("no_hp", etNoHp.getText().toString());
                return param;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}
