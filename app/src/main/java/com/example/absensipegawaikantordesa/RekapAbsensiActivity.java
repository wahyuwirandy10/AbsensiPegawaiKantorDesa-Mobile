package com.example.absensipegawaikantordesa;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class RekapAbsensiActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    List<AbsensiModel> absensiList = new ArrayList<>();
    AbsensiAdapter adapter;
    Button btnCetakPdf;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rekap_absensi);

        recyclerView = findViewById(R.id.recyclerViewRekap);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AbsensiAdapter(absensiList);
        recyclerView.setAdapter(adapter);

        btnCetakPdf = findViewById(R.id.btnCetakPdf);
        btnCetakPdf.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(RekapAbsensiActivity.this, CetakPdfRekapAbsensiActivity.class);
                startActivity(intent);
            }
        });

        ambilDataAbsensi();
    }

    private void ambilDataAbsensi() {
        String url = ApiConfig.URL_GET_REKAP;

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONArray array = new JSONArray(response);
                        for (int i = 0; i < array.length(); i++) {
                            JSONObject obj = array.getJSONObject(i);
                            absensiList.add(new AbsensiModel(
                                    obj.getString("nip"),
                                    obj.getString("nama"),
                                    obj.getString("tanggal"),
                                    obj.getString("waktu"),
                                    obj.getString("lokasi"),
                                    obj.getString("keterangan"),
                                    obj.getString("kode_qr")
                            ));
                        }
                        adapter.notifyDataSetChanged();
                    } catch (Exception e) {
                        Toast.makeText(this, "Gagal parsing data", Toast.LENGTH_SHORT).show();
                        Log.e("Rekap", "JSON error: " + e.getMessage());
                    }
                },
                error -> {
                    Toast.makeText(this, "Gagal ambil data", Toast.LENGTH_SHORT).show();
                    Log.e("Rekap", "Volley error: " + error.getMessage());
                });

        Volley.newRequestQueue(this).add(request);
    }
}
