package com.fathir.kasir;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * SQLite: 4 tabel (users, categories, products, transactions), 3 FOREIGN KEY:
 *  products.category_id -> categories.id
 *  transactions.product_id -> products.id
 *  transactions.user_id -> users.id
 */
public class DbHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "kasirku.db";
    public static final int DB_VERSION = 1;

    public DbHelper(Context c) { super(c, DB_NAME, null, DB_VERSION); }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "username TEXT NOT NULL UNIQUE, full_name TEXT NOT NULL, password_hash TEXT NOT NULL)");
        db.execSQL("CREATE TABLE categories (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL UNIQUE)");
        db.execSQL("CREATE TABLE products (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "name TEXT NOT NULL, price INTEGER NOT NULL, stock INTEGER NOT NULL, " +
                "category_id INTEGER NOT NULL, " +
                "FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT)");
        db.execSQL("CREATE TABLE transactions (id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "product_id INTEGER NOT NULL, user_id INTEGER NOT NULL, quantity INTEGER NOT NULL, " +
                "total INTEGER NOT NULL, created_at TEXT NOT NULL, " +
                "FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT, " +
                "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int o, int n) {
        db.execSQL("DROP TABLE IF EXISTS transactions");
        db.execSQL("DROP TABLE IF EXISTS products");
        db.execSQL("DROP TABLE IF EXISTS categories");
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }

    // ---------- USERS ----------
    /** @return id user baru, -1 jika username sudah dipakai */
    public long register(String username, String fullName, String password) {
        ContentValues v = new ContentValues();
        v.put("username", username);
        v.put("full_name", fullName);
        v.put("password_hash", PasswordUtil.hash(password));
        return getWritableDatabase().insert("users", null, v);
    }

    /** @return id user jika login valid, -1 jika gagal */
    public long login(String username, String password) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT id, password_hash FROM users WHERE username = ?", new String[]{username})) {
            if (c.moveToFirst() && PasswordUtil.verify(password, c.getString(1))) return c.getLong(0);
        }
        return -1;
    }

    // ---------- CATEGORIES ----------
    public long insertCategory(String name) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        return getWritableDatabase().insert("categories", null, v);
    }
    public boolean updateCategory(long id, String name) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        return getWritableDatabase().update("categories", v, "id=?", new String[]{String.valueOf(id)}) > 0;
    }
    /** @return false jika masih dipakai produk (FOREIGN KEY) */
    public boolean deleteCategory(long id) {
        try {
            return getWritableDatabase().delete("categories", "id=?", new String[]{String.valueOf(id)}) > 0;
        } catch (android.database.sqlite.SQLiteConstraintException e) { return false; }
    }
    public Cursor categories(String q) {
        return getReadableDatabase().rawQuery(
                "SELECT c.id, c.name, (SELECT COUNT(*) FROM products p WHERE p.category_id=c.id) " +
                        "FROM categories c WHERE c.name LIKE ? ORDER BY c.name",
                new String[]{"%" + q + "%"});
    }
    public String categoryName(long id) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT name FROM categories WHERE id=?",
                new String[]{String.valueOf(id)})) { return c.moveToFirst() ? c.getString(0) : ""; }
    }

    // ---------- PRODUCTS ----------
    public long insertProduct(String name, long price, int stock, long categoryId) {
        return getWritableDatabase().insert("products", null, productValues(name, price, stock, categoryId));
    }
    public boolean updateProduct(long id, String name, long price, int stock, long categoryId) {
        return getWritableDatabase().update("products", productValues(name, price, stock, categoryId),
                "id=?", new String[]{String.valueOf(id)}) > 0;
    }
    /** @return false jika sudah dipakai transaksi (FOREIGN KEY) */
    public boolean deleteProduct(long id) {
        try {
            return getWritableDatabase().delete("products", "id=?", new String[]{String.valueOf(id)}) > 0;
        } catch (android.database.sqlite.SQLiteConstraintException e) { return false; }
    }
    private ContentValues productValues(String name, long price, int stock, long categoryId) {
        ContentValues v = new ContentValues();
        v.put("name", name); v.put("price", price); v.put("stock", stock); v.put("category_id", categoryId);
        return v;
    }
    /** JOIN products + categories. Kolom: id, name, price, stock, category_name */
    public Cursor productsJoin(String q) {
        return getReadableDatabase().rawQuery(
                "SELECT p.id, p.name, p.price, p.stock, c.name AS category_name " +
                        "FROM products p JOIN categories c ON c.id = p.category_id " +
                        "WHERE p.name LIKE ? OR c.name LIKE ? ORDER BY p.name",
                new String[]{"%" + q + "%", "%" + q + "%"});
    }
    public Cursor productById(long id) {
        return getReadableDatabase().rawQuery(
                "SELECT name, price, stock, category_id FROM products WHERE id=?", new String[]{String.valueOf(id)});
    }
    public Cursor productsForSpinner() {
        return getReadableDatabase().rawQuery("SELECT id, name, price, stock FROM products ORDER BY name", null);
    }

    // ---------- TRANSACTIONS ----------
    /** @return -1 jika stok tidak cukup */
    public long insertTransaction(long productId, long userId, int qty) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            long price; int stock;
            try (Cursor c = db.rawQuery("SELECT price, stock FROM products WHERE id=?",
                    new String[]{String.valueOf(productId)})) {
                if (!c.moveToFirst()) return -1;
                price = c.getLong(0); stock = c.getInt(1);
            }
            if (qty > stock) return -1;
            ContentValues v = new ContentValues();
            v.put("product_id", productId); v.put("user_id", userId); v.put("quantity", qty);
            v.put("total", price * qty);
            v.put("created_at", new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(new Date()));
            long id = db.insert("transactions", null, v);
            db.execSQL("UPDATE products SET stock = stock - ? WHERE id = ?", new Object[]{qty, productId});
            db.setTransactionSuccessful();
            return id;
        } finally { db.endTransaction(); }
    }

    /** Ubah jumlah beli; stok produk disesuaikan. @return false jika stok tidak cukup */
    public boolean updateTransactionQty(long id, int newQty) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            long productId; int oldQty; long price; int stock;
            try (Cursor c = db.rawQuery("SELECT t.product_id, t.quantity, p.price, p.stock FROM transactions t " +
                    "JOIN products p ON p.id=t.product_id WHERE t.id=?", new String[]{String.valueOf(id)})) {
                if (!c.moveToFirst()) return false;
                productId = c.getLong(0); oldQty = c.getInt(1); price = c.getLong(2); stock = c.getInt(3);
            }
            if (newQty - oldQty > stock) return false;
            db.execSQL("UPDATE transactions SET quantity=?, total=? WHERE id=?",
                    new Object[]{newQty, price * newQty, id});
            db.execSQL("UPDATE products SET stock = stock + ? WHERE id=?", new Object[]{oldQty - newQty, productId});
            db.setTransactionSuccessful();
            return true;
        } finally { db.endTransaction(); }
    }

    /** Hapus transaksi dan kembalikan stok. */
    public boolean deleteTransaction(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            try (Cursor c = db.rawQuery("SELECT product_id, quantity FROM transactions WHERE id=?",
                    new String[]{String.valueOf(id)})) {
                if (!c.moveToFirst()) return false;
                db.execSQL("UPDATE products SET stock = stock + ? WHERE id=?", new Object[]{c.getInt(1), c.getLong(0)});
            }
            db.delete("transactions", "id=?", new String[]{String.valueOf(id)});
            db.setTransactionSuccessful();
            return true;
        } finally { db.endTransaction(); }
    }

    /** JOIN transactions + products + users. Kolom: id, product_name, quantity, total, created_at, username */
    public Cursor transactionsJoin(String q) {
        return getReadableDatabase().rawQuery(
                "SELECT t.id, p.name, t.quantity, t.total, t.created_at, u.username " +
                        "FROM transactions t JOIN products p ON p.id=t.product_id " +
                        "JOIN users u ON u.id=t.user_id " +
                        "WHERE p.name LIKE ? OR u.username LIKE ? ORDER BY t.id DESC",
                new String[]{"%" + q + "%", "%" + q + "%"});
    }
    public Cursor transactionById(long id) {
        return getReadableDatabase().rawQuery(
                "SELECT product_id, quantity FROM transactions WHERE id=?", new String[]{String.valueOf(id)});
    }

    public long count(String table) {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT COUNT(*) FROM " + table, null)) {
            c.moveToFirst(); return c.getLong(0);
        }
    }
    public long totalRevenue() {
        try (Cursor c = getReadableDatabase().rawQuery("SELECT COALESCE(SUM(total),0) FROM transactions", null)) {
            c.moveToFirst(); return c.getLong(0);
        }
    }
}
