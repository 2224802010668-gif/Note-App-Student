package com.hahuuquoc.Account.activities;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.hahuuquoc.Account.DangNhapActivity;
import com.hahuuquoc.hahuuquoc.R;
import com.hahuuquoc.hahuuquoc.databinding.ActivityUserProfileBinding;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class UserProfileActivity extends AppCompatActivity {

    private ActivityUserProfileBinding binding;
    private FirebaseAuth firebaseAuth;
    private SharedPreferences sharedPreferences;
    
    private static final String PREF_NAME = "UserProfilePrefs";
    private static final String KEY_FULL_NAME = "full_name";
    private static final String KEY_AVATAR_PATH = "avatar_path";
    public static final String KEY_DARK_MODE = "dark_mode";

    private String currentAvatarPath = "";

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    saveImageToInternalStorage(selectedImageUri);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUserProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firebaseAuth = FirebaseAuth.getInstance();
        sharedPreferences = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        loadUserData();

        binding.btnBack.setOnClickListener(v -> finish());

        binding.avatarContainer.setOnClickListener(v -> openImagePicker());

        binding.btnSave.setOnClickListener(v -> saveProfileChanges());

        binding.btnLogout.setOnClickListener(v -> logout());

        binding.switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putBoolean(KEY_DARK_MODE, isChecked);
            editor.apply();

            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });
    }

    private void loadUserData() {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        if (user != null) {
            binding.edtEmail.setText(user.getEmail());
        }

        String fullName = sharedPreferences.getString(KEY_FULL_NAME, "");
        binding.edtFullname.setText(fullName);

        currentAvatarPath = sharedPreferences.getString(KEY_AVATAR_PATH, "");
        if (!TextUtils.isEmpty(currentAvatarPath)) {
            File imgFile = new File(currentAvatarPath);
            if (imgFile.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(imgFile.getAbsolutePath());
                binding.ivAvatar.setImageBitmap(bitmap);
            }
        }

        boolean isDarkMode = sharedPreferences.getBoolean(KEY_DARK_MODE, false);
        binding.switchDarkMode.setChecked(isDarkMode);
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        imagePickerLauncher.launch(intent);
    }

    private void saveImageToInternalStorage(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            File file = new File(getFilesDir(), "profile_avatar.jpg");
            FileOutputStream outputStream = new FileOutputStream(file);

            byte[] buffer = new byte[1024];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            outputStream.close();
            inputStream.close();

            currentAvatarPath = file.getAbsolutePath();
            
            // Cập nhật ngay trên UI
            Bitmap bitmap = BitmapFactory.decodeFile(currentAvatarPath);
            binding.ivAvatar.setImageBitmap(bitmap);

        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi lưu ảnh: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void saveProfileChanges() {
        String newName = binding.edtFullname.getText().toString().trim();
        String newPassword = binding.edtPassword.getText().toString().trim();

        // 1. Lưu Tên và Ảnh cục bộ
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putString(KEY_FULL_NAME, newName);
        editor.putString(KEY_AVATAR_PATH, currentAvatarPath);
        editor.apply();

        // 2. Kiểm tra và đổi mật khẩu (nếu có nhập)
        if (!TextUtils.isEmpty(newPassword)) {
            if (isValidPassword(newPassword)) {
                FirebaseUser user = firebaseAuth.getCurrentUser();
                if (user != null) {
                    user.updatePassword(newPassword).addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Đã cập nhật hồ sơ và mật khẩu!", Toast.LENGTH_SHORT).show();
                            binding.edtPassword.setText("");
                        } else {
                            Toast.makeText(this, "Lỗi đổi mật khẩu: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            } else {
                Toast.makeText(this, "Mật khẩu yếu! Phải có ít nhất 8 ký tự, 1 chữ hoa và 1 số.", Toast.LENGTH_LONG).show();
                return; // Dừng lại không báo thành công vội
            }
        } else {
            Toast.makeText(this, "Đã cập nhật thông tin hồ sơ!", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isValidPassword(String password) {
        if (password.length() < 8) return false;
        if (!password.matches(".*[A-Z].*")) return false; // Ít nhất 1 chữ hoa
        if (!password.matches(".*[0-9].*")) return false; // Ít nhất 1 số
        return true;
    }

    private void logout() {
        firebaseAuth.signOut();

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        GoogleSignInClient googleSignInClient = GoogleSignIn.getClient(this, gso);
        googleSignInClient.signOut().addOnCompleteListener(task -> {
            Intent intent = new Intent(UserProfileActivity.this, DangNhapActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
