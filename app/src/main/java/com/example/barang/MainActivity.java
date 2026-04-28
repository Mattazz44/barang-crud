package com.example.barang;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.*;

import android.os.Bundle;
import android.widget.*;
import android.util.Log;

import java.util.*;

import retrofit2.*;

public class MainActivity extends AppCompatActivity {

    ApiService api;

    EditText etNama, etHarga, etStok;
    public Button btnTambah; // Dibuat public agar bisa diakses dari adapter
    RecyclerView recycler;

    List<Barang> list = new ArrayList<>();
    BarangAdapter adapter;

    public String selectedId = null; // Dibuat public agar bisa diakses dari adapter

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        api = ApiClient.getClient().create(ApiService.class);

        etNama = findViewById(R.id.etNama);
        etHarga = findViewById(R.id.etHarga);
        etStok = findViewById(R.id.etStok);
        btnTambah = findViewById(R.id.btnTambah);
        recycler = findViewById(R.id.recyclerBarang);

        recycler.setLayoutManager(new LinearLayoutManager(this));

        adapter = new BarangAdapter(list, api, this);
        recycler.setAdapter(adapter);

        loadData();

        btnTambah.setOnClickListener(v -> {

            String nama = etNama.getText().toString().trim();
            String hargaStr = etHarga.getText().toString().trim();
            String stokStr = etStok.getText().toString().trim();

            if (nama.isEmpty() || hargaStr.isEmpty() || stokStr.isEmpty()) {
                Toast.makeText(this, "Isi semua field!", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int harga = Integer.parseInt(hargaStr);
                int stok = Integer.parseInt(stokStr);

                Barang b = new Barang(nama, harga, stok);

                if (selectedId == null) {
                    // MODE TAMBAH
                    api.tambahBarang(b).enqueue(new Callback<Barang>() {
                        @Override
                        public void onResponse(Call<Barang> c, Response<Barang> r) {
                            if (r.isSuccessful()) {
                                Toast.makeText(MainActivity.this, "Berhasil tambah", Toast.LENGTH_SHORT).show();
                                clearInput();
                                loadData();
                            } else {
                                Toast.makeText(MainActivity.this, "Gagal simpan: " + r.message(), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Barang> c, Throwable t) {
                            Log.e("API_ERROR", "Tambah gagal", t);
                            Toast.makeText(MainActivity.this, "Error koneksi!", Toast.LENGTH_SHORT).show();
                        }
                    });
                } else {
                    // MODE UPDATE
                    api.updateBarang(selectedId, b).enqueue(new Callback<Barang>() {
                        @Override
                        public void onResponse(Call<Barang> c, Response<Barang> r) {
                            if (r.isSuccessful()) {
                                Toast.makeText(MainActivity.this, "Berhasil update", Toast.LENGTH_SHORT).show();
                                clearInput();
                                loadData();
                            } else {
                                Toast.makeText(MainActivity.this, "Gagal update: " + r.message(), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(Call<Barang> c, Throwable t) {
                            Log.e("API_ERROR", "Update gagal", t);
                            Toast.makeText(MainActivity.this, "Error koneksi!", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Harga dan Stok harus berupa angka!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    public void loadData() {
        api.getBarang().enqueue(new Callback<List<Barang>>() {
            @Override
            public void onResponse(Call<List<Barang>> c, Response<List<Barang>> r) {
                if (r.isSuccessful() && r.body() != null) {
                    list.clear();
                    list.addAll(r.body());
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onFailure(Call<List<Barang>> c, Throwable t) {
                Log.e("API_ERROR", "Gagal load data", t);
            }
        });
    }

    private void clearInput() {
        etNama.setText("");
        etHarga.setText("");
        etStok.setText("");
        selectedId = null;
        btnTambah.setText("Tambah");
    }
}