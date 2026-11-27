package com.example.cultivos_orquideas;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Gestiona el inicio de sesión de usuarios mediante Firebase Authentication.
 *
 * @author Gonzalo Aedo
 * @version 2.1
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etUser, etPass;
    private Button btnLogin;
    private FirebaseAuth mAuth;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
        );
        setContentView(R.layout.activity_login);
        mAuth = FirebaseAuth.getInstance();
        etUser = findViewById(R.id.etUser);
        etPass = findViewById(R.id.etPass);
        btnLogin = findViewById(R.id.btnLogin);
        // Si ya existe una sesión activa, entra directamente
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            irACamara();
            return;
        }
        btnLogin.setOnClickListener(v -> iniciarSesion());
    }
    private void iniciarSesion() {
        String email = etUser.getText().toString().trim();
        String pass = etPass.getText().toString().trim();
        if (email.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etUser.setError("Ingresa un correo válido");
            etUser.requestFocus();
            return;
        }
        btnLogin.setEnabled(false);
        mAuth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener(authResult -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    Toast.makeText(getApplicationContext(), "Inicio de sesión exitoso", Toast.LENGTH_SHORT).show();
                    irACamara();
                })
                .addOnFailureListener(e -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    btnLogin.setEnabled(true);
                    String mensaje = (e.getMessage() != null) ? e.getMessage() : "Error desconocido";
                    Toast.makeText(this, "Error de autenticación: " + mensaje, Toast.LENGTH_SHORT).show();
                });
    }
    private void irACamara() {
        Intent intent = new Intent(this, Camara.class);
        startActivity(intent);
        finish();
    }
}