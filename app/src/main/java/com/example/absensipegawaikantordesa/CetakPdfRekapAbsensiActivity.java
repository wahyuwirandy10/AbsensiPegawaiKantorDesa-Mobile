package com.example.absensipegawaikantordesa;

import android.content.ContentValues;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CetakPdfRekapAbsensiActivity extends AppCompatActivity {

    private static final String URL_ABSENSI = ApiConfig.URL_CETAK_PDF;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ambilDataDariServer();
    }

    private void ambilDataDariServer() {
        RequestQueue queue = Volley.newRequestQueue(this);
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, URL_ABSENSI, null,
                this::buatPdfDariJson,
                error -> Toast.makeText(this, "Gagal ambil data: " + error.getMessage(), Toast.LENGTH_LONG).show()
        );

        queue.add(request);
    }

    private void buatPdfDariJson(JSONArray array) {
        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        int pageWidth = 595, pageHeight = 842;
        int startY = 80;

        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create();
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        paint.setTextAlign(Paint.Align.LEFT);

        // Judul
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(18);
        canvas.drawText("REKAPITULASI ABSENSI PEGAWAI", 150, startY, paint);

        // Tanggal
        paint.setTypeface(Typeface.DEFAULT);
        paint.setTextSize(12);
        String tanggal = new SimpleDateFormat("EEEE, dd MMMM yyyy", new Locale("id", "ID")).format(new Date());
        canvas.drawText("Tanggal Cetak: " + tanggal, 50, startY + 25, paint);

        // Header Tabel
        int y = startY + 60;
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextSize(11);
        canvas.drawText("No", 50, y, paint);
        canvas.drawText("NIP", 80, y, paint);
        canvas.drawText("Nama", 160, y, paint);
        canvas.drawText("Tanggal", 270, y, paint);
        canvas.drawText("Waktu", 350, y, paint);
        canvas.drawText("Keterangan", 470, y, paint);

        paint.setTypeface(Typeface.DEFAULT);
        paint.setTextSize(10);
        y += 15;

        try {
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);

                String nip = o.getString("nip");
                String nama = o.getString("nama");
                String tanggalAbsensi = o.getString("tanggal");
                String waktu = o.getString("waktu");
                String ket = o.getString("keterangan");

                canvas.drawText(String.valueOf(i + 1), 50, y, paint);
                canvas.drawText(nip, 80, y, paint);
                canvas.drawText(nama, 160, y, paint);
                canvas.drawText(tanggalAbsensi, 270, y, paint);
                canvas.drawText(waktu, 350, y, paint);
                canvas.drawText(ket, 470, y, paint);

                y += 15;

                if (y > 800 && i != array.length() - 1) {
                    pdfDocument.finishPage(page);
                    pageInfo = new PdfDocument.PageInfo.Builder(pageWidth, pageHeight, (i / 45) + 2).create();
                    page = pdfDocument.startPage(pageInfo);
                    canvas = page.getCanvas();
                    y = 50;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        pdfDocument.finishPage(page);

        // Simpan PDF
        String tanggalFile = new SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(new Date());
        String fileName = "RekapAbsensi_" + tanggalFile + ".pdf";

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
                values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
                values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/RekapAbsensi");

                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri != null) {
                    OutputStream outputStream = getContentResolver().openOutputStream(uri);
                    if (outputStream != null) {
                        pdfDocument.writeTo(outputStream);
                        outputStream.close();
                        Toast.makeText(this, "PDF berhasil disimpan di Download/RekapAbsensi", Toast.LENGTH_LONG).show();
                    }
                }
            } else {
                // Untuk Android < Q
                File dir = new File(Environment.getExternalStoragePublicDirectory(
                        Environment.DIRECTORY_DOWNLOADS), "RekapAbsensi");

                if (!dir.exists()) {
                    dir.mkdirs();
                }

                File file = new File(dir, fileName);
                OutputStream outputStream = new FileOutputStream(file);
                pdfDocument.writeTo(outputStream);
                outputStream.close();
                Toast.makeText(this, "PDF disimpan di: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
            }

        } catch (Exception e) {
            Toast.makeText(this, "Gagal menyimpan PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }

        pdfDocument.close();
    }
}
