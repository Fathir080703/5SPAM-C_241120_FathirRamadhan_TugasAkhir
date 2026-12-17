package com.fathir.kasir;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CategoryFormActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_form_category);
        DbHelper db = new DbHelper(this);
        long id = getIntent().getLongExtra("id", -1);
        setTitle(id < 0 ? "Tambah Kategori" : "Ubah Kategori");
        EditText et = findViewById(R.id.etName);
        if (id >= 0) et.setText(db.categoryName(id));
        findViewById(R.id.btnSave).setOnClickListener(v -> {
            String n = et.getText().toString().trim();
            if (n.isEmpty()) { et.setError("Nama kategori wajib diisi"); return; }
            boolean ok;
            try {
                ok = id < 0 ? db.insertCategory(n) > 0 : db.updateCategory(id, n);
            } catch (Exception e) { ok = false; }
            if (!ok) { Toast.makeText(this, "Gagal menyimpan: nama kategori sudah ada", Toast.LENGTH_LONG).show(); return; }
            Toast.makeText(this, "Kategori berhasil disimpan", Toast.LENGTH_SHORT).show();
            finish();
        });
    }
}
