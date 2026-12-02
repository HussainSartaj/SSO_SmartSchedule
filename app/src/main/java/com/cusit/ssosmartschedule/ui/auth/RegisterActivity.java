package com.cusit.ssosmartschedule.ui.auth;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.cusit.ssosmartschedule.R;
import com.cusit.ssosmartschedule.data.ScheduleRepository;
import com.cusit.ssosmartschedule.data.entity.User;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {

    private ScheduleRepository repository;
    private MaterialAutoCompleteTextView dropRoleRegister;
    private TextInputEditText editName;
    private TextInputEditText editEmail;
    private TextInputEditText editPassword;
    private MaterialButton buttonRegister;

    private int selectedRoleIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        repository = new ScheduleRepository(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        dropRoleRegister = findViewById(R.id.dropRoleRegister);
        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        buttonRegister = findViewById(R.id.buttonRegister);

        List<String> roles = new ArrayList<>();
        roles.add("Faculty Member");
        roles.add("Administrator");

        dropRoleRegister.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, roles));
        dropRoleRegister.setText(roles.get(0), false);
        dropRoleRegister.setOnItemClickListener((parent, v, position, id) -> selectedRoleIndex = position);

        buttonRegister.setOnClickListener(v -> attemptRegister());
    }

    private void attemptRegister() {
        String name = editName.getText() == null ? "" : editName.getText().toString().trim();
        String email = editEmail.getText() == null ? "" : editEmail.getText().toString().trim().toLowerCase(Locale.ROOT);
        String password = editPassword.getText() == null ? "" : editPassword.getText().toString();
        String role = selectedRoleIndex == 1 ? User.ROLE_ADMIN : User.ROLE_FACULTY;

        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, "Enter a valid email address", Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters long", Toast.LENGTH_SHORT).show();
            return;
        }
        boolean hasLetter = password.matches(".*[a-zA-Z].*");
        boolean hasDigit = password.matches(".*\\d.*");
        if (!hasLetter || !hasDigit) {
            Toast.makeText(this, "Password must contain both letters and numbers", Toast.LENGTH_SHORT).show();
            return;
        }

        buttonRegister.setEnabled(false);
        repository.registerUser(name, email, password, role, result -> {
            buttonRegister.setEnabled(true);
            Toast.makeText(this, result.message, Toast.LENGTH_LONG).show();
            if (result.success) {
                finish();
            }
        });
    }
}
