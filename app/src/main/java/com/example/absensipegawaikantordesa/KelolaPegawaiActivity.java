package com.example.absensipegawaikantordesa;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;
import com.android.volley.*;
import com.android.volley.toolbox.*;

import org.json.*;

import java.util.*;

public class KelolaPegawaiActivity extends AppCompatActivity {

    RecyclerView recyclerPegawai;
    PegawaiAdapter adapter;
    List<Pegawai> listPegawai;
    String url = ApiConfig.URL_GET_PEGAWAI; // IP KE API_CONFIG

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kelola_pegawai);

        recyclerPegawai = findViewById(R.id.recyclerPegawai);
        recyclerPegawai.setLayoutManager(new LinearLayoutManager(this));
        listPegawai = new ArrayList<>();

        loadDataPegawai();
    }

    private void loadDataPegawai() {
        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONArray jsonArray = new JSONArray(response);
                        listPegawai.clear();
                        for (int i = 0; i < jsonArray.length(); i++) {
                            JSONObject obj = jsonArray.getJSONObject(i);
                            Pegawai p = new Pegawai(
                                    obj.getString("id"),
                                    obj.getString("nama"),
                                    obj.getString("nip"),
                                    obj.getString("jabatan"),
                                    obj.getString("no_hp")
                            );
                            listPegawai.add(p);
                        }
                        adapter = new PegawaiAdapter(KelolaPegawaiActivity.this, listPegawai);
                        recyclerPegawai.setAdapter(adapter);
                    } catch (JSONException e) {
                        Toast.makeText(this, "Gagal parsing data", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Gagal ambil data", Toast.LENGTH_SHORT).show());

        Volley.newRequestQueue(this).add(request);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDataPegawai(); // refresh data otomatis setiap kembali ke halaman ini
    }

}
