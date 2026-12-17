package com.fathir.kasir;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/** Layar daftar generik: cari/filter, kondisi kosong, edit, hapus dengan konfirmasi. */
public abstract class BaseListActivity extends AppCompatActivity {
    protected DbHelper db;
    private final List<Row> rows = new ArrayList<>();
    private RecyclerView.Adapter<VH> adapter;
    private TextView tvEmpty;
    private EditText etSearch;

    static class Row {
        long id; String title, subtitle;
        Row(long id, String t, String s) { this.id = id; title = t; subtitle = s; }
    }

    protected abstract String screenTitle();
    protected abstract String emptyText();
    protected abstract String deleteName();
    protected abstract Class<?> formClass();
    /** Isi daftar dari cursor hasil query (boleh query JOIN). */
    protected abstract Cursor query(String keyword);
    protected abstract Row toRow(Cursor c);
    /** @return pesan hasil hapus: null jika berhasil, selain itu alasan gagal */
    protected abstract String delete(long id);

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (!new Session(this).isLoggedIn()) { finish(); return; }
        setContentView(R.layout.activity_list);
        setTitle(screenTitle());
        db = new DbHelper(this);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvEmpty.setText(emptyText());
        etSearch = findViewById(R.id.etSearch);
        RecyclerView rv = findViewById(R.id.rv);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecyclerView.Adapter<VH>() {
            @Override public VH onCreateViewHolder(ViewGroup p, int t) {
                return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_row, p, false));
            }
            @Override public void onBindViewHolder(VH h, int i) {
                Row r = rows.get(i);
                h.title.setText(r.title);
                h.sub.setText(r.subtitle);
                h.edit.setOnClickListener(v -> openForm(r.id));
                h.del.setOnClickListener(v -> confirmDelete(r));
            }
            @Override public int getItemCount() { return rows.size(); }
        };
        rv.setAdapter(adapter);
        findViewById(R.id.fabAdd).setOnClickListener(v -> openForm(-1));
        etSearch.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { reload(); }
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override protected void onResume() { super.onResume(); if (db != null) reload(); }

    private void openForm(long id) {
        startActivity(new Intent(this, formClass()).putExtra("id", id));
    }

    private void confirmDelete(Row r) {
        new AlertDialog.Builder(this).setTitle("Hapus " + deleteName())
                .setMessage("Hapus \"" + r.title + "\"? Tindakan ini tidak dapat dibatalkan.")
                .setPositiveButton("Hapus", (d, w) -> {
                    String err = delete(r.id);
                    if (err == null) Toast.makeText(this, "Berhasil dihapus", Toast.LENGTH_SHORT).show();
                    else Toast.makeText(this, "Gagal menghapus: " + err, Toast.LENGTH_LONG).show();
                    reload();
                }).setNegativeButton("Batal", null).show();
    }

    private void reload() {
        rows.clear();
        try (Cursor c = query(etSearch.getText().toString().trim())) {
            while (c.moveToNext()) rows.add(toRow(c));
        }
        adapter.notifyDataSetChanged();
        tvEmpty.setVisibility(rows.isEmpty() ? View.VISIBLE : View.GONE);
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, sub; View edit, del;
        VH(View v) {
            super(v);
            title = v.findViewById(R.id.tvTitle); sub = v.findViewById(R.id.tvSub);
            edit = v.findViewById(R.id.btnEdit); del = v.findViewById(R.id.btnDelete);
        }
    }
}
