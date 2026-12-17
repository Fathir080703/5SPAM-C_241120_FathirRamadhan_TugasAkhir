package com.fathir.kasir;

import android.database.Cursor;

/** JOIN transactions + products + users. */
public class TransactionListActivity extends BaseListActivity {
    protected String screenTitle() { return "Transaksi"; }
    protected String emptyText() { return "Belum ada transaksi.\nKetuk + untuk membuat transaksi."; }
    protected String deleteName() { return "Transaksi"; }
    protected Class<?> formClass() { return TransactionFormActivity.class; }
    protected Cursor query(String k) { return db.transactionsJoin(k); }
    protected Row toRow(Cursor c) {
        return new Row(c.getLong(0), c.getString(1) + " x" + c.getInt(2),
                MainActivity.rupiah(c.getLong(3)) + " • " + c.getString(4) + " • kasir: " + c.getString(5));
    }
    protected String delete(long id) {
        return db.deleteTransaction(id) ? null : "data tidak ditemukan";
    }
}
