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

public class TransactionFormActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_form_transaction);
        DbHelper db = new DbHelper(this);
        Session session = new Session(this);
        long id = getIntent().getLongExtra("id", -1);
        setTitle(id < 0 ? "Transaksi Baru" : "Ubah Transaksi");
        EditText etQty = findViewById(R.id.etQty);
        Spinner sp = findViewById(R.id.spProduct);

        List<Long> ids = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        try (Cursor c = db.productsForSpinner()) {
            while (c.moveToNext()) {
                ids.add(c.getLong(0));
                labels.add(c.getString(1) + " (" + MainActivity.rupiah(c.getLong(2)) + ", stok " + c.getInt(3) + ")");
            }
        }
        sp.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, labels));

        if (id >= 0) {
            sp.setEnabled(false); // pada ubah, hanya jumlah yang bisa diganti
            try (Cursor c = db.transactionById(id)) {
                if (c.moveToFirst()) { sp.setSelection(ids.indexOf(c.getLong(0))); etQty.setText(String.valueOf(c.getInt(1))); }
            }
        }

        findViewById(R.id.btnSave).setOnClickListener(v -> {
            if (ids.isEmpty()) { Toast.makeText(this, "Gagal: belum ada produk", Toast.LENGTH_LONG).show(); return; }
            int qty;
            try { qty = Integer.parseInt(etQty.getText().toString().trim()); if (qty <= 0) throw new NumberFormatException(); }
            catch (NumberFormatException e) { etQty.setError("Jumlah harus angka lebih dari 0"); return; }
            boolean ok = id < 0
                    ? db.insertTransaction(ids.get(sp.getSelectedItemPosition()), session.userId(), qty) > 0
                    : db.updateTransactionQty(id, qty);
            if (!ok) { Toast.makeText(this, "Gagal: stok tidak mencukupi", Toast.LENGTH_LONG).show(); return; }
            Toast.makeText(this, "Transaksi berhasil disimpan", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
