package com.hahuuquoc.Account;

import android.content.Context;

import androidx.annotation.NonNull;


import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

import java.io.Serializable;

public class UserModel implements Serializable {
    private  int id;
    private String email;
    private String pass;
    private FirebaseAuth firebaseAuth;

    private IUser callback;
    private String hoten;
    private String avatar;
    private double chieucao;
    private double cannang;
    private String gioitinh;
    private String date_of_birth;

    public UserModel(String email, String pass) {
        this.email = email;
        this.pass = pass;
    }

    public UserModel(IUser callback, Context context) {
        this.callback = callback;
        firebaseAuth = FirebaseAuth.getInstance();


    }

    public UserModel() {
    }


    public String getHoten() {
        return hoten;
    }

    public void setHoten(String hoten) {
        this.hoten = hoten;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public double getChieucao() {
        return chieucao;
    }

    public void setChieucao(double chieucao) {
        this.chieucao = chieucao;
    }

    public double getCannang() {
        return cannang;
    }

    public void setCannang(double cannang) {
        this.cannang = cannang;
    }

    public String getGioitinh() {
        return gioitinh;
    }

    public void setGioitinh(String gioitinh) {
        this.gioitinh = gioitinh;
    }

    public String getDate_of_birth() {
        return date_of_birth;
    }

    public void setDate_of_birth(String date_of_birth) {
        this.date_of_birth = date_of_birth;
    }

    public void HandleLoginUser(String email, String pass) {
        if (email.length() > 0) {
            if (pass.length() > 0) {
                firebaseAuth.signInWithEmailAndPassword(email, pass).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            // Không cần kiểm tra xác thực email
                            callback.OnSucess();
                        } else {
                            callback.OnFail();
                        }
                    }
                });
            } else {
                callback.OnPass();
            }

        } else {
            callback.OnEmptyEmail();
        }
    }

    // Đăng nhập ẩn danh cho người dùng chưa có tài khoản
    public void HandleGuestLogin() {
        firebaseAuth.signInAnonymously().addOnCompleteListener(new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if (task.isSuccessful()) {
                    callback.OnSucess();
                } else {
                    callback.OnFail();
                }
            }
        });
    }

    public void HandleRegistUser(String email, String pass, String pass1) {
        if (email.length() > 0) {
            if (pass.length() > 0) {
                if (pass.equals(pass1)) {

                    firebaseAuth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if (task.isSuccessful()) {
                                // Không gửi email xác thực, đăng nhập luôn
                                callback.OnSucess();
                            } else {
                                callback.OnFail();
                            }
                        }
                    });
                } else {
                    callback.OnpassSame();
                }

            } else {
                callback.OnPass();
            }

        } else {
            callback.OnEmptyEmail();
        }

    }




    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
}
