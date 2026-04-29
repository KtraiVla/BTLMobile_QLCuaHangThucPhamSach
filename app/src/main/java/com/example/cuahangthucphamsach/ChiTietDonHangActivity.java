package com.example.cuahangthucphamsach;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.DecimalFormat;
import java.util.List;

public class ChiTietDonHangActivity extends AppCompatActivity {

    private TextView txtMaDonHang, txtNgayDat, txtTrangThai, txtTenKhachHang, txtSoDienThoai, txtDiaChi;
    private TextView txtTamTinh, txtPhiShip, txtTongTien, txtPhuongThucTT;
    private ImageView btnBack;
    private RecyclerView rvProducts;
    private DatabaseHelper dbHelper;
    private int orderId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chi_tiet_don_hang);

        orderId = getIntent().getIntExtra("ORDER_ID", -1);
        dbHelper = new DatabaseHelper(this);

        initViews();
        loadData();
    }

    private void initViews() {
        txtMaDonHang = findViewById(R.id.txtMaDonHang);
        txtNgayDat = findViewById(R.id.txtNgayDat);
        txtTrangThai = findViewById(R.id.txtTrangThai);
        txtTenKhachHang = findViewById(R.id.txtTenKhachHang);
        txtSoDienThoai = findViewById(R.id.txtSoDienThoai);
        txtDiaChi = findViewById(R.id.txtDiaChi);
        txtTamTinh = findViewById(R.id.txtTamTinh);
        txtPhiShip = findViewById(R.id.txtPhiShip);
        txtTongTien = findViewById(R.id.txtTongTien);
        txtPhuongThucTT = findViewById(R.id.txtPhuongThucTT);
        btnBack = findViewById(R.id.btnBack);
        rvProducts = findViewById(R.id.rvProducts);

        rvProducts.setLayoutManager(new LinearLayoutManager(this));
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadData() {
        if (orderId == -1) return;

        // Lấy thông tin đơn hàng (có thể viết thêm hàm getDonHangById trong DatabaseHelper nếu cần, 
        // hiện tại tôi sẽ lấy từ danh sách tất cả đơn hàng hoặc truy vấn trực tiếp)
        DonHangModel dh = null;
        List<DonHangModel> allOrders = dbHelper.getAllDonHang();
        for (DonHangModel item : allOrders) {
            if (item.getId() == orderId) {
                dh = item;
                break;
            }
        }

        if (dh != null) {
            DecimalFormat df = new DecimalFormat("###,###đ");
            
            txtMaDonHang.setText("Mã đơn hàng: #" + dh.getId());
            txtNgayDat.setText("Ngày đặt: " + dh.getNgayDat());
            txtTrangThai.setText("Trạng thái: " + dh.getTrangThai());
            txtTenKhachHang.setText("Họ tên: " + (dh.getTenKhachHang() != null ? dh.getTenKhachHang() : dbHelper.getHoTen(dh.getIdTaiKhoan())));
            txtSoDienThoai.setText("Số điện thoại: " + dh.getSoDienThoai());
            txtDiaChi.setText("Địa chỉ: " + dh.getDiaChiGiao());
            
            double tamTinh = dh.getTongTien() - dh.getPhiShip();
            txtTamTinh.setText(df.format(tamTinh));
            txtPhiShip.setText(df.format(dh.getPhiShip()));
            txtTongTien.setText(df.format(dh.getTongTien()));
            txtPhuongThucTT.setText("Thanh toán: " + dh.getPhuongThucThanhToan());

            // Load danh sách sản phẩm của đơn hàng
            loadOrderProducts();
        }
    }

    private void loadOrderProducts() {
        // Cần viết hàm lấy chi tiết đơn hàng trong DatabaseHelper
        // Giả sử ta viết hàm getChiTietDonHang(int orderId) trả về List<ChiTietDonHangModel>
        // Vì chưa có Model này cho DonHang (mới có cho NhapHang), tôi sẽ dùng tạm một class nội bộ hoặc tạo mới
        
        List<ChiTietDonHangModel_User> details = dbHelper.getChiTietDonHangUser(orderId);
        ChiTietDonHangUserAdapter adapter = new ChiTietDonHangUserAdapter(this, details);
        rvProducts.setAdapter(adapter);
    }
}
