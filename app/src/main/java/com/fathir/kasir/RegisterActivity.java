package com.fathir.kasir;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {
    private DbHelper db;
    private EditText etName, etUser, etPass, etPass2;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_register);
        setTitle("Daftar Akun");
        db = new DbHelper(this);
        etName = findViewById(R.id.etFullName);
        etUser = findViewById(R.id.etUsername);
        etPass = findViewById(R.id.etPassword);
        etPass2 = findViewById(R.id.etPassword2);
        findViewById(R.id.btnRegister).setOnClickListener(v -> doRegister());
    }

    private void doRegister() {
        String n = etName.getText().toString().trim();
        String u = etUser.getText().toString().trim();
        String p = etPass.getText().toString();
        if (n.isEmpty()) { etName.setError("Nama wajib diisi"); return; }
        if (u.length() < 3) { etUser.setError("Username minimal 3 karakter"); return; }
        if (p.length() < 6) { etPass.setError("Password minimal 6 karakter"); return; }
        if (!p.equals(etPass2.getText().toString())) { etPass2.setError("Konfirmasi password tidak sama"); return; }
        if (db.register(u, n, p) < 0) {
            Toast.makeText(this, "Gagal: username sudah dipakai", Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(this, "Registrasi berhasil, silakan login", Toast.LENGTH_LONG).show();
        finish();
    }
}
