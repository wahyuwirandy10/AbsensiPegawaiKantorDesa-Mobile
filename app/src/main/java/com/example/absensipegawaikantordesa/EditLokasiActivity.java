package com.example.absensipegawaikantordesa;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import okhttp3.*;

import org.json.JSONObject;
import java.io.IOException;

public class EditLokasiActivity extends AppCompatActivity {

    EditText etLatitude, etLongitude, etJangkauan;
    Button btnSimpan;

    String URL_GET = ApiConfig.URL_GET_LOKASI_KANTOR;
    String URL_UPDATE = ApiConfig.URL_UPDATE_LOKASI_KANTOR;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_lokasi);

        etLatitude = findViewById(R.id.etLatitude);
        etLongitude = findViewById(R.id.etLongitude);
        etJangkauan = findViewById(R.id.etJangkauan);
        btnSimpan = findViewById(R.id.btnSimpan);

        loadLokasi();

        btnSimpan.setOnClickListener(v -> updateLokasi());
    }

    void loadLokasi() {
        OkHttpClient client = new OkHttpClient();
        Request request = new Request.Builder().url(URL_GET).build();

        client.newCall(request).enqueue(new Callback() {
            public void onResponse(Call call, Response response) throws IOException {
                String json = response.body().string();
                runOnUiThread(() -> {
                    try {
                        JSONObject obj = new JSONObject(json);
                        if (obj.getBoolean("success")) {
                            etLatitude.setText(obj.getString("latitude"));
                            etLongitude.setText(obj.getString("longitude"));
                            etJangkauan.setText(obj.getString("jangkauan"));
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }

            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(EditLokasiActivity.this, "Gagal ambil data", Toast.LENGTH_SHORT).show());
            }
        });
    }

    void updateLokasi() {
        String lat = etLatitude.getText().toString();
        String lng = etLongitude.getText().toString();
        String jangkauan = etJangkauan.getText().toString();

        OkHttpClient client = new OkHttpClient();
        RequestBody formBody = new FormBody.Builder()
                .add("latitude", lat)
                .add("longitude", lng)
                .add("jangkauan", jangkauan)
                .build();

        Request request = new Request.Builder()
                .url(URL_UPDATE)
                .post(formBody)
                .build();

        client.newCall(request).enqueue(new Callback() {
            public void onResponse(Call call, Response response) throws IOException {
                String json = response.body().string();
                runOnUiThread(() -> {
                    try {
                        JSONObject obj = new JSONObject(json);
                        Toast.makeText(EditLokasiActivity.this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }

            public void onFailure(Call call, IOException e) {
                runOnUiThread(() -> Toast.makeText(EditLokasiActivity.this, "Gagal simpan data", Toast.LENGTH_SHORT).show());
            }
        });
    }
}
