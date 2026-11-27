package com.example.cultivos_orquideas;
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
 * Gestiona el registro de nuevos usuarios en Firebase Authentication
 * y mantiene el respaldo local de perfil/rol en SQLite.
 */
public class RegistrosActivity extends AppCompatActivity {
    private EditText etUser, etPass, etRole;
    private Button btnGuardar;
    private DatabaseHelper dbHelper;
    private FirebaseAuth mAuth;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
        );
        setContentView(R.layout.activity_registro);
        etUser = findViewById(R.id.etUser);
        etPass = findViewById(R.id.etPass);
        etRole = findViewById(R.id.etRole);
        btnGuardar = findViewById(R.id.btnGuardar);
        dbHelper = new DatabaseHelper(this);
        mAuth = FirebaseAuth.getInstance();
        btnGuardar.setOnClickListener(v -> registrarUsuario());
    }
    /* implementacion de registrar usuario con contraseña y role */
    private void registrarUsuario() {
        String email = etUser.getText().toString().trim();
        String pass = etPass.getText().toString().trim();
        String role = etRole.getText().toString().trim();

        if (email.isEmpty() || pass.isEmpty() || role.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etUser.setError("Ingresa un correo válido");
            etUser.requestFocus();
            return;
        }

        if (pass.length() < 6) {
            etPass.setError("La contraseña debe tener al menos 6 caracteres");
            etPass.requestFocus();
            return;
        }
        /* este boton de guardar se ejecuta cuando los campos fueron ingresados correctamente*/
        btnGuardar.setEnabled(false);
        mAuth.createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener(authResult -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    FirebaseUser firebaseUser = authResult.getUser();
                    String uid = (firebaseUser != null) ? firebaseUser.getUid() : "";
                    long localId = dbHelper.insertarUsuario(email, role, uid);
                    if (localId != -1) {
                        Toast.makeText(getApplicationContext(), "Usuario registrado correctamente", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        btnGuardar.setEnabled(true);
                        Toast.makeText(this, "Registrado en Firebase, pero hubo un error local", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    btnGuardar.setEnabled(true);
                    String mensaje = (e.getMessage() != null) ? e.getMessage() : "Error desconocido";
                    Toast.makeText(this, "Error al registrar: " + mensaje, Toast.LENGTH_LONG).show();
                });
    }
}