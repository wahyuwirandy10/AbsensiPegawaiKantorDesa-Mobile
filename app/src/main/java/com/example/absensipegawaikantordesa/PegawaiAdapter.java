package com.example.absensipegawaikantordesa;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.List;

public class PegawaiAdapter extends RecyclerView.Adapter<PegawaiAdapter.ViewHolder> {

    private Context context;
    private List<Pegawai> pegawaiList;

    public PegawaiAdapter(Context context, List<Pegawai> pegawaiList) {
        this.context = context;
        this.pegawaiList = pegawaiList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_pegawai, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pegawai p = pegawaiList.get(position);
        holder.txtNama.setText(p.getNama());
        holder.txtNip.setText("NIP: " + p.getNip());
        holder.txtJabatan.setText("Jabatan: " + p.getJabatan());
        holder.txtNoHp.setText("HP: " + p.getNo_hp());

        holder.btnEdit.setOnClickListener(v -> {
            Intent i = new Intent(context, EditPegawaiActivity.class);
            i.putExtra("id", p.getId());
            i.putExtra("nama", p.getNama());
            i.putExtra("nip", p.getNip());
            i.putExtra("jabatan", p.getJabatan());
            i.putExtra("no_hp", p.getNo_hp());
            context.startActivity(i);
        });

        holder.btnHapus.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Hapus Pegawai")
                    .setMessage("Yakin ingin menghapus " + p.getNama() + "?")
                    .setPositiveButton("Hapus", (dialog, which) -> hapusData(p.getNip()))
                    .setNegativeButton("Batal", null)
                    .show();
        });
    }

    private void hapusData(String nip) {
        String url = ApiConfig.URL_DELETE_PEGAWAI + "?nip=" + nip;

        StringRequest request = new StringRequest(Request.Method.GET, url,
                response -> {
                    Toast.makeText(context, "Data berhasil dihapus", Toast.LENGTH_SHORT).show();
                    hapusDariList(nip); // Refresh list setelah hapus berhasil
                },
                error -> Toast.makeText(context, "Gagal menghapus data", Toast.LENGTH_SHORT).show()
        );

        Volley.newRequestQueue(context).add(request);
    }

    private void hapusDariList(String nip) {
        for (int i = 0; i < pegawaiList.size(); i++) {
            if (pegawaiList.get(i).getNip().equals(nip)) {
                pegawaiList.remove(i);
                notifyItemRemoved(i);
                notifyItemRangeChanged(i, pegawaiList.size());
                break;
            }
        }
    }

    @Override
    public int getItemCount() {
        return pegawaiList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtNama, txtNip, txtJabatan, txtNoHp;
        Button btnEdit, btnHapus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            txtNama = itemView.findViewById(R.id.txtNama);
            txtNip = itemView.findViewById(R.id.txtNip);
            txtJabatan = itemView.findViewById(R.id.txtJabatan);
            txtNoHp = itemView.findViewById(R.id.txtNoHp);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnHapus = itemView.findViewById(R.id.btnHapus);
        }
    }
}
