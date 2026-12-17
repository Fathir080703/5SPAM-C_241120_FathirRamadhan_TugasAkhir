package com.fathir.kasir;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ProductFormActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_form_product);
        DbHelper db = new DbHelper(this);
        long id = getIntent().getLongExtra("id", -1);
        setTitle(id < 0 ? "Tambah Produk" : "Ubah Produk");
        EditText etName = findViewById(R.id.etName), etPrice = findViewById(R.id.etPrice), etStock = findViewById(R.id.etStock);
        Spinner sp = findViewById(R.id.spCategory);

        List<Long> ids = new ArrayList<>();
        List<String> names = new ArrayList<>();
        try (Cursor c = db.categories("")) {
            while (c.moveToNext()) { ids.add(c.getLong(0)); names.add(c.getString(1)); }
        }
        sp.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names));

        if (id >= 0) {
            try (Cursor c = db.productById(id)) {
                if (c.moveToFirst()) {
                    etName.setText(c.getString(0)); etPrice.setText(String.valueOf(c.getLong(1)));
                    etStock.setText(String.valueOf(c.getInt(2)));
                    sp.setSelection(ids.indexOf(c.getLong(3)));
                }
            }
        }

        findViewById(R.id.btnSave).setOnClickListener(v -> {
            String n = etName.getText().toString().trim();
            if (ids.isEmpty()) { Toast.makeText(this, "Gagal: tambahkan kategori terlebih dahulu", Toast.LENGTH_LONG).show(); return; }
            if (n.isEmpty()) { etName.setError("Nama produk wajib diisi"); return; }
            long price; int stock;
            try { price = Long.parseLong(etPrice.getText().toString().trim()); if (price <= 0) throw new NumberFormatException(); }
            catch (NumberFormatException e) { etPrice.setError("Harga harus angka lebih dari 0"); return; }
            try { stock = Integer.parseInt(etStock.getText().toString().trim()); if (stock < 0) throw new NumberFormatException(); }
            catch (NumberFormatException e) { etStock.setError("Stok harus angka 0 atau lebih"); return; }
            long cat = ids.get(sp.getSelectedItemPosition());
            boolean ok = id < 0 ? db.insertProduct(n, price, stock, cat) > 0 : db.updateProduct(id, n, price, stock, cat);
            if (!ok) { Toast.makeText(this, "Gagal menyimpan produk", Toast.LENGTH_LONG).show(); return; }
            Toast.makeText(this, "Produk berhasil disimpan", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
