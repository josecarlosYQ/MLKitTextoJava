package com.ejemplo.mlkittextojava;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HistorialActivity extends AppCompatActivity {

    TextView txtHistorial;
    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        txtHistorial = findViewById(R.id.txtHistorial);

        dbHelper = new DBHelper(this);

        cargarHistorial();
    }

    private void cargarHistorial() {

        Cursor cursor = dbHelper.getAllData();

        StringBuilder historial = new StringBuilder();

        while(cursor.moveToNext()) {

            int id = cursor.getInt(0);
            String fecha = cursor.getString(1);
            String texto = cursor.getString(2);

            historial.append("ID: ")
                    .append(id)
                    .append("\nFecha: ")
                    .append(fecha)
                    .append("\nTexto: ")
                    .append(texto)
                    .append("\n\n----------------------\n\n");
        }

        cursor.close();

        if(historial.length() == 0){
            historial.append("No existen registros.");
        }

        txtHistorial.setText(historial.toString());
    }
}