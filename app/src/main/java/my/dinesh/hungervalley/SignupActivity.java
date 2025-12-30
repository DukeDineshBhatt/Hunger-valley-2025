package my.dinesh.hungervalley;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.StrictMode;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class SignupActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private DatabaseReference usersRef;

    private EditText editTextMobile, editTextUsername, editTextPassword;
    private Button btn_continue;
    private ProgressBar progressbar;
    private TextView txtLoginRedirect;

    private String mobile, password, username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        getWindow().setStatusBarColor(Color.WHITE);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        editTextMobile = findViewById(R.id.mobile);
        editTextUsername = findViewById(R.id.username);
        editTextPassword = findViewById(R.id.password);
        btn_continue = findViewById(R.id.buttonContinue);
        progressbar = findViewById(R.id.progressbar);
        txtLoginRedirect = findViewById(R.id.txtLoginRedirect);

        usersRef = FirebaseDatabase.getInstance().getReference("Users");

        StrictMode.setThreadPolicy(
                new StrictMode.ThreadPolicy.Builder().permitAll().build()
        );

        btn_continue.setOnClickListener(v -> startSignupProcess());

        txtLoginRedirect.setOnClickListener(v -> {
            Intent intent = new Intent(SignupActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }

    private void startSignupProcess() {
        mobile = editTextMobile.getText().toString().trim();
        username = editTextUsername.getText().toString().trim();
        password = editTextPassword.getText().toString().trim();

        if (username.isEmpty()) {
            editTextUsername.setError("Enter username");
            editTextUsername.requestFocus();
            return;
        }

        if (mobile.isEmpty() || mobile.length() != 10) {
            editTextMobile.setError("Enter valid mobile number");
            editTextMobile.requestFocus();
            return;
        }

        if (password.isEmpty() || password.length() < 6) {
            editTextPassword.setError("Password must be 6+ characters");
            editTextPassword.requestFocus();
            return;
        }

        checkMobileExistsAndProceed(mobile);
    }

    private void checkMobileExistsAndProceed(String mobile) {
        progressbar.setVisibility(View.VISIBLE);

        usersRef.child(mobile).get().addOnCompleteListener(task -> {
            progressbar.setVisibility(View.GONE);

            if (!task.isSuccessful()) {
                Toast.makeText(this, "Database error. Try again.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (task.getResult().exists()) {
                Toast.makeText(this, "Mobile number already registered. Please login.", Toast.LENGTH_LONG).show();
            } else {
                // 🔥 NO FIREBASE OTP CALL - Just navigate to OTP screen
                navigateToOtpActivity();
            }
        });
    }

    private void navigateToOtpActivity() {
        String formattedNumber = "+91" + mobile;
        Log.d("Firebase_OTP", "✅ Navigating to OTP with: " + formattedNumber);

        Intent intent = new Intent(SignupActivity.this, OTPVerifyActivity.class);
        intent.putExtra("username", username);
        intent.putExtra("password", password);
        intent.putExtra("mobile", mobile);
        intent.putExtra("formattedNumber", formattedNumber);
        startActivity(intent);
        finish(); // Close this activity
    }

    public void ShowHidePass(View view) {
        if (view.getId() == R.id.show_pass_btn) {
            if (editTextPassword.getTransformationMethod()
                    .equals(PasswordTransformationMethod.getInstance())) {

                ((ImageView) view).setImageResource(R.drawable.show);
                editTextPassword.setTransformationMethod(
                        HideReturnsTransformationMethod.getInstance());
            } else {
                ((ImageView) view).setImageResource(R.drawable.hide);
                editTextPassword.setTransformationMethod(
                        PasswordTransformationMethod.getInstance());
            }
        }
    }
}
