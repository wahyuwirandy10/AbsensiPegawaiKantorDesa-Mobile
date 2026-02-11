package com.example.absensipegawaikantordesa;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.tasks.Task;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ScanActivity extends AppCompatActivity {

    private static final int PERMISSION_REQUEST_CAMERA = 1;
    private static final int PERMISSION_REQUEST_LOCATION = 101;
    private static final int REQUEST_CHECK_SETTINGS = 1001;

    private double kantorLat = 0;
    private double kantorLng = 0;
    private int jangkauanMeter = 0;

    private double currentLat = 0;
    private double currentLng = 0;

    private LocationManager locationManager;
    private LocationListener locationListener;

    private ProgressDialog loading;

    private static final String URL_GET_KANTOR = ApiConfig.URL_GET_LOKASI_KANTOR;
    private static final String URL_ABSEN = ApiConfig.URL_ABSEN;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        loading = new ProgressDialog(this);
        loading.setMessage("Menyiapkan scan...");
        loading.setCancelable(false);
        loading.show();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, PERMISSION_REQUEST_CAMERA);
        } else {
            cekGPSAktif();
        }
    }

    private void cekGPSAktif() {
        LocationRequest locationRequest = LocationRequest.create()
                .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
                .setInterval(10000)
                .setFastestInterval(5000);

        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder()
                .addLocationRequest(locationRequest)
                .setAlwaysShow(true);

        Task<LocationSettingsResponse> task = LocationServices.getSettingsClient(this)
                .checkLocationSettings(builder.build());

        task.addOnSuccessListener(this, locationSettingsResponse -> {
            loadLokasiKantor();
        });

        task.addOnFailureListener(this, e -> {
            if (e instanceof ResolvableApiException) {
                try {
                    ((ResolvableApiException) e).startResolutionForResult(
                            ScanActivity.this, REQUEST_CHECK_SETTINGS);
                } catch (IntentSender.SendIntentException ex) {
                    ex.printStackTrace();
                    loading.dismiss();
                    finish();
                }
            } else {
                Toast.makeText(this, "GPS tidak tersedia di perangkat ini", Toast.LENGTH_LONG).show();
                loading.dismiss();
                finish();
            }
        });
    }

    private void loadLokasiKantor() {
        StringRequest request = new StringRequest(Request.Method.GET, URL_GET_KANTOR,
                response -> {
                    try {
                        JSONObject obj = new JSONObject(response);
                        if (obj.getBoolean("success")) {
                            kantorLat = obj.getDouble("latitude");
                            kantorLng = obj.getDouble("longitude");
                            jangkauanMeter = obj.getInt("jangkauan");
                            getCurrentLocation();
                        } else {
                            loading.dismiss();
                            Toast.makeText(this, "Gagal ambil lokasi kantor", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    } catch (Exception e) {
                        loading.dismiss();
                        Toast.makeText(this, "Error parsing lokasi kantor", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                },
                error -> {
                    loading.dismiss();
                    Toast.makeText(this, "Gagal koneksi server", Toast.LENGTH_SHORT).show();
                    finish();
                });

        Volley.newRequestQueue(this).add(request);
    }

    private void getCurrentLocation() {
        locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, PERMISSION_REQUEST_LOCATION);
            return;
        }

        // ✅ Perbaikan: coba ambil last known location biar cepat
        Location lastLocation = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
        if (lastLocation == null) {
            lastLocation = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
        }

        if (lastLocation != null) {
            currentLat = lastLocation.getLatitude();
            currentLng = lastLocation.getLongitude();
            cekJarakDanScan();
            return;
        }

        // Jika last location null, baru request update GPS
        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                currentLat = location.getLatitude();
                currentLng = location.getLongitude();
                locationManager.removeUpdates(this);
                cekJarakDanScan();
            }
        };

        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, locationListener);
    }

    private void cekJarakDanScan() {
        double jarak = hitungJarak(currentLat, currentLng, kantorLat, kantorLng);
        if (jarak > jangkauanMeter) {
            loading.dismiss();
            Toast.makeText(ScanActivity.this,
                    "Kamu berada di luar jangkauan kantor (±" + (int) jarak + "m)",
                    Toast.LENGTH_LONG).show();
            finish();
        } else {
            loading.dismiss();
            startScan();
        }
    }

    private void startScan() {
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
        integrator.setPrompt("Arahkan kamera ke QR Code");
        integrator.setBeepEnabled(true);
        integrator.setOrientationLocked(false);
        integrator.setCaptureActivity(CaptureActivityPortrait.class);
        integrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == REQUEST_CHECK_SETTINGS) {
            if (resultCode == RESULT_OK) {
                loadLokasiKantor();
            } else {
                Toast.makeText(this, "Lokasi diperlukan untuk absen", Toast.LENGTH_LONG).show();
                loading.dismiss();
                finish();
            }
            return;
        }

        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (result.getContents() != null) {
                kirimAbsen(result.getContents());
            } else {
                Toast.makeText(this, "Scan dibatalkan", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    private void kirimAbsen(String qrData) {
        SharedPreferences pref = getSharedPreferences("user", MODE_PRIVATE);
        String nip = pref.getString("nip", "");
        String nama = pref.getString("nama", "");

        if (nip.isEmpty()) {
            Toast.makeText(this, "NIP tidak ditemukan. Silakan login ulang.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        StringRequest request = new StringRequest(Request.Method.POST, URL_ABSEN,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);
                        String message = jsonResponse.getString("message");
                        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                    } catch (Exception e) {
                        Toast.makeText(this, "Terjadi kesalahan: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                    finish();
                },
                error -> {
                    Toast.makeText(this, "Gagal absen: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    finish();
                }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("nip", nip);
                params.put("nama", nama);
                params.put("kode_qr", qrData);
                params.put("lokasi", currentLat + "," + currentLng);

                SimpleDateFormat sdfTanggal = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                SimpleDateFormat sdfWaktu = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());
                params.put("tanggal", sdfTanggal.format(new Date()));
                params.put("waktu", sdfWaktu.format(new Date()));

                return params;
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    private double hitungJarak(double lat1, double lng1, double lat2, double lng2) {
        float[] results = new float[1];
        Location.distanceBetween(lat1, lng1, lat2, lng2, results);
        return results[0];
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CAMERA) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                cekGPSAktif();
            } else {
                Toast.makeText(this, "Izin kamera diperlukan untuk scan", Toast.LENGTH_LONG).show();
                finish();
            }
        }

        if (requestCode == PERMISSION_REQUEST_LOCATION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation();
            } else {
                Toast.makeText(this, "Izin lokasi diperlukan untuk absen", Toast.LENGTH_LONG).show();
                finish();
            }
        }
    }
}
