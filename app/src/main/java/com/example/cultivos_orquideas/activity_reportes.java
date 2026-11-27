package com.example.cultivos_orquideas;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import java.util.ArrayList;
import java.util.List;

/**
 * Muestra los reportes de cultivos almacenados localmente en SQLite
 * y sincronizados con Firebase Realtime Database mediante RecyclerView y CardView.
 */
public class activity_reportes extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private RecyclerView recyclerViewReportes;
    private ReporteAdapter reporteAdapter;
    private Button btnVolver;
    private DatabaseReference refUsuarioFirebase;
    private ValueEventListener reportesListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_reportes);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DatabaseHelper(this);
        recyclerViewReportes = findViewById(R.id.recyclerViewReportes);
        btnVolver = findViewById(R.id.btnVolveralmenu);

        recyclerViewReportes.setLayoutManager(new LinearLayoutManager(this));
        reporteAdapter = new ReporteAdapter();
        recyclerViewReportes.setAdapter(reporteAdapter);

        btnVolver.setOnClickListener(v -> {
            Intent intent = new Intent(activity_reportes.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
        cargarReportesSQLite();
        escucharReportesFirebase();
    }
    @Override
    protected void onResume() {
        super.onResume();
        cargarReportesSQLite();
    }

    private void cargarReportesSQLite() {
        List<ReporteAdapter.ItemReporte> itemsLocales = new ArrayList<>();
        Cursor cursor = null;
        try {
            cursor = dbHelper.obtenerTodosLosRegistros();
            if (cursor != null && cursor.moveToFirst()) {
                int idxNombre = cursor.getColumnIndexOrThrow(Cultivos.RegistroEntry.COLUMN_NOMBRE);
                int idxEspecie = cursor.getColumnIndexOrThrow(Cultivos.RegistroEntry.COLUMN_ESPECIE);
                int idxEstado = cursor.getColumnIndexOrThrow(Cultivos.RegistroEntry.COLUMN_ESTADO);

                do {
                    String nombre = cursor.getString(idxNombre);
                    String especie = cursor.getString(idxEspecie);
                    String estado = cursor.getString(idxEstado);
                    itemsLocales.add(new ReporteAdapter.ItemReporte(
                            nombre != null ? nombre : "Sin nombre",
                            especie != null ? especie : "Sin especie",
                            estado != null ? estado : "Registrado"
                    ));
                } while (cursor.moveToNext());
            }
        } finally {
            if (cursor != null && !cursor.isClosed()) {
                cursor.close();
            }
        }
        reporteAdapter.actualizarDatos(itemsLocales);
    }
    private void escucharReportesFirebase() {
        FirebaseUser usuario = FirebaseAuth.getInstance().getCurrentUser();
        if (usuario == null) {
            return;
        }

        refUsuarioFirebase = FirebaseDatabase.getInstance()
                .getReference("reportes_cultivos")
                .child(usuario.getUid());

        reportesListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!snapshot.exists() || isFinishing() || isDestroyed()) {
                    return;
                }
                List<ReporteAdapter.ItemReporte> itemsNube = new ArrayList<>();
                for (DataSnapshot hijo : snapshot.getChildren()) {
                    String nombre = hijo.child("nombre").getValue(String.class);
                    String especie = hijo.child("especie").getValue(String.class);
                    String estado = hijo.child("estado").getValue(String.class);
                    if (nombre != null) {
                        itemsNube.add(new ReporteAdapter.ItemReporte(
                                nombre,
                                especie != null ? especie : "Sin especie",
                                estado != null ? estado : "Registrado"
                        ));
                    }
                }
                if (!itemsNube.isEmpty()) {
                    reporteAdapter.actualizarDatos(itemsNube);
                }
            }
            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Se mantiene la vista local de SQLite sin interrumpir al usuario
            }
        };
        refUsuarioFirebase.addValueEventListener(reportesListener);
    }
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (refUsuarioFirebase != null && reportesListener != null) {
            refUsuarioFirebase.removeEventListener(reportesListener);
        }
    }
}