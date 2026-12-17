package com.fathir.kasir;

import android.database.Cursor;

/** Menampilkan data gabungan dua tabel (JOIN products + categories). */
public class ProductListActivity extends BaseListActivity {
    protected String screenTitle() { return "Produk"; }
    protected String emptyText() { return "Belum ada produk.\nKetuk + untuk menambah."; }
    protected String deleteName() { return "Produk"; }
    protected Class<?> formClass() { return ProductFormActivity.class; }
    protected Cursor query(String k) { return db.productsJoin(k); }
    protected Row toRow(Cursor c) {
        return new Row(c.getLong(0), c.getString(1),
                c.getString(4) + " • " + MainActivity.rupiah(c.getLong(2)) + " • stok " + c.getInt(3));
    }
    protected String delete(long id) {
        return db.deleteProduct(id) ? null : "produk sudah dipakai di transaksi";
    }
}
