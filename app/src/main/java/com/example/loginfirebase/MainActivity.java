package com.example.loginfirebase;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class MainActivity extends AppCompatActivity {

    private TextView txtWelcome;
    private Button btnLogout;
    private String loggedInUsername; // Simpan username yang sedang login

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        txtWelcome = findViewById(R.id.txtWelcome);
        btnLogout = findViewById(R.id.btnLogout);

        // Ambil username dari Intent
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            loggedInUsername = extras.getString("USERNAME_KEY");
            if (loggedInUsername != null && !loggedInUsername.isEmpty()) {
                txtWelcome.setText("Selamat Datang, " + loggedInUsername + "!");
            } else {
                txtWelcome.setText("Selamat Datang, Pengguna!");
            }
        } else {
            // Jika tidak ada username, kembalikan ke halaman login
            Toast.makeText(this, "Silakan login terlebih dahulu.", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }

        // Listener untuk tombol Logout
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Logout sederhana, hanya kembali ke LoginActivity
                Toast.makeText(MainActivity.this, "Berhasil Logout.", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }
}