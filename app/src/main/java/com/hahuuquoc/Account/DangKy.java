package com.hahuuquoc.Account;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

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

public class DangKy extends AppCompatActivity implements UserView,
        View.OnClickListener {

    private static final int RC_GOOGLE_SIGN_IN = 9001;

    private UserController userController;
    private EditText editEmail, editPass, editRepass;
    private Button btndangnhap, btnGoogleSignIn;
    private ImageView back;

    // Google Sign-In
    private GoogleSignInClient googleSignInClient;
    private FirebaseAuth firebaseAuth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);
        InitWidget();
        Init();
        HandleEVents();
    }

    private void HandleEVents() {
        btndangnhap.setOnClickListener(this);
        back.setOnClickListener(this);
        btnGoogleSignIn.setOnClickListener(this);
    }

    private void Init() {
        userController = new UserController(this, this);
        firebaseAuth = FirebaseAuth.getInstance();

        // Cấu hình Google Sign-In
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);
    }

    private void InitWidget() {
        editEmail = findViewById(R.id.editEmail);
        editPass = findViewById(R.id.editPass);
        editRepass = findViewById(R.id.editRePass);
        btndangnhap = findViewById(R.id.btndangnhap);
        btnGoogleSignIn = findViewById(R.id.btnGoogleSignIn);
        back = findViewById(R.id.back);
    }

    /**
     * Bắt đầu luồng đăng ký / đăng nhập bằng Google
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
                GoogleSignInAccount account = task.getResult(ApiException.class);
                firebaseAuthWithGoogle(account.getIdToken());
            } catch (ApiException e) {
                Toast.makeText(this, "Đăng ký Google thất bại: " + e.getMessage(),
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
                            Toast.makeText(DangKy.this,
                                    "Đăng ký bằng Google thành công!", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(DangKy.this, HomeActivity.class));
                            finish();
                        } else {
                            Toast.makeText(DangKy.this,
                                    "Xác thực thất bại: " + task.getException().getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    // ======================== UserView Callbacks ========================

    @Override
    public void OnSucess() {
        Toast.makeText(this, "Đăng ký thành công", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(DangKy.this, HomeActivity.class));
        finish();
    }

    @Override
    public void OnFail() {
        Toast.makeText(this, "Đăng ký thất bại", Toast.LENGTH_SHORT).show();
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
        Toast.makeText(this, "Mật khẩu không khớp", Toast.LENGTH_SHORT).show();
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
            String email = editEmail.getText().toString().trim();
            String pass = editPass.getText().toString().trim();
            String repass = editRepass.getText().toString().trim();
            userController.HandleRegistUser(email, pass, repass);
        } else if (id == R.id.back) {
            finish();
        } else if (id == R.id.btnGoogleSignIn) {
            signInWithGoogle();
        }
    }
}
