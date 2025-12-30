package my.dinesh.hungervalley;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.StrictMode;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.concurrent.TimeUnit;

public class ForgetPasswordActivity extends AppCompatActivity {

    Toolbar toolbar;
    EditText mobile;
    OtpEditText editTextOtp;
    Button btnSend, btnVerify;
    ProgressBar progressBar;
    LinearLayout layout_two;
    View loadingOverlay;

    FirebaseAuth mAuth;
    DatabaseReference usersRef;

    String verificationId;
    String phoneNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forget_password);

        getWindow().setStatusBarColor(Color.WHITE);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        StrictMode.setThreadPolicy(
                new StrictMode.ThreadPolicy.Builder().permitAll().build()
        );

        mobile = findViewById(R.id.mobile);
        editTextOtp = findViewById(R.id.key);
        btnSend = findViewById(R.id.btn);
        btnVerify = findViewById(R.id.change);
        progressBar = findViewById(R.id.progressbar);
        layout_two = findViewById(R.id.layout_two);
        loadingOverlay = findViewById(R.id.loading_overlay);

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("Users");

        layout_two.setVisibility(View.GONE);
        showLoading(false);

        editTextOtp.setOtpLength(6);

        btnSend.setOnClickListener(v -> checkUserAndSendOtp());
        btnVerify.setOnClickListener(v ->
                verifyOtp(editTextOtp.getText().toString().trim()));
    }

    // -------------------- CORE FLOW --------------------

    private void checkUserAndSendOtp() {
        phoneNumber = mobile.getText().toString().trim();

        if (phoneNumber.isEmpty()) {
            mobile.setError("Enter mobile number");
            return;
        }

        if (!phoneNumber.matches("^[6-9][0-9]{9}$")) {
            mobile.setError("Enter valid Indian mobile number");
            return;
        }

        showLoading(true);

        usersRef.child(phoneNumber).get().addOnCompleteListener(task -> {

            if (!task.isSuccessful()) {
                showLoading(false);
                Toast.makeText(this,
                        "Database error. Please try again.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (task.getResult().exists()) {
                sendOtp("+91" + phoneNumber);
            } else {
                showLoading(false);
                Toast.makeText(this,
                        "Mobile number not registered. Please signup first.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void sendOtp(String number) {
        showLoading(true);

        PhoneAuthOptions options =
                PhoneAuthOptions.newBuilder(mAuth)
                        .setPhoneNumber(number)
                        .setTimeout(60L, TimeUnit.SECONDS)
                        .setActivity(this)
                        .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                            @Override
                            public void onVerificationCompleted(
                                    @NonNull PhoneAuthCredential credential) {
                                showLoading(false);
                                layout_two.setVisibility(View.VISIBLE);
                                Toast.makeText(ForgetPasswordActivity.this,
                                        "OTP auto-detected",
                                        Toast.LENGTH_SHORT).show();
                            }

                            @Override
                            public void onVerificationFailed(
                                    @NonNull FirebaseException e) {
                                showLoading(false);
                                Toast.makeText(ForgetPasswordActivity.this,
                                        "Failed to send OTP: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                                Log.e("Firebase_OTP", "Verification failed", e);
                            }

                            @Override
                            public void onCodeSent(
                                    @NonNull String id,
                                    @NonNull PhoneAuthProvider.ForceResendingToken token) {
                                verificationId = id;
                                showLoading(false);
                                layout_two.setVisibility(View.VISIBLE);
                                Toast.makeText(ForgetPasswordActivity.this,
                                        "OTP sent to " + phoneNumber,
                                        Toast.LENGTH_SHORT).show();
                            }
                        })
                        .build();

        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void verifyOtp(String code) {
        if (code.isEmpty() || code.length() < 6) {
            editTextOtp.setError("Enter valid 6-digit OTP");
            return;
        }

        if (verificationId == null) {
            Toast.makeText(this,
                    "Please request OTP first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);
        btnVerify.setEnabled(false);

        PhoneAuthCredential credential =
                PhoneAuthProvider.getCredential(verificationId, code);

        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(task -> {
                    showLoading(false);
                    btnVerify.setEnabled(true);

                    if (task.isSuccessful()) {
                        Toast.makeText(this,
                                "OTP verified successfully!",
                                Toast.LENGTH_SHORT).show();

                        Intent intent =
                                new Intent(this, ResetPasswordActivity.class);
                        intent.putExtra("userid", phoneNumber);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(this,
                                "Invalid OTP. Please try again.",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // -------------------- UI STATE --------------------

    private void showLoading(boolean show) {
        loadingOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSend.setEnabled(!show);
        btnVerify.setEnabled(!show);
        mobile.setEnabled(!show);
        editTextOtp.setEnabled(!show);
    }
}
