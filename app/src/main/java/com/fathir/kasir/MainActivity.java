package com.fathir.kasir;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.text.NumberFormat;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private DbHelper db;
    private Session session;
    private TextView tvWelcome, tvSummary;

    public static String rupiah(long v) {
        return "Rp " + NumberFormat.getInstance(new Locale("id", "ID")).format(v);
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        session = new Session(this);
        if (!session.isLoggedIn()) { toLogin(); return; }
        setContentView(R.layout.activity_main);
        setTitle("KasirKu");
        db = new DbHelper(this);
        tvWelcome = findViewById(R.id.tvWelcome);
        tvSummary = findViewById(R.id.tvSummary);
        findViewById(R.id.btnCategories).setOnClickListener(v -> startActivity(new Intent(this, CategoryListActivity.class)));
        findViewById(R.id.btnProducts).setOnClickListener(v -> startActivity(new Intent(this, ProductListActivity.class)));
        findViewById(R.id.btnTransactions).setOnClickListener(v -> startActivity(new Intent(this, TransactionListActivity.class)));
        findViewById(R.id.btnLogout).setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Logout").setMessage("Yakin ingin keluar?")
                .setPositiveButton("Ya", (d, w) -> {
                    session.logout();
                    Toast.makeText(this, "Berhasil logout", Toast.LENGTH_SHORT).show();
                    toLogin();
                }).setNegativeButton("Batal", null).show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (db == null) return;
        tvWelcome.setText("Halo, " + session.username() + "!");
        tvSummary.setText("Kategori: " + db.count("categories") + "\nProduk: " + db.count("products")
                + "\nTransaksi: " + db.count("transactions") + "\nTotal penjualan: " + rupiah(db.totalRevenue()));
    }

    private void toLogin() {
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
