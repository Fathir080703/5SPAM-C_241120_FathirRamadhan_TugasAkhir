package com.fathir.kasir;

import android.database.Cursor;

public class CategoryListActivity extends BaseListActivity {
    protected String screenTitle() { return "Kategori"; }
    protected String emptyText() { return "Belum ada kategori.\nKetuk + untuk menambah."; }
    protected String deleteName() { return "Kategori"; }
    protected Class<?> formClass() { return CategoryFormActivity.class; }
    protected Cursor query(String k) { return db.categories(k); }
    protected Row toRow(Cursor c) { return new Row(c.getLong(0), c.getString(1), c.getInt(2) + " produk"); }
    protected String delete(long id) {
        return db.deleteCategory(id) ? null : "kategori masih dipakai oleh produk";
    }
}
