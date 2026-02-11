package com.example.absensipegawaikantordesa;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AbsensiAdapter extends RecyclerView.Adapter<AbsensiAdapter.ViewHolder> {

    private List<AbsensiModel> absensiList;

    public AbsensiAdapter(List<AbsensiModel> absensiList) {
        this.absensiList = absensiList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_absensi, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AbsensiModel model = absensiList.get(position);
        holder.tvNama.setText(model.getNama());
        holder.tvNip.setText("NIP: " + model.getNip());
        holder.tvTanggal.setText("Tanggal: " + model.getTanggal());
        holder.tvWaktu.setText("Waktu: " + model.getWaktu());
        holder.tvLokasi.setText("Lokasi: " + model.getLokasi());
        holder.tvKeterangan.setText("Keterangan: " + model.getKeterangan());
    }

    @Override
    public int getItemCount() {
        return absensiList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNama, tvNip, tvTanggal, tvWaktu, tvLokasi, tvKeterangan;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNama = itemView.findViewById(R.id.tvNama);
            tvNip = itemView.findViewById(R.id.tvNip);
            tvTanggal = itemView.findViewById(R.id.tvTanggal);
            tvWaktu = itemView.findViewById(R.id.tvWaktu);
            tvLokasi = itemView.findViewById(R.id.tvLokasi);
            tvKeterangan = itemView.findViewById(R.id.tvKeterangan);
        }
    }
}
