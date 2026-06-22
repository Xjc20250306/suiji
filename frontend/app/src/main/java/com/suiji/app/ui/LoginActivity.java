package com.suiji.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.suiji.app.R;
import com.suiji.app.model.AuthModels.AuthRequest;
import com.suiji.app.model.AuthModels.AuthResponse;
import com.suiji.app.net.RetrofitClient;
import com.suiji.app.util.Session;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 登录 / 注册页（启动页）。
 */
public class LoginActivity extends AppCompatActivity {

    private EditText etUsername, etPassword;
    private Session session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new Session(this);

        // 已登录直接进主页
        if (session.isLoggedIn()) {
            goMain();
            return;
        }

        setContentView(R.layout.activity_login);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnRegister = findViewById(R.id.btnRegister);

        btnLogin.setOnClickListener(v -> doAuth(true));
        btnRegister.setOnClickListener(v -> doAuth(false));
    }

    private void doAuth(boolean isLogin) {
        String u = etUsername.getText().toString().trim();
        String p = etPassword.getText().toString().trim();
        if (u.isEmpty() || p.isEmpty()) {
            toast("请输入用户名和密码");
            return;
        }
        AuthRequest req = new AuthRequest(u, p);
        Call<AuthResponse> call = isLogin
                ? RetrofitClient.api().login(req)
                : RetrofitClient.api().register(req);

        call.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(@NonNull Call<AuthResponse> call, @NonNull Response<AuthResponse> resp) {
                if (resp.isSuccessful() && resp.body() != null) {
                    AuthResponse body = resp.body();
                    session.save(body.id, body.username, body.nickname);
                    toast(isLogin ? "登录成功" : "注册成功");
                    goMain();
                } else {
                    toast((isLogin ? "登录失败" : "注册失败") + "：" + resp.code());
                }
            }

            @Override
            public void onFailure(@NonNull Call<AuthResponse> call, @NonNull Throwable t) {
                toast("网络错误：" + t.getMessage());
            }
        });
    }

    private void goMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}
