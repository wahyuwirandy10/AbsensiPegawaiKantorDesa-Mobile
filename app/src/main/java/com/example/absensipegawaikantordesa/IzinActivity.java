package com.example.absensipegawaikantordesa;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class IzinActivity extends AppCompatActivity {

    EditText etNama, etNIP, etTanggal, etAlasan;
    Button btnKirim;

    String urlKirim = ApiConfig.URL_IZIN; // GANTI IP!

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_izin);

        etNama = findViewById(R.id.etNama);
        etNIP = findViewById(R.id.etNIP);
        etTanggal = findViewById(R.id.etTanggal);
        etAlasan = findViewById(R.id.etAlasan);
        btnKirim = findViewById(R.id.btnKirim);

        etTanggal.setOnClickListener(v -> showDatePicker());

        btnKirim.setOnClickListener(v -> {
            String nama = etNama.getText().toString().trim();
            String nip = etNIP.getText().toString().trim();
            String tanggal = etTanggal.getText().toString().trim();
            String alasan = etAlasan.getText().toString().trim();

            if (nama.isEmpty() || nip.isEmpty() || tanggal.isEmpty() || alasan.isEmpty()) {
                Toast.makeText(this, "Lengkapi semua data", Toast.LENGTH_SHORT).show();
                return;
            }

            kirimIzin(nama, nip, tanggal, alasan);
        });
    }

    private void showDatePicker() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        new DatePickerDialog(this, (view, year1, month1, dayOfMonth) -> {
            String tgl = year1 + "-" + (month1 + 1) + "-" + dayOfMonth;
            etTanggal.setText(tgl);
        }, year, month, day).show();
    }

    private void kirimIzin(String nama, String nip, String tanggal, String alasan) {
        StringRequest request = new StringRequest(Request.Method.POST, urlKirim,
                response -> {
                    Toast.makeText(this, "Izin berhasil dikirim", Toast.LENGTH_SHORT).show();
                    finish();
                },
                error -> Toast.makeText(this, "Gagal kirim: " + error.getMessage(), Toast.LENGTH_SHORT).show()
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> data = new HashMap<>();
                data.put("nama", nama);
                data.put("nip", nip);
                data.put("tanggal", tanggal);
                data.put("alasan", alasan);
                return data;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}
