package com.example.cultivos_orquideas;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

/**
 * Gestiona el permiso y captura fotográfica desde la cámara mediante FileProvider
 * y sube la imagen a Firebase Storage cuando existe sesión autenticada.
 */
public class Camara extends AppCompatActivity {
    private ImageView imageView;
    private Button btnIrResultado;
    private Uri uriFotoArchivo;
    private String urlFotoSubida = "";
    private StorageReference storageRef;
    private FirebaseAuth mAuth;
    private ActivityResultLauncher<Intent> tomarFotoLauncher;
    private ActivityResultLauncher<String> pedirPermisoLauncher;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.camara_activity);
        imageView = findViewById(R.id.imageViewEscaner);
        btnIrResultado = findViewById(R.id.btnIrResultado);
        btnIrResultado.setEnabled(false);
        mAuth = FirebaseAuth.getInstance();
        storageRef = FirebaseStorage.getInstance().getReference("imagenes_cultivos");
        tomarFotoLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        if (uriFotoArchivo != null) {
                            Bitmap bitmap = BitmapFactory.decodeFile(
                                    new File(getCacheDir(), "captura_actual.jpg").getAbsolutePath()
                            );
                            if (bitmap != null) {
                                imageView.setImageBitmap(bitmap);
                                btnIrResultado.setEnabled(true);
                                subirBitmapAStorage(bitmap);
                                return;
                            }
                        }
                        if (result.getData() != null && result.getData().getExtras() != null
                                && result.getData().getExtras().get("data") instanceof Bitmap) {
                            Bitmap miniatura = (Bitmap) result.getData().getExtras().get("data");
                            imageView.setImageBitmap(miniatura);
                            btnIrResultado.setEnabled(true);
                            subirBitmapAStorage(miniatura);
                        }
                    } else {
                        Toast.makeText(this, "Captura cancelada", Toast.LENGTH_SHORT).show();
                    }
                }
        );
        pedirPermisoLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        abrirCamaraReal();
                    } else {
                        Toast.makeText(this, "Se necesita el permiso de cámara para continuar", Toast.LENGTH_LONG).show();
                        finish();
                    }
                }
        );
        imageView.setOnClickListener(v -> verificarYAbrirCamara());
        btnIrResultado.setOnClickListener(v -> {
            Intent intent = new Intent(Camara.this, resultado_planta.class);
            intent.putExtra("NOMBRE_PLANTA", "Orquídea Phalaenopsis");
            if (!urlFotoSubida.isEmpty()) {
                intent.putExtra("URL_FOTO_STORAGE", urlFotoSubida);
            }
            startActivity(intent);
        });

        verificarYAbrirCamara();
    }
    private void verificarYAbrirCamara() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            abrirCamaraReal();
        } else {
            pedirPermisoLauncher.launch(Manifest.permission.CAMERA);
        }
    }
    private void abrirCamaraReal() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            File fotoFile = new File(getCacheDir(), "captura_actual.jpg");
            uriFotoArchivo = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    fotoFile
            );
            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, uriFotoArchivo);
            takePictureIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            tomarFotoLauncher.launch(takePictureIntent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "No se encontró una aplicación de cámara disponible", Toast.LENGTH_SHORT).show();
        } catch (IllegalArgumentException e) {
            Toast.makeText(this, "Error de configuración de FileProvider: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }
    private void subirBitmapAStorage(Bitmap bitmap) {
        FirebaseUser usuarioActual = mAuth.getCurrentUser();
        if (usuarioActual == null) {
            Toast.makeText(this, "Inicia sesión para respaldar fotos en la nube", Toast.LENGTH_SHORT).show();
            return;
        }
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, baos);
        byte[] datosImagen = baos.toByteArray();
        String nombreArchivo = "foto_" + System.currentTimeMillis() + ".jpg";
        StorageReference refArchivo = storageRef.child(usuarioActual.getUid()).child(nombreArchivo);
        btnIrResultado.setEnabled(false);
        Toast.makeText(this, "Subiendo imagen...", Toast.LENGTH_SHORT).show();
        refArchivo.putBytes(datosImagen)
                .continueWithTask(task -> {
                    if (!task.isSuccessful()) {
                        throw task.getException();
                    }
                    return refArchivo.getDownloadUrl();
                })
                .addOnSuccessListener(uri -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    urlFotoSubida = uri.toString();
                    btnIrResultado.setEnabled(true);
                    Toast.makeText(this, "Imagen subida a Storage", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    btnIrResultado.setEnabled(true);
                    Toast.makeText(this, "No se pudo subir la imagen: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}