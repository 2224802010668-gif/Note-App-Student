package com.hahuuquoc.Account;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.GoogleAuthProvider;
import com.hahuuquoc.hahuuquoc.Menu.HomeActivity;
import com.hahuuquoc.hahuuquoc.R;

import com.hahuuquoc.hahuuquoc.databinding.ActivitySignInBinding;

public class DangNhapActivity extends AppCompatActivity implements UserView,
        View.OnClickListener {

    private static final int RC_GOOGLE_SIGN_IN = 9001;

    private UserController userController;
    private Toolbar toolbar;
    ActivitySignInBinding binding;

    // Google Sign-In
    private GoogleSignInClient googleSignInClient;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignInBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        firebaseAuth = FirebaseAuth.getInstance();
        userController = new UserController(this, this);

        // Kiểm tra nếu đã đăng nhập
        if (firebaseAuth.getCurrentUser() != null) {
            startActivity(new Intent(DangNhapActivity.this, HomeActivity.class));
            finish();
            return;
        }

        // Cấu hình Google Sign-In
        // Lưu ý: Thay "YOUR_WEB_CLIENT_ID" bằng Web Client ID lấy từ Firebase Console
        // Vào Firebase Console > Authentication > Sign-in method > Google > Web SDK configuration
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);

        // Gán sự kiện click
        binding.btndangnhap.setOnClickListener(this);
        binding.txtforget.setOnClickListener(this);
        binding.txtsignUp.setOnClickListener(this);
        binding.btnGoogleSignIn.setOnClickListener(this);
    }

    /**
     * Bắt đầu luồng đăng nhập Google
     */
    private void signInWithGoogle() {
        Intent signInIntent = googleSignInClient.getSignInIntent();
        startActivityForResult(signInIntent, RC_GOOGLE_SIGN_IN);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_GOOGLE_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            try {
                // Đăng nhập Google thành công → xác thực với Firebase
                GoogleSignInAccount account = task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account.getIdToken());
            } catch (ApiException e) {
                // Đăng nhập Google thất bại
                Toast.makeText(this, "Đăng nhập Google thất bại: " + e.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Xác thực Firebase với Google credential
     */
    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        firebaseAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // Đăng nhập thành công
                            Toast.makeText(DangNhapActivity.this,
                                    "Đăng nhập Google thành công!", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(DangNhapActivity.this, HomeActivity.class));
                            finish();
                        } else {
                            // Đăng nhập thất bại
                            Toast.makeText(DangNhapActivity.this,
                                    "Xác thực thất bại: " + task.getException().getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    // ======================== UserView Callbacks ========================

    @Override
    public void OnSucess() {
        startActivity(new Intent(DangNhapActivity.this, HomeActivity.class));
        finish();
    }

    @Override
    public void OnFail() {
        Toast.makeText(this, "Sai email / mật khẩu", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void OnValidEmail() {
        Toast.makeText(this, "Email không hợp lệ", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void OnEmptyEmail() {
        Toast.makeText(this, "Email không để trống", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void OnPass() {
        Toast.makeText(this, "Mật khẩu không để trống", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void OnpassSame() {
    }

    @Override
    public void OnAuthEmail() {
        FirebaseAuth.getInstance().getCurrentUser().sendEmailVerification();
        Toast.makeText(this, "Làm ơn vào Email để xác thực!", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void OnEmpty() {
    }

    @Override
    public void getProfileUser(int iduser, String hoten, String avatar, double chieucao,
                               double cannang, String gioitinh, String date_of_birth) {
    }

    // ======================== OnClickListener ========================

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.btndangnhap) {
            String email = binding.editEmail.getText().toString().trim();
            String pass = binding.editPass.getText().toString().trim();
            userController.HandleLoginUser(email, pass);
        } else if (id == R.id.txtforget) {
            startActivity(new Intent(DangNhapActivity.this, QuenMatKhau.class));
        } else if (id == R.id.txtsignUp) {
            startActivity(new Intent(DangNhapActivity.this, DangKy.class));
        } else if (id == R.id.btnGoogleSignIn) {
            signInWithGoogle();
        }
    }
}
