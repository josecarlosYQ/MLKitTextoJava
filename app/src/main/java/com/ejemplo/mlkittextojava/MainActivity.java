package com.ejemplo.mlkittextojava;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

//Imports para la persistencia con SQLite
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Button btnSeleccionar, btnHistorial, btnCompartir;

    ImageView imgFoto;
    TextView txtResultado;

    ActivityResultLauncher<Intent> selectorImagen;
    DBHelper dbHelper;

    //Variable para almacenar lo que se compartira
    String ultimoTextoReconocido = "";
    String ultimaFechaEscaneo = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        //Uso de variables
        btnSeleccionar = findViewById(R.id.btnSeleccionar);
        btnHistorial = findViewById(R.id.btnHistorial);
        btnCompartir = findViewById(R.id.btnCompartir);
        imgFoto = findViewById(R.id.imgFoto);
        txtResultado = findViewById(R.id.txtResultado);


        //Inicializacion de base de datos
        dbHelper = new DBHelper(this);

        //Selector de imagen
        selectorImagen = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                resultado -> {
                    if(resultado.getResultCode() == Activity.RESULT_OK
                    && resultado.getData().getData() != null){
                        Uri uri = resultado.getData().getData();
                        imgFoto.setImageURI(uri);
                        //El boton permanece desactivado
                        btnCompartir.setEnabled(false);
                        reconocerTexto(uri);
                    }
                }
        );

        btnSeleccionar.setOnClickListener(v -> abrirGaleria());
        btnHistorial.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this,
                    HistorialActivity.class);
            startActivity(intent);
        });
        btnCompartir.setOnClickListener(v -> compartirResultado());
    }

    private void abrirGaleria(){
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        selectorImagen.launch(intent);
    }

    private void compartirResultado() {

        String contenido =
                "[Escaneo del " + ultimaFechaEscaneo + "]\n\n"
                        + ultimoTextoReconocido;

        Intent intent = new Intent(Intent.ACTION_SEND);

        intent.setType("text/plain");

        intent.putExtra(
                Intent.EXTRA_TEXT,
                contenido
        );

        startActivity(
                Intent.createChooser(
                        intent,
                        "Compartir resultado mediante"
                )
        );
    }

    private void reconocerTexto(Uri uri){
            try{
            //Ingresa una imagen desde el dispositivo
            InputImage imagen = InputImage.fromFilePath(this, uri);

            //Se encarga de reconocer la imagen
            TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
            // Uso de los onSucces y onFailure en caso se logre o no recnocer
            recognizer.process(imagen)
                    .addOnSuccessListener(texto -> {
                        String resultado = texto.getText();

                        txtResultado.setText(resultado);

                        // Guardar solo si el texto no está vacío
                        if(resultado != null && !resultado.trim().isEmpty()) {

                            String fechaHora = new SimpleDateFormat(
                                    "yyyy-MM-dd HH:mm:ss",
                                    Locale.getDefault()
                            ).format(new Date());

                            dbHelper.insertData(fechaHora, resultado);

                            //Actualizacion de variables
                            ultimoTextoReconocido = resultado;
                            ultimaFechaEscaneo = fechaHora;
                            //Se activa el boton de compartir
                            btnCompartir.setEnabled(true);
                        }
                    })
                    .addOnFailureListener(e -> {
                        txtResultado.setText("Error al reconocer el texto");
                    });
        } catch (Exception e){
            txtResultado.setText("Error al cargar imagen: " + e.getMessage());
        }
    }
}