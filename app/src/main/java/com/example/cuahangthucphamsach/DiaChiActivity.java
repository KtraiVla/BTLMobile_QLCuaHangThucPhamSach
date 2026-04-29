package com.example.cuahangthucphamsach;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class DiaChiActivity extends AppCompatActivity {

    private ImageView btnBack;
    private EditText edtHoTen, edtSoDienThoai, edtDiaChi, edtGhiChu;
    private Button btnSave;
    private DatabaseHelper dbHelper;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dia_chi);

        dbHelper = new DatabaseHelper(this);
        SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        userId = sharedPref.getInt("userId", -1);

        if (userId == -1) {
            Toast.makeText(this, "Vui lòng đăng nhập lại", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        anhXa();
        loadDuLieu();

        btnBack.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            String hoTenNhan = edtHoTen.getText().toString().trim();
            String sdt = edtSoDienThoai.getText().toString().trim();
            String diaChi = edtDiaChi.getText().toString().trim();

            if (hoTenNhan.isEmpty() || sdt.isEmpty() || diaChi.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            // Cập nhật thông tin giao hàng (bao gồm tên người nhận riêng biệt)
            if (dbHelper.updateShippingInfo(userId, hoTenNhan, sdt, diaChi)) {
                Toast.makeText(this, "Cập nhật thông tin nhận hàng thành công", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Có lỗi xảy ra, vui lòng thử lại", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void anhXa() {
        btnBack = findViewById(R.id.btnBack);
        edtHoTen = findViewById(R.id.edtHoTen);
        edtSoDienThoai = findViewById(R.id.edtSoDienThoai);
        edtDiaChi = findViewById(R.id.edtDiaChi);
        edtGhiChu = findViewById(R.id.edtGhiChu);
        btnSave = findViewById(R.id.btnSave);
    }

    private void loadDuLieu() {
        // Load tên người nhận thay vì tên tài khoản chính
        edtHoTen.setText(dbHelper.getTenNguoiNhan(userId));
        edtSoDienThoai.setText(dbHelper.getSoDienThoai(userId));
        edtDiaChi.setText(dbHelper.getDiaChi(userId));
    }
}
