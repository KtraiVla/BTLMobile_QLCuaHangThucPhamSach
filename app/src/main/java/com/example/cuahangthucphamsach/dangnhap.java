package com.example.cuahangthucphamsach;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class dangnhap extends AppCompatActivity {

    EditText edtEmail, edtPassword;
    Button btnLogin;
    TextView tvSignUp;
    ImageView ivShowPassword;
    DatabaseHelper dbHelper;
    boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dangnhap);

        dbHelper = new DatabaseHelper(this);

        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvSignUp = findViewById(R.id.tvSignUp);
        ivShowPassword = findViewById(R.id.ivShowPassword);

        ivShowPassword.setOnClickListener(v -> {
            if (isPasswordVisible) {
                edtPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                ivShowPassword.setImageResource(android.R.drawable.ic_menu_view);
                isPasswordVisible = false;
            } else {
                edtPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                ivShowPassword.setImageResource(android.R.drawable.ic_menu_close_clear_cancel);
                isPasswordVisible = true;
            }
            edtPassword.setSelection(edtPassword.getText().length());
        });

        tvSignUp.setOnClickListener(v -> {
            startActivity(new Intent(dangnhap.this, taotaikhoan.class));
        });

        btnLogin.setOnClickListener(v -> {
            String user = edtEmail.getText().toString().trim();
            String pass = edtPassword.getText().toString().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tài khoản và mật khẩu", Toast.LENGTH_SHORT).show();
                return;
            }

            // Kiểm tra tài khoản và lấy thông tin: id, vaiTro, hoTen, trangThai
            Cursor cursor = dbHelper.getAccount(user, pass);

            if (cursor != null && cursor.moveToFirst()) {
                int id = cursor.getInt(0);
                String role = cursor.getString(1);
                String hoTen = cursor.getString(2);
                int trangThai = cursor.getInt(3); // 1: Hoạt động, 0: Bị khóa
                cursor.close();

                // Kiểm tra trạng thái tài khoản
                if (trangThai == 0) {
                    Toast.makeText(this, "Tài khoản của bạn đã bị khóa!", Toast.LENGTH_LONG).show();
                    return;
                }

                // Lưu ID người dùng vào SharedPreferences
                SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPref.edit();
                editor.putInt("userId", id);
                editor.apply();

                Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                
                if (role.equalsIgnoreCase("admin")) {
                    startActivity(new Intent(dangnhap.this, admin_dashboard.class));
                } else {
                    startActivity(new Intent(dangnhap.this, trangchu.class));
                }
                finish();
            } else {
                Toast.makeText(this, "Tài khoản hoặc mật khẩu không chính xác", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
