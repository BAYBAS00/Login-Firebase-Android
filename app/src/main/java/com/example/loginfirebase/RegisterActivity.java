package com.example.loginfirebase;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import androidx.annotation.NonNull;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;

public class RegisterActivity extends AppCompatActivity {

    private EditText editTextUsername, editTextPassword, editTextEmail;
    private Button buttonRegister, buttonKembali;

    private DatabaseReference mDatabase;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Inisialisasi Firebase Database
        mDatabase = FirebaseDatabase.getInstance().getReferenceFromUrl("https://login-firebase-d069b-default-rtdb.firebaseio.com/");

        // Menginisialisasi elemen UI dari layout XML
        editTextUsername = findViewById(R.id.txtUsername);
        editTextPassword = findViewById(R.id.txtPassword);
        editTextEmail = findViewById(R.id.txtEmail);
        buttonRegister = findViewById(R.id.btnRegister);
        buttonKembali = findViewById(R.id.btnKembali);

        // Menambahkan listener untuk tombol Daftar (Register)
        buttonRegister.setOnClickListener(v -> {
            String username = editTextUsername.getText().toString().trim();
            String password = editTextPassword.getText().toString().trim();
            String email = editTextEmail.getText().toString().trim();

            if (TextUtils.isEmpty(username) || TextUtils.isEmpty(password) || TextUtils.isEmpty(email)) {
                Toast.makeText(RegisterActivity.this, "Username, email, dan password tidak boleh kosong.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Hashing password sebelum menyimpannya ke database
            String hashedPassword = hashPassword(password);
            if (hashedPassword == null) {
                Toast.makeText(RegisterActivity.this, "Gagal mengenkripsi password.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Periksa apakah username sudah ada
            mDatabase.child("users").child(username).addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists()) {
                        Toast.makeText(RegisterActivity.this, "Username sudah terdaftar!", Toast.LENGTH_SHORT).show();
                    } else {
                        // Username belum ada, simpan data baru
                        HashMap<String, String> userData = new HashMap<>();
                        userData.put("password", hashedPassword); // Gunakan password yang sudah di-hash
                        userData.put("email", email);

                        mDatabase.child("users").child(username).setValue(userData)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(RegisterActivity.this, "Registrasi berhasil.", Toast.LENGTH_SHORT).show();
                                    Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                                    startActivity(intent);
                                    finish();
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(RegisterActivity.this, "Registrasi gagal: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                                });
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Toast.makeText(RegisterActivity.this, "Terjadi kesalahan database.", Toast.LENGTH_SHORT).show();
                }
            });
        });

        // Menambahkan listener untuk tombol Kembali (btnKembali)
        buttonKembali.setOnClickListener(v -> {
            finish();
        });
    }

    // Metode untuk melakukan hashing SHA-256 pada password
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }
}