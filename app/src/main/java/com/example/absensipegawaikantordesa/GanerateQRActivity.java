package com.example.absensipegawaikantordesa;

import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.qrcode.QRCodeWriter;

import org.json.JSONObject;

import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;

public class GanerateQRActivity extends AppCompatActivity {

    EditText etKodeAbsen;
    ImageView qrImageView;
    Button btnSimpanQR;
    Bitmap qrBitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_generate_qr);

        etKodeAbsen = findViewById(R.id.etKodeAbsen);
        qrImageView = findViewById(R.id.qrImageView);
        btnSimpanQR = findViewById(R.id.btnSimpanQR);

        // Minta izin simpan
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
        }

        // Generate otomatis saat input berubah
        etKodeAbsen.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                String kode = s.toString().trim();
                if (!kode.isEmpty()) {
                    generateQRImage(kode);
                } else {
                    qrImageView.setImageBitmap(null);
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Simpan ke galeri + database saat tombol diklik
        btnSimpanQR.setOnClickListener(v -> {
            String kode = etKodeAbsen.getText().toString().trim();
            if (kode.isEmpty()) {
                Toast.makeText(this, "Kode QR tidak boleh kosong", Toast.LENGTH_SHORT).show();
                return;
            }

            if (qrBitmap != null) {
                simpanQRKeGaleri(qrBitmap);
                simpanKodeQRkeDatabase(kode); // Kirim ke server
            } else {
                Toast.makeText(this, "QR belum digenerate", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void generateQRImage(String text) {
        QRCodeWriter writer = new QRCodeWriter();
        try {
            int size = 500;
            com.google.zxing.common.BitMatrix bitMatrix = writer.encode(text, BarcodeFormat.QR_CODE, size, size);
            qrBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565);

            for (int x = 0; x < size; x++) {
                for (int y = 0; y < size; y++) {
                    qrBitmap.setPixel(x, y, bitMatrix.get(x, y) ? android.graphics.Color.BLACK : android.graphics.Color.WHITE);
                }
            }

            qrImageView.setImageBitmap(qrBitmap);
        } catch (WriterException e) {
            e.printStackTrace();
        }
    }

    private void simpanQRKeGaleri(Bitmap bitmap) {
        String namaFile = "QR_Custom_" + System.currentTimeMillis() + ".png";
        OutputStream fos;

        try {
            ContentValues values = new ContentValues();
            values.put(MediaStore.Images.Media.DISPLAY_NAME, namaFile);
            values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
            values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/QRAbsensi");

            fos = getContentResolver().openOutputStream(getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values));
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            fos.close();

            Toast.makeText(this, "QR berhasil disimpan di Galeri", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Gagal simpan QR: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void simpanKodeQRkeDatabase(String kodeQR) {
        String url = ApiConfig.URL_GENERATE_QR; // GANTI IP SESUAI SERVER/XAMPP

        StringRequest request = new StringRequest(
                Request.Method.POST,
                url,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        String status = obj.getString("status");
                        String message = obj.getString("message");
                        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Gagal parsing respon", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> {
                    error.printStackTrace();
                    Toast.makeText(this, "Gagal kirim ke server", Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("kode_qr", kodeQR);
                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }
}
