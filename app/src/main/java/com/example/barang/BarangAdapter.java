package com.example.barang;

import android.view.*;
import android.widget.*;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class BarangAdapter extends RecyclerView.Adapter<BarangAdapter.ViewHolder> {

    List<Barang> list;
    ApiService api;
    MainActivity activity;

    public BarangAdapter(List<Barang> list, ApiService api, MainActivity activity) {
        this.list = list;
        this.api = api;
        this.activity = activity;
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNama, tvHarga, tvStok;
        Button btnDelete, btnUpdate;

        public ViewHolder(View v) {
            super(v);
            tvNama = v.findViewById(R.id.tvNama);
            tvHarga = v.findViewById(R.id.tvHarga);
            tvStok = v.findViewById(R.id.tvStok);
            btnDelete = v.findViewById(R.id.btnDelete);
            btnUpdate = v.findViewById(R.id.btnUpdate);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_barang, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder h, int i) {
        Barang b = list.get(i);

        h.tvNama.setText(b.getNama());
        h.tvHarga.setText("Harga: " + b.getHarga());
        h.tvStok.setText("Stok: " + b.getStok());

        h.btnDelete.setOnClickListener(v -> {
            api.deleteBarang(b.get_id()).enqueue(new retrofit2.Callback<Void>() {
                public void onResponse(retrofit2.Call<Void> c, retrofit2.Response<Void> r) {
                    Toast.makeText(activity, "Deleted", Toast.LENGTH_SHORT).show();
                    activity.loadData();
                }
                public void onFailure(retrofit2.Call<Void> c, Throwable t) {}
            });
        });

        h.btnUpdate.setOnClickListener(v -> {
            activity.etNama.setText(b.getNama());
            activity.etHarga.setText(String.valueOf(b.getHarga()));
            activity.etStok.setText(String.valueOf(b.getStok()));
            activity.selectedId = b.get_id();
            activity.btnTambah.setText("Update Data"); // Mengubah teks tombol agar user tahu sedang mode update
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}