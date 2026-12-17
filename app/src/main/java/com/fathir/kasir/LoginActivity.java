package com.fathir.kasir;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    private DbHelper db;
    private Session session;
    private EditText etUser, etPass;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DbHelper(this);
        session = new Session(this);
        if (session.isLoggedIn()) { goMain(); return; }
        setContentView(R.layout.activity_login);
        etUser = findViewById(R.id.etUsername);
        etPass = findViewById(R.id.etPassword);
        ((Button) findViewById(R.id.btnLogin)).setOnClickListener(v -> doLogin());
        findViewById(R.id.btnToRegister).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void doLogin() {
        String u = etUser.getText().toString().trim();
        String p = etPass.getText().toString();
        if (u.isEmpty()) { etUser.setError("Username wajib diisi"); return; }
        if (p.isEmpty()) { etPass.setError("Password wajib diisi"); return; }
        long id = db.login(u, p);
        if (id < 0) {
            Toast.makeText(this, "Login gagal: username atau password salah", Toast.LENGTH_LONG).show();
            etPass.setText("");
            return;
        }
        session.login(id, u);
        Toast.makeText(this, "Login berhasil. Selamat datang, " + u, Toast.LENGTH_SHORT).show();
        goMain();
    }

    private void goMain() {
        Intent i = new Intent(this, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
