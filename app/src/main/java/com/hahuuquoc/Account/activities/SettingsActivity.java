package com.hahuuquoc.Account.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;


import com.google.firebase.auth.FirebaseAuth;
import com.hahuuquoc.Account.DangNhapActivity;
import com.hahuuquoc.Account.DoiMatKhau;
import com.hahuuquoc.hahuuquoc.R;

import com.hahuuquoc.hahuuquoc.databinding.ActivitySettingsBinding;
import com.hahuuquoc.Account.sheets.PinOptionsBottomSheetModal;

public class SettingsActivity extends AppCompatActivity implements PinOptionsBottomSheetModal.OnRemoveListener {


    ActivitySettingsBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.goBack.setOnClickListener(v -> {
            startActivity(new Intent(SettingsActivity.this, MainActivity.class));

            finish();
        });


        binding.signout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Đăng xuất Firebase
                FirebaseAuth.getInstance().signOut();
                
                // Đăng xuất Google Sign-In để lần sau hiện lại bảng chọn tài khoản
                com.google.android.gms.auth.api.signin.GoogleSignInOptions gso = 
                        new com.google.android.gms.auth.api.signin.GoogleSignInOptions.Builder(com.google.android.gms.auth.api.signin.GoogleSignInOptions.DEFAULT_SIGN_IN)
                        .requestIdToken(getString(R.string.default_web_client_id))
                        .requestEmail()
                        .build();
                com.google.android.gms.auth.api.signin.GoogleSignInClient googleSignInClient = com.google.android.gms.auth.api.signin.GoogleSignIn.getClient(SettingsActivity.this, gso);
                googleSignInClient.signOut();

                startActivity(new Intent(SettingsActivity.this, DangNhapActivity.class));
            }
        });

        binding.aboutApp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(SettingsActivity.this, DoiMatKhau.class));
            }
        });


        binding.pinLock.setOnClickListener(v -> pinLock());

    }


    private void pinLock() {
        PinOptionsBottomSheetModal pinOptionsBottomSheetModal = new PinOptionsBottomSheetModal();
        pinOptionsBottomSheetModal.show(getSupportFragmentManager(), "TAG");
    }

    @Override
    public void onRemoveListener(int requestCode) {
        if (requestCode == PinOptionsBottomSheetModal.REQUEST_REMOVE_PIN_CODE) {
            Toast.makeText(this, getString(R.string.pin_code_unset), Toast.LENGTH_SHORT).show();
        }
    }

}