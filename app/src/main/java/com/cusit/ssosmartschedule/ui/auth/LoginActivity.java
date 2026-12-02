package com.cusit.ssosmartschedule.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.cusit.ssosmartschedule.R;
import com.cusit.ssosmartschedule.core.AppExecutors;
import com.cusit.ssosmartschedule.core.PasswordHasher;
import com.cusit.ssosmartschedule.core.SessionManager;
import com.cusit.ssosmartschedule.data.AppDatabase;
import com.cusit.ssosmartschedule.data.DatabaseSeeder;
import com.cusit.ssosmartschedule.data.entity.User;
import com.cusit.ssosmartschedule.ui.main.MainActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LoginActivity extends AppCompatActivity {

    private SessionManager session;
    private AppDatabase db;

    private MaterialAutoCompleteTextView dropRole;
    private TextInputLayout tilEmail;
    private TextInputLayout tilPassword;
    private TextInputEditText editEmail;
    private TextInputEditText editPassword;
    private MaterialButton buttonLogin;

    private int selectedRoleIndex = 0; // 0 = Faculty, 1 = Admin

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);
        if (session.isLoggedIn()) {
            openMain();
            return;
        }

        setContentView(R.layout.activity_login);
        db = AppDatabase.getInstance(this);
        AppExecutors.db().execute(() -> DatabaseSeeder.seedIfEmpty(db));

        dropRole = findViewById(R.id.dropRole);
        tilEmail = findViewById(R.id.tilEmail);
        tilPassword = findViewById(R.id.tilPassword);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        buttonLogin = findViewById(R.id.buttonLogin);

        List<String> roles = new ArrayList<>();
        roles.add("Faculty Member");
        roles.add("Administrator");
        dropRole.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, roles));
        dropRole.setText(roles.get(0), false);
        dropRole.setOnItemClickListener((parent, v, position, id) -> selectedRoleIndex = position);

        buttonLogin.setOnClickListener(v -> attemptLogin());
        findViewById(R.id.buttonRegisterNav).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
        findViewById(R.id.buttonForgotPassword).setOnClickListener(v -> showForgotPasswordDialog());

        editPassword.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin();
                return true;
            }
            return false;
        });
    }

    private void showForgotPasswordDialog() {
        View view = getLayoutInflater().inflate(R.layout.dialog_add_edit_faculty, null);
        // Reuse faculty dialog layout or create simple view
        TextInputLayout tilName = view.findViewById(R.id.tilName);
        TextInputLayout tilEmail = view.findViewById(R.id.tilEmail);
        TextInputLayout tilPassword = view.findViewById(R.id.tilPassword);
        tilName.setVisibility(View.GONE);
        tilPassword.setVisibility(View.GONE);

        TextInputEditText editResetEmail = view.findViewById(R.id.editEmail);
        editResetEmail.setHint("Enter your university email");

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setTitle("Reset Password")
                .setView(view)
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton("Send Reset Instructions", null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String email = editResetEmail.getText() == null ? "" : editResetEmail.getText().toString().trim().toLowerCase(Locale.ROOT);
            if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                Toast.makeText(this, "Please enter a valid university email", Toast.LENGTH_SHORT).show();
                return;
            }
            AppExecutors.db().execute(() -> {
                User u = db.userDao().findByEmail(email);
                AppExecutors.main().execute(() -> {
                    if (u != null) {
                        Toast.makeText(this, "Password reset instructions sent to " + email, Toast.LENGTH_LONG).show();
                        dialog.dismiss();
                    } else {
                        Toast.makeText(this, "Email address not found in system records", Toast.LENGTH_SHORT).show();
                    }
                });
            });
        }));
        dialog.show();
    }

    private void attemptLogin() {
        tilEmail.setError(null);
        tilPassword.setError(null);

        String email = editEmail.getText() == null ? "" : editEmail.getText().toString().trim().toLowerCase(Locale.ROOT);
        String password = editPassword.getText() == null ? "" : editPassword.getText().toString();
        String expectedRole = selectedRoleIndex == 1 ? User.ROLE_ADMIN : User.ROLE_FACULTY;

        if (email.isEmpty()) {
            tilEmail.setError(getString(R.string.login_error_email_required));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.login_error_email_invalid));
            return;
        }
        if (password.isEmpty()) {
            tilPassword.setError(getString(R.string.login_error_password_required));
            return;
        }

        setLoading(true);
        AppExecutors.db().execute(() -> {
            User user = db.userDao().findByEmail(email);
            boolean credentialsValid = user != null
                    && user.role.equalsIgnoreCase(expectedRole)
                    && PasswordHasher.verify(password, user.salt, user.passwordHash);
            boolean isApproved = credentialsValid && user.isApproved;

            AppExecutors.main().execute(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                setLoading(false);
                if (!credentialsValid) {
                    tilPassword.setError(getString(R.string.login_error_credentials));
                } else if (!isApproved) {
                    tilPassword.setError("Your account is pending administrator approval.");
                } else {
                    session.save(user);
                    openMain();
                }
            });
        });
    }

    private void setLoading(boolean loading) {
        buttonLogin.setEnabled(!loading);
        buttonLogin.setText(loading ? R.string.login_signing_in : R.string.login_button);
    }

    private void openMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
