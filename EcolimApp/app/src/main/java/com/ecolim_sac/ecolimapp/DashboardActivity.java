package com.ecolim_sac.ecolimapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ecolim_sac.ecolimapp.Adaptadores.ResiduoAdapter;
import com.ecolim_sac.ecolimapp.Modelos.Residuo;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    // Variables de interfaz y Firebase
    Spinner spinnerResiduos;
    EditText etPeso;
    Button btnGuardar, btnLogout;
    FirebaseAuth firebaseAuth;
    DatabaseReference databaseReference;

    // Variables para el RecyclerView
    RecyclerView recyclerView;
    ResiduoAdapter adapter;
    ArrayList<Residuo> listaResiduos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        firebaseAuth = FirebaseAuth.getInstance();
        databaseReference = FirebaseDatabase.getInstance().getReference("Recolecciones");

        spinnerResiduos = findViewById(R.id.spinnerTipoResiduo);
        etPeso = findViewById(R.id.etPeso);
        btnGuardar = findViewById(R.id.btnGuardarRegistro);
        btnLogout = findViewById(R.id.btnCerrarSesion);
        recyclerView = findViewById(R.id.recyclerResiduos);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        listaResiduos = new ArrayList<>();
        adapter = new ResiduoAdapter(listaResiduos);
        recyclerView.setAdapter(adapter);

        obtenerRegistros();

        btnGuardar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registrarResiduo();
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                firebaseAuth.signOut();
                startActivity(new Intent(DashboardActivity.this, MainActivity.class));
                finish();
            }
        });
    }

    private void obtenerRegistros() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaResiduos.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    Residuo residuo = dataSnapshot.getValue(Residuo.class);
                    // Validamos que el residuo no sea nulo y pertenezca al usuario logeado
                    if (residuo != null && residuo.getOperario_uid() != null &&
                            residuo.getOperario_uid().equals(firebaseAuth.getUid())) {
                        listaResiduos.add(residuo);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(DashboardActivity.this, "Error al cargar datos", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void registrarResiduo() {
        String tipo = spinnerResiduos.getSelectedItem().toString();
        String peso = etPeso.getText().toString();
        String uid = firebaseAuth.getUid();

        String fecha = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault()).format(new Date());

        if (peso.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese el peso", Toast.LENGTH_SHORT).show();
            return;
        }

        HashMap<String, Object> datoResiduo = new HashMap<>();
        datoResiduo.put("tipo", tipo);
        datoResiduo.put("peso", peso + " kg");
        datoResiduo.put("fecha", fecha);
        datoResiduo.put("operario_uid", uid);

        databaseReference.push().setValue(datoResiduo).addOnSuccessListener(unused -> {
            Toast.makeText(DashboardActivity.this, "Registro guardado en la nube", Toast.LENGTH_SHORT).show();
            etPeso.setText(""); // Limpia el texto después de guardar
        }).addOnFailureListener(e -> {
            Toast.makeText(DashboardActivity.this, "Error al sincronizar", Toast.LENGTH_SHORT).show();
        });
    }
}