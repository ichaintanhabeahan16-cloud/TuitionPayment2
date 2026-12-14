package com.mobappdev.tuitionpayment;

import android.os.Bundle;
import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;

public class PaymentActivity extends AppCompatActivity {

    TextView txtName, txtTotal, txtPaid, txtStatus, txtDetail;
    EditText txtPayment;
    Button btnPay, btnDetail, btnLogout;

    FirebaseAuth auth;
    FirebaseFirestore db;
    DocumentReference doc;

    long totalFee, totalPaid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_payment);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top,
                    systemBars.right, systemBars.bottom);
            return insets;
        });

        txtName = findViewById(R.id.txtName);
        txtTotal = findViewById(R.id.txtTotal);
        txtPaid = findViewById(R.id.txtPaid);
        txtStatus = findViewById(R.id.txtStatus);
        txtDetail = findViewById(R.id.txtDetail);
        txtPayment = findViewById(R.id.txtPayment);

        btnPay = findViewById(R.id.btnPay);
        btnDetail = findViewById(R.id.btnDetail);
        btnLogout = findViewById(R.id.btnLogout);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (auth.getCurrentUser() == null) {
            finish();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        doc = db.collection("students").document(uid);

        loadStudent();

        btnPay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String payment = txtPayment.getText().toString().trim();

                if (TextUtils.isEmpty(payment)) {

                    Toast.makeText(PaymentActivity.this,
                            "Enter payment", Toast.LENGTH_SHORT).show();

                } else {
                    try {
                        long amount = Long.parseLong(payment);

                        if (amount > 0 && amount <= Long.MAX_VALUE - totalPaid) {
                            confirmPayment(amount);
                        } else {
                            Toast.makeText(PaymentActivity.this,
                                    "Invalid payment", Toast.LENGTH_SHORT).show();
                        }

                    } catch (NumberFormatException e) {

                        Toast.makeText(PaymentActivity.this,
                                "Invalid amount", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        btnDetail.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                txtDetail.setText("Credit Fee: Rp 4000000");
                txtDetail.append(System.lineSeparator());
                txtDetail.append("Registration: Rp 750000");
                txtDetail.append(System.lineSeparator());
                txtDetail.append("Penalty: Rp 250000");
                txtDetail.append(System.lineSeparator());
                txtDetail.append("Total: Rp 5000000");
            }
        });

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                auth.signOut();

                Intent intent = new Intent(PaymentActivity.this,
                        MainActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    private void loadStudent() {

        btnPay.setEnabled(false);

        doc.get().addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
            @Override
            public void onSuccess(DocumentSnapshot document) {

                if (document.exists()) {

                    StudentModel student = document.toObject(StudentModel.class);

                    if (student == null) {
                        return;
                    }

                    totalFee = student.getTotalFee();
                    totalPaid = student.getTotalPaid();

                    txtName.setText("Student: " + student.getName());
                    txtTotal.setText("Total Fee: Rp " + totalFee);
                    txtPaid.setText("Total Paid: Rp " + totalPaid);

                    checkPayment();
                    btnPay.setEnabled(true);

                } else {
                    txtStatus.setText("Student not found");
                }
            }
        }).addOnFailureListener(new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {

                Toast.makeText(PaymentActivity.this,
                        e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void confirmPayment(long amount) {

        new AlertDialog.Builder(PaymentActivity.this)
                .setTitle("Payment Confirmation")
                .setMessage("Do you want to pay Rp " + amount + "?")
                .setPositiveButton("Confirm", (dialog, which) -> {
                    addPayment(amount);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void addPayment(long amount) {

        btnPay.setEnabled(false);

        doc.update("totalPaid", FieldValue.increment(amount))
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {

                        new AlertDialog.Builder(PaymentActivity.this)
                                .setTitle("Payment Successful")
                                .setMessage("Payment recorded: Rp " + amount)
                                .setPositiveButton("OK", null)
                                .show();

                        txtPayment.setText("");
                        loadStudent();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {

                        btnPay.setEnabled(true);

                        Toast.makeText(PaymentActivity.this,
                                e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void checkPayment() {

        if (totalPaid < totalFee) {

            txtStatus.setText("Outstanding: Rp " + (totalFee - totalPaid));

        } else if (totalPaid > totalFee) {

            txtStatus.setText("Deposit: Rp " + (totalPaid - totalFee));

        } else {

            txtStatus.setText("Fully Paid");
        }
    }
}