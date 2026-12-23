package com.example.minisocialmediaapp;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Base64;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    private ImageView ivProfileRegister;
    private MaterialButton btnPickImage, btnRegister;
    private TextInputEditText etNameRegister, etEmailRegister, etPasswordRegister;
    private TextView tvBackToLogin;
    private ProgressBar progressRegister;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String selectedImageBase64 = "";

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    ivProfileRegister.setImageURI(uri);
                    selectedImageBase64 = uriToBase64(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        ivProfileRegister = findViewById(R.id.ivProfileRegister);
        btnPickImage = findViewById(R.id.btnPickImage);
        btnRegister = findViewById(R.id.btnRegister);
        etNameRegister = findViewById(R.id.etNameRegister);
        etEmailRegister = findViewById(R.id.etEmailRegister);
        etPasswordRegister = findViewById(R.id.etPasswordRegister);
        tvBackToLogin = findViewById(R.id.tvBackToLogin);
        progressRegister = findViewById(R.id.progressRegister);

        btnPickImage.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        btnRegister.setOnClickListener(v -> registerUser());
        tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void registerUser() {
        String name = etNameRegister.getText() != null ? etNameRegister.getText().toString().trim() : "";
        String email = etEmailRegister.getText() != null ? etEmailRegister.getText().toString().trim() : "";
        String password = etPasswordRegister.getText() != null ? etPasswordRegister.getText().toString().trim() : "";

        if (TextUtils.isEmpty(name)) {
            etNameRegister.setError("أدخلي الاسم الكامل");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            etEmailRegister.setError("أدخلي البريد الإلكتروني");
            return;
        }
        if (password.length() < 6) {
            etPasswordRegister.setError("كلمة المرور يجب أن تكون 6 أحرف على الأقل");
            return;
        }

        setLoading(true);
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            saveUserToFirestore(user.getUid(), name, email, selectedImageBase64);
                        } else {
                            setLoading(false);
                        }
                    } else {
                        setLoading(false);
                        String msg = task.getException() != null ? task.getException().getMessage() : "فشل إنشاء الحساب";
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void saveUserToFirestore(String uid, String name, String email, String imageBase64) {
        Map<String, Object> userMap = new HashMap<>();
        userMap.put("uid", uid);
        userMap.put("name", name);
        userMap.put("email", email);
        userMap.put("bio", "");
        userMap.put("avatarBase64", imageBase64);
        userMap.put("createdAt", System.currentTimeMillis());

        db.collection("users")
                .document(uid)
                .set(userMap)
                .addOnCompleteListener(task -> {
                    setLoading(false);
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "تم إنشاء الحساب بنجاح", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        String msg = task.getException() != null ? task.getException().getMessage() : "تعذر حفظ بيانات الحساب";
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private String uriToBase64(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) {
                return "";
            }
            Bitmap original = BitmapFactory.decodeStream(inputStream);
            inputStream.close();
            if (original == null) {
                return "";
            }
            Bitmap scaled = Bitmap.createScaledBitmap(original, 256, 256, true);
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            scaled.compress(Bitmap.CompressFormat.JPEG, 70, outputStream);
            byte[] bytes = outputStream.toByteArray();
            return Base64.encodeToString(bytes, Base64.NO_WRAP);
        } catch (Exception e) {
            return "";
        }
    }

    private void setLoading(boolean loading) {
        progressRegister.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnRegister.setEnabled(!loading);
        btnPickImage.setEnabled(!loading);
    }
}