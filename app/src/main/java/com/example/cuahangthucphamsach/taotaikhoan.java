package com.example.cuahangthucphamsach;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class taotaikhoan extends AppCompatActivity {

    EditText edtFullName, edtEmailPhone, edtPassword, edtConfirmPassword;
    Button btnRegister;
    TextView tvLoginLink;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_taotaikhoan);

        dbHelper = new DatabaseHelper(this);
        anhXa();

        tvLoginLink.setOnClickListener(v -> finish());

        btnRegister.setOnClickListener(v -> {
            String hoTen = edtFullName.getText().toString().trim();
            String user = edtEmailPhone.getText().toString().trim();
            String pass = edtPassword.getText().toString().trim();
            String confirm = edtConfirmPassword.getText().toString().trim();

            if (hoTen.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!pass.equals(confirm)) {
                Toast.makeText(this, "Mật khẩu không khớp", Toast.LENGTH_SHORT).show();
                return;
            }

            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("tenDangNhap", user);
            values.put("matKhau", pass);
            values.put("hoTen", hoTen);
            values.put("vaiTro", "user");

            long id = db.insert("TaiKhoan", null, values);
            if (id != -1) {
                // Lưu userId vào SharedPreferences để các màn hình khác (như taikhoan) sử dụng
                SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sharedPref.edit();
                editor.putInt("userId", (int) id);
                editor.putString("userName", user);
                editor.apply();

                Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Tên đăng nhập đã tồn tại", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void anhXa() {
        edtFullName = findViewById(R.id.edtFullName);
        edtEmailPhone = findViewById(R.id.edtEmailPhone);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLoginLink = findViewById(R.id.tvLoginLink);
    }
}
