package my.dinesh.hungervalley;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.FirebaseException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class OTPVerifyActivity extends AppCompatActivity {

    private static final String TAG = "OTPVerifyActivity";

    private EditText otpInput;
    private Button verifyBtn;
    private ProgressBar progressBar;
    private TextView tvWaitingMessage;

    private String username, password, mobile, formattedNumber, verificationId;
    private PhoneAuthProvider.ForceResendingToken resendToken;

    private DatabaseReference usersRef;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp_verify);

        otpInput = findViewById(R.id.otp_input);
        verifyBtn = findViewById(R.id.verify_btn);
        progressBar = findViewById(R.id.progressbar);
        tvWaitingMessage = findViewById(R.id.tv_waiting_message);

        usersRef = FirebaseDatabase.getInstance().getReference("Users");
        mAuth = FirebaseAuth.getInstance();

        username = getIntent().getStringExtra("username");
        password = getIntent().getStringExtra("password");
        mobile = getIntent().getStringExtra("mobile");
        formattedNumber = getIntent().getStringExtra("formattedNumber");

        // Fix number format
        if (formattedNumber == null || !formattedNumber.startsWith("+91")) {
            formattedNumber = "+91" + mobile;
        }

        verifyBtn.setEnabled(false);

        progressBar.setVisibility(View.VISIBLE);
        tvWaitingMessage.setText("Sending OTP...");
        tvWaitingMessage.setVisibility(View.VISIBLE);

        sendOtp();

        verifyBtn.setOnClickListener(v -> {
            String code = otpInput.getText().toString().trim();
            if (code.length() != 6) {
                otpInput.setError("Enter valid 6-digit OTP");
                return;
            }

            if (verificationId == null || verificationId.isEmpty()) {
                Toast.makeText(this, "Please wait for OTP...", Toast.LENGTH_SHORT).show();
                return;
            }

            verifyOtpWithFirebase(code);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Hide progress when returning from reCAPTCHA
        progressBar.setVisibility(View.GONE);
        tvWaitingMessage.setVisibility(View.GONE);
    }

    private void sendOtp() {
        Log.d(TAG, "sendOtp - Number: " + formattedNumber);

        PhoneAuthOptions options = PhoneAuthOptions.newBuilder(mAuth)
                .setPhoneNumber(formattedNumber)
                .setTimeout(120L, TimeUnit.SECONDS) // Increased timeout
                .setActivity(this)
                .setCallbacks(new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    @Override
                    public void onVerificationCompleted(@NonNull PhoneAuthCredential credential) {
                        Log.d(TAG, "onVerificationCompleted");
                        runOnUiThread(() -> {
                            progressBar.setVisibility(View.GONE);
                            tvWaitingMessage.setVisibility(View.GONE);

                            String smsCode = credential.getSmsCode();
                            if (smsCode != null) {
                                otpInput.setText(smsCode);
                                Toast.makeText(OTPVerifyActivity.this, "OTP auto-filled", Toast.LENGTH_SHORT).show();
                            } else {
                                signInWithCredential(credential);
                            }
                        });
                    }

                    @Override
                    public void onVerificationFailed(@NonNull FirebaseException e) {
                        Log.e(TAG, "onVerificationFailed: " + e.getMessage());
                        runOnUiThread(() -> {
                            progressBar.setVisibility(View.GONE);
                            tvWaitingMessage.setVisibility(View.GONE);
                            Toast.makeText(OTPVerifyActivity.this, "Verification failed. Try again.", Toast.LENGTH_LONG).show();
                        });
                    }

                    @Override
                    public void onCodeSent(@NonNull String id, @NonNull PhoneAuthProvider.ForceResendingToken token) {
                        Log.d(TAG, "onCodeSent received");
                        verificationId = id;
                        resendToken = token;

                        runOnUiThread(() -> {
                            progressBar.setVisibility(View.GONE);
                            tvWaitingMessage.setText("Enter OTP received on SMS");
                            tvWaitingMessage.setVisibility(View.VISIBLE);
                            verifyBtn.setEnabled(true);
                        });
                    }
                })
                .build();

        PhoneAuthProvider.verifyPhoneNumber(options);
    }

    private void verifyOtpWithFirebase(String code) {
        progressBar.setVisibility(View.VISIBLE);
        tvWaitingMessage.setText("Verifying OTP...");
        tvWaitingMessage.setVisibility(View.VISIBLE);

        PhoneAuthCredential credential = PhoneAuthProvider.getCredential(verificationId, code);
        signInWithCredential(credential);
    }

    private void signInWithCredential(PhoneAuthCredential credential) {
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    tvWaitingMessage.setVisibility(View.GONE);

                    if (task.isSuccessful()) {
                        Log.d(TAG, "Sign in successful");
                        saveUserToDatabase();
                    } else {
                        Log.e(TAG, "Sign in failed: " + task.getException());
                        Toast.makeText(this, "Invalid OTP. Please try again.", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveUserToDatabase() {
        progressBar.setVisibility(View.VISIBLE);
        tvWaitingMessage.setText("Creating your account...");
        tvWaitingMessage.setVisibility(View.VISIBLE);

        HashMap<String, Object> userMap = new HashMap<>();
        userMap.put("username", username);
        userMap.put("mobile", mobile);
        userMap.put("password", password);

        usersRef.child(mobile).setValue(userMap)
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    tvWaitingMessage.setVisibility(View.GONE);

                    if (task.isSuccessful()) {
                        SharedPreferences prefs = getSharedPreferences("myAppPrefs", Context.MODE_PRIVATE);
                        prefs.edit()
                                .putString("user_id", mobile)
                                .putBoolean("is_logged_before", true)
                                .apply();

                        Intent intent = new Intent(this, MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(this, "Account creation failed. Try again.", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
