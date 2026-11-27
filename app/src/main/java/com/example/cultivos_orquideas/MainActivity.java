package com.example.cultivos_orquideas;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * Pantalla principal de Cultivos Orquídeas con acceso a inicio de sesión,
 * registro de cultivos y visualización de reportes.
 */
public class MainActivity extends AppCompatActivity {
    private TextView tvWelcome;
    private Button btnRegistro, btnReportes, btnRegistrarse;
    private FirebaseAuth mAuth;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        mAuth = FirebaseAuth.getInstance();
        tvWelcome = findViewById(R.id.tvWelcome);
        btnRegistro = findViewById(R.id.btnRegistro);
        btnReportes = findViewById(R.id.btnReportes);
        btnRegistrarse = findViewById(R.id.btnregistrarse);
        actualizarBienvenida();
        btnRegistro.setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class)));
        btnReportes.setOnClickListener(v ->
                startActivity(new Intent(this, activity_reportes.class)));
        btnRegistrarse.setOnClickListener(v ->
                startActivity(new Intent(this, RegistrosActivity.class)));
    }
    @Override
    protected void onStart() {
        super.onStart();
        actualizarBienvenida();
    }
    private void actualizarBienvenida() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        String username = getIntent().getStringExtra("username");
        String role = getIntent().getStringExtra("role");
        if (currentUser != null && currentUser.getEmail() != null) {
            tvWelcome.setText("Bienvenido " + currentUser.getEmail());
        } else if (username != null && !username.isEmpty()) {
            String rolTexto = (role != null && !role.isEmpty()) ? " (" + role + ")" : "";
            tvWelcome.setText("Bienvenido " + username + rolTexto);
        } else {
            tvWelcome.setText("Bienvenido invitado");
        }
    }
}
