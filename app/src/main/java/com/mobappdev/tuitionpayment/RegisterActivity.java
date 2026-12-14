package com.mobappdev.tuitionpayment;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;

public class RegisterActivity extends AppCompatActivity {

    EditText txtName, txtEmail, txtPassword;
    Button btnRegister, btnBack;
    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top,
                    systemBars.right, systemBars.bottom);
            return insets;
        });

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        txtName = findViewById(R.id.txtName);
        txtEmail = findViewById(R.id.txtEmail);
        txtPassword = findViewById(R.id.txtPassword);
        btnRegister = findViewById(R.id.btnRegister);
        btnBack = findViewById(R.id.btnBack);

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String name = txtName.getText().toString().trim();
                String email = txtEmail.getText().toString().trim();
                String password = txtPassword.getText().toString();

                if (TextUtils.isEmpty(name) ||
                        TextUtils.isEmpty(email) ||
                        TextUtils.isEmpty(password)) {

                    Toast.makeText(RegisterActivity.this,
                            "Fill all fields", Toast.LENGTH_SHORT).show();

                } else if (password.length() < 6) {

                    Toast.makeText(RegisterActivity.this,
                            "Minimum 6 characters", Toast.LENGTH_SHORT).show();

                } else {
                    btnRegister.setEnabled(false);
                    registerUser(name, email, password);
                }
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void registerUser(String name, String email, String password) {

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {

                        if (task.isSuccessful()) {
                            addStudent(name, email);
                        } else {
                            btnRegister.setEnabled(true);
                            Toast.makeText(RegisterActivity.this,
                                    "Registration failed", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private void addStudent(String name, String email) {

        StudentModel student = new StudentModel();

        student.setName(name);
        student.setEmail(email);
        student.setTotalFee(5000000);
        student.setTotalPaid(0);

        String uid = auth.getCurrentUser().getUid();

        CollectionReference collections = db.collection("students");
        DocumentReference doc = collections.document(uid);

        doc.set(student)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {

                        Toast.makeText(RegisterActivity.this,
                                "Registration successful", Toast.LENGTH_SHORT).show();

                        auth.signOut();
                        finish();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {

                        btnRegister.setEnabled(true);

                        Toast.makeText(RegisterActivity.this,
                                e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}