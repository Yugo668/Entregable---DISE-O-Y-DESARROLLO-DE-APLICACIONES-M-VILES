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

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {
    EditText etcorreo, etpassword;
    TextView lblregistro;
    Button btnregistrar;
    FirebaseAuth firebaseAuth;
    ProgressDialog progressDialog;
    String correo="",password="";
    TextInputLayout LayoutCorreo, LayoutPassword;

    MaterialButton BtnLogin;


    int intentos = 0 ;
    final int MAX_INTENTOS = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        etcorreo = findViewById(R.id.txtcorreo);
        etpassword =  findViewById(R.id.txtpassword);

        firebaseAuth= FirebaseAuth.getInstance();
        progressDialog=new ProgressDialog(MainActivity.this);
        progressDialog.setTitle("Espere por favor");


        progressDialog.setCanceledOnTouchOutside(false);

        LayoutCorreo = findViewById(R.id.textInputLayout);
        LayoutPassword  = findViewById(R.id.textInputLayout2);

        btnregistrar = findViewById(R.id.button);

        lblregistro = findViewById(R.id.txtregistrar);
        lblregistro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this,RegistroActivity.class));
            }
        });
        btnregistrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                validardatos();
            }
        });
    }


    private void validardatos(){
        correo = etcorreo.getText().toString().trim();
        password = etpassword.getText().toString().trim();

        intentos ++;

        LayoutCorreo.setError(null);
        LayoutPassword.setError(null);
        if (!correo.contains("@")) {
            LayoutCorreo.setError("Correo invalido. Debe contener @");
            verificarintentos();
            return;
        }

        if (password.length() < 8) {
            LayoutPassword.setError("La contraseña debe tener mínimo 8 caracteres");
            verificarintentos();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()){
            Toast.makeText(this, "Ingrese Correo Valido", Toast.LENGTH_SHORT).show();
            verificarintentos();
            return;
        } else if (TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Ingrese Pasword", Toast.LENGTH_SHORT).show();
            verificarintentos();
            return;
        }
        logeausuario();

    }
    private void logeausuario(){
        progressDialog.setMessage("Iniciando sección");
        progressDialog.show();

        firebaseAuth.signInWithEmailAndPassword(correo,password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()){
                            progressDialog.dismiss();
                            FirebaseUser firebaseUser=firebaseAuth.getCurrentUser();
                            startActivity(new Intent(MainActivity.this, DashboardActivity.class));
                        }else {
                            progressDialog.dismiss();
                            Toast.makeText(MainActivity.this, "Verifique si el correo o contraseña  sean correctos", Toast.LENGTH_SHORT).show();
                        }
                    }
                }).addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(MainActivity.this, " Ocurrio un problema al logearse", Toast.LENGTH_SHORT).show();
                    }
                });
    }
    private void verificarintentos(){
        if (intentos >= MAX_INTENTOS){
            Toast.makeText(this, "Superaste los 3 intentos", Toast.LENGTH_LONG).show();
            BtnLogin.setEnabled(false);
        }else {
            Toast.makeText(this, "intentos" + intentos + "de 3", Toast.LENGTH_SHORT).show();
        }
    }
}