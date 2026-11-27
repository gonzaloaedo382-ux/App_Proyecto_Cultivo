package com.example.cultivos_orquideas;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import java.util.HashMap;
import java.util.Map;

/**
 * Muestra el diagnóstico y ficha de cuidado de la orquídea, guarda localmente en SQLite
 * y sincroniza el reporte con Firebase Realtime Database cuando hay sesión activa.
 */
public class resultado_planta extends AppCompatActivity {
    private static final String STATE_YA_GUARDADO = "ya_guardado";
    private TextView txtNombre, txtEspecie, txtLuz, txtRiego, txtEstado;
    private ImageView imgPlanta;
    private Button btnVolver;
    private DatabaseHelper databaseHelper;
    private DatabaseReference dbRef;
    private FirebaseAuth mAuth;
    private boolean yaGuardado = false;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.resultado_planta);
        if (savedInstanceState != null) {
            yaGuardado = savedInstanceState.getBoolean(STATE_YA_GUARDADO, false);
        }
        txtNombre = findViewById(R.id.txtResultadoNombre);
        txtEspecie = findViewById(R.id.txtResultadoEspecie);
        txtLuz = findViewById(R.id.txtResultadoLuz);
        txtRiego = findViewById(R.id.txtResultadoRiego);
        txtEstado = findViewById(R.id.txtResultadoEstado);
        imgPlanta = findViewById(R.id.imgResultadoPlanta);
        btnVolver = findViewById(R.id.btnVolveralmenu);
        databaseHelper = new DatabaseHelper(this);
        mAuth = FirebaseAuth.getInstance();
        dbRef = FirebaseDatabase.getInstance().getReference("reportes_cultivos");
        btnVolver.setOnClickListener(v -> {
            Intent intent = new Intent(resultado_planta.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
        String nombreBuscado = getIntent().getStringExtra("NOMBRE_PLANTA");
        String urlFotoStorage = getIntent().getStringExtra("URL_FOTO_STORAGE");
        Planta plantaEncontrada = LibreriaPlantas.obtenerPlantaPorNombre(nombreBuscado);
        String nombre, especie, luz, riego, estado;
        int imagenResId;

        if (plantaEncontrada != null) {
            nombre = plantaEncontrada.getNombre();
            especie = plantaEncontrada.getEspecie();
            luz = plantaEncontrada.getLuz();
            riego = plantaEncontrada.getRiego();
            estado = plantaEncontrada.getEstado();
            imagenResId = plantaEncontrada.getImagenResId();
        } else {
            nombre = "Orquídea Phalaenopsis";
            especie = "Phalaenopsis amabilis";
            luz = "Luz indirecta brillante";
            riego = "Cada 7-10 días";
            estado = "Saludable";
            imagenResId = R.drawable.phalaenopsis;
        }
        mostrarDatosPlanta(nombre, especie, luz, riego, estado, imagenResId);
        if (!yaGuardado) {
            String urlFinal = (urlFotoStorage != null) ? urlFotoStorage : "";
            guardarEnBDYFirebase(nombre, especie, luz, riego, estado, urlFinal);
            yaGuardado = true;
        }
    }
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_YA_GUARDADO, yaGuardado);
    }
    /**
     * Actualiza las vistas de la pantalla con los datos de la planta seleccionada.
     */
    public void mostrarDatosPlanta(String nombre, String especie, String luz, String riego, String estado, int imagenResId) {
        txtNombre.setText(nombre);
        txtEspecie.setText("Especie: " + especie);
        txtLuz.setText("Luz: " + luz);
        txtRiego.setText("Riego: " + riego);
        txtEstado.setText("Estado: " + estado);
        imgPlanta.setImageResource(imagenResId);
    }
    private void guardarEnBDYFirebase(
            String nombre,
            String especie,
            String luz,
            String riego,
            String estado,
            String imagenUrl
    ) {
        boolean exitoLocal = databaseHelper.insertarRegistroPlanta(nombre, especie, luz, riego, estado);
        if (exitoLocal) {
            Toast.makeText(this, "Guardado en reportes localmente", Toast.LENGTH_SHORT).show();
        }
        FirebaseUser usuarioActual = mAuth.getCurrentUser();
        if (usuarioActual == null) {
            return;
        }
        String uid = usuarioActual.getUid();
        DatabaseReference nuevoNodo = dbRef.child(uid).push();
        String key = nuevoNodo.getKey();
        if (key == null) {
            return;
        }
        escribirEnRealtimeDatabase(nuevoNodo, key, uid, nombre, especie, luz, riego, estado, imagenUrl);
    }
    private void escribirEnRealtimeDatabase(
            DatabaseReference nodoRef,
            String idReporte,
            String uid,
            String nombre,
            String especie,
            String luz,
            String riego,
            String estado,
            String imagenUrl
    ) {
        Map<String, Object> datos = new HashMap<>();
        datos.put("id", idReporte);
        datos.put("uid", uid);
        datos.put("nombre", nombre);
        datos.put("especie", especie);
        datos.put("luz", luz);
        datos.put("riego", riego);
        datos.put("estado", estado);
        datos.put("imagenUrl", imagenUrl);
        datos.put("timestamp", System.currentTimeMillis());
        nodoRef.setValue(datos)
                .addOnSuccessListener(unused -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(this, "Sincronizado con Firebase", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    if (!isFinishing() && !isDestroyed()) {
                        Toast.makeText(this, "Error al sincronizar con Firebase: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}