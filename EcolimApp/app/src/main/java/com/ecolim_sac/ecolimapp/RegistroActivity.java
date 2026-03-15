package com.ecolim_sac.ecolimapp;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class RegistroActivity extends AppCompatActivity {
    EditText etnombre, etapellido, etcorreo, etpassword, etconfipassword;
    TextView lbllogin;
    Button btnregistrarusuario;
    FirebaseAuth firebaseAuth;
    ProgressDialog progressDialog;

    String nombre="", apellido="",correo="", password="",confirpassword="";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registro);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        lbllogin=findViewById(R.id.lbl_loginr);
        lbllogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(RegistroActivity.this,MainActivity.class));
                finish();
            }
        });

        etnombre=findViewById(R.id.etnombrer);
        etapellido=findViewById(R.id.etapellidor);
        etcorreo=findViewById(R.id.etcorreor);
        etpassword=findViewById(R.id.etpasswordr);
        etconfipassword=findViewById(R.id.etconfirpasswordr);
        lbllogin=findViewById(R.id.lbl_loginr);
        btnregistrarusuario=findViewById(R.id.btnregistraru);
        firebaseAuth=FirebaseAuth.getInstance();
        progressDialog=new ProgressDialog(RegistroActivity.this);
        progressDialog.setTitle("Espere por favor...");
        progressDialog.setCanceledOnTouchOutside(false);
        btnregistrarusuario.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                validardatos();
            }
        });
    }
    private void validardatos(){
        nombre=etnombre.getText().toString().trim();
        apellido=etapellido.getText().toString().trim();
        correo=etcorreo.getText().toString().trim();
        password=etpassword.getText().toString().trim();
        confirpassword=etconfipassword.getText().toString().trim();

        if (TextUtils.isEmpty(nombre)){
            Toast.makeText(this, "El campo nombre esta vacio.", Toast.LENGTH_SHORT).show();
        }else if(TextUtils.isEmpty(apellido)){
            Toast.makeText(this, "El campo apellido esta vacio.", Toast.LENGTH_SHORT).show();
        } else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            Toast.makeText(this, "Ingrese correo valido.", Toast.LENGTH_SHORT).show();
        } else if (TextUtils.isEmpty(password)|| password.length()<8) {
            Toast.makeText(this, "Ingrese su password como minimo 8 caracteres.", Toast.LENGTH_SHORT).show();
        } else if (TextUtils.isEmpty(confirpassword) ||  confirpassword.length()<8) {
            Toast.makeText(this, "Repita su contraseña para confirmar.", Toast.LENGTH_SHORT).show();
        } else if (!password.equals(confirpassword)) {
            Toast.makeText(this, "Las contraseñas no coinciden.", Toast.LENGTH_SHORT).show();
        }else {
            Registrar();
        }

    }
    private void Registrar(){
        progressDialog.setMessage("Registrando al Usuario");
        progressDialog.dismiss();

        firebaseAuth.createUserWithEmailAndPassword(correo, password)
                .addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                    @Override
                    public void onSuccess(AuthResult authResult) {
                        guardarUsuarios();
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(RegistroActivity.this, "ocurrio un problema  revisa  los campos.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
    private void guardarUsuarios(){
        progressDialog.setMessage("Guardar Informacion.");
        progressDialog.show();

        String uid=firebaseAuth.getUid();
        HashMap<String,String> datousuario=new HashMap<>();
        datousuario.put("uid",uid);
        datousuario.put("nombre", nombre);
        datousuario.put("apellido",apellido);
        datousuario.put("correo",correo);
        datousuario.put("password", password);

        DatabaseReference databaseReference= FirebaseDatabase.getInstance().getReference("Usuarios");
        databaseReference.child(uid).setValue(datousuario).addOnSuccessListener(new OnSuccessListener<Void>() {
            @Override
            public void onSuccess(Void unused) {
                progressDialog.dismiss();
                Toast.makeText(RegistroActivity.this, "Usuario creado con exito.", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(RegistroActivity.this, MainActivity.class));
                finish();
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                Toast.makeText(RegistroActivity.this, "Ocurrio un problema al Guardar", Toast.LENGTH_SHORT).show();
            }
        });


    }
}