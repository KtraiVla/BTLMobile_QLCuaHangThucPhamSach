package com.example.cuahangthucphamsach;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class giohang extends AppCompatActivity {

    private RecyclerView rvGioHang;
    private GioHangAdapter adapter;
    private List<GioHangModel> list;
    private DatabaseHelper dbHelper;
    private TextView txtTamTinh, txtPhiShip, txtGiamGia, txtTongCong;
    private TextView txtUserHoTen, txtUserSdt, txtUserDiaChi;
    private double currentTotal = 0;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_giohang);

        initViews();
        dbHelper = new DatabaseHelper(this);
        
        SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        userId = sharedPref.getInt("userId", 1);
        
        loadData();

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        
        findViewById(R.id.btnOrder).setOnClickListener(v -> {
            if (list == null || list.isEmpty()) {
                Toast.makeText(this, "Giỏ hàng của bạn đang trống", Toast.LENGTH_SHORT).show();
                return;
            }
            datHang();
        });

        View btnChangeAddress = findViewById(R.id.btnChangeAddress);
        if (btnChangeAddress != null) {
            btnChangeAddress.setOnClickListener(v -> {
                startActivity(new Intent(this, DiaChiActivity.class));
            });
        }
    }

    private void initViews() {
        rvGioHang = findViewById(R.id.rvGioHang);
        txtTamTinh = findViewById(R.id.txtTamTinh);
        txtPhiShip = findViewById(R.id.txtPhiShip);
        txtGiamGia = findViewById(R.id.txtGiamGia);
        txtTongCong = findViewById(R.id.txtTongCong);
        
        txtUserHoTen = findViewById(R.id.txtUserHoTen);
        txtUserSdt = findViewById(R.id.txtUserSdt);
        txtUserDiaChi = findViewById(R.id.txtUserDiaChi);
        
        rvGioHang.setLayoutManager(new LinearLayoutManager(this));
    }

    private void loadData() {
        list = dbHelper.getGioHang(userId);
        adapter = new GioHangAdapter(this, list, new GioHangAdapter.OnQuantityChangeListener() {
            @Override
            public void onChange() {
                tinhToanHoaDon();
            }
        });
        rvGioHang.setAdapter(adapter);
        tinhToanHoaDon();
        updateUserInfo();
    }

    private void updateUserInfo() {
        // Cập nhật để lấy Tên người nhận thay vì Tên tài khoản
        if (txtUserHoTen != null) txtUserHoTen.setText(dbHelper.getTenNguoiNhan(userId));
        if (txtUserSdt != null) txtUserSdt.setText(dbHelper.getSoDienThoai(userId));
        if (txtUserDiaChi != null) txtUserDiaChi.setText(dbHelper.getDiaChi(userId));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Khi quay lại từ DiaChiActivity, thông tin sẽ được load lại
        updateUserInfo();
    }

    private void tinhToanHoaDon() {
        double tamTinh = 0;
        for (GioHangModel item : list) {
            tamTinh += item.getGiaBan() * item.getSoLuong();
        }
        
        double phiShip = list.isEmpty() ? 0 : 15000;
        double giamGia = 0; 
        currentTotal = tamTinh + phiShip - giamGia;

        DecimalFormat df = new DecimalFormat("###,###đ");
        txtTamTinh.setText(df.format(tamTinh));
        txtPhiShip.setText(df.format(phiShip));
        txtGiamGia.setText(df.format(giamGia));
        txtTongCong.setText(df.format(currentTotal));
    }

    private void datHang() {
        String ngayDat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());
        
        String diaChi = dbHelper.getDiaChi(userId);
        String sdt = dbHelper.getSoDienThoai(userId);
        String pttt = "Tiền mặt (COD)";

        if (diaChi == null || diaChi.isEmpty()) {
            Toast.makeText(this, "Vui lòng cập nhật địa chỉ giao hàng", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, DiaChiActivity.class));
            return;
        }
        
        long result = dbHelper.placeOrder(userId, ngayDat, currentTotal, 15000, "CHỜ XÁC NHẬN", diaChi, sdt, pttt, list);
        
        if (result != -1) {
            Toast.makeText(this, "Đặt hàng thành công!", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(this, donhang.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Có lỗi xảy ra, vui lòng thử lại", Toast.LENGTH_SHORT).show();
        }
    }
}
