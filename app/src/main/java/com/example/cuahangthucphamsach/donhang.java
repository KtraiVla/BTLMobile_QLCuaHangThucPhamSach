package com.example.cuahangthucphamsach;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class donhang extends AppCompatActivity {

    RecyclerView rvLichSuDonHang;
    LichSuDonHangAdapter adapter;
    DatabaseHelper dbHelper;
    ImageView btnBack;
    
    // View đơn hàng đang hoạt động (Active Order - Timeline)
    TextView txtTrangThaiDonHang, txtThoiGianDuKien, txtGioDuKien;
    ImageView imgIconTrangThai;
    ImageView ivStep1, ivStep2, ivStep3, ivStep4;
    TextView tvStep1, tvStep2, tvStep3, tvStep4;
    View line1, line2, line3;
    View layoutTimelineContainer, layoutActiveOrderCard;
    
    // Khối chi tiết đơn hàng active
    View cvActiveOrder;
    TextView txtActiveOrderId, txtActiveStatusSmall, txtActivePrice;
    ImageView imgActiveSP;
    TextView btnHuyDon;
    int userId;

    // Tabs
    TextView tabTatCa, tabDangXuLy, tabDangGiao, tabDaHoanThanh;
    List<DonHangModel> fullOrderList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donhang);

        dbHelper = new DatabaseHelper(this);
        SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        userId = sharedPref.getInt("userId", 1);

        initViews();

        btnBack.setOnClickListener(v -> finish());
        
        findViewById(R.id.btnHomeNav).setOnClickListener(v -> {
            startActivity(new Intent(this, trangchu.class));
            finish();
        });

        setupTabListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void initViews() {
        rvLichSuDonHang = findViewById(R.id.rvLichSuDonHang);
        btnBack = findViewById(R.id.btnBack);
        
        txtTrangThaiDonHang = findViewById(R.id.txtTrangThaiDonHang);
        txtThoiGianDuKien = findViewById(R.id.txtThoiGianDuKien);
        txtGioDuKien = findViewById(R.id.txtGioDuKien);
        imgIconTrangThai = findViewById(R.id.imgIconTrangThai);
        
        ivStep1 = findViewById(R.id.ivStep1);
        ivStep2 = findViewById(R.id.ivStep2);
        ivStep3 = findViewById(R.id.ivStep3);
        ivStep4 = findViewById(R.id.ivStep4);
        
        tvStep1 = findViewById(R.id.tvStep1);
        tvStep2 = findViewById(R.id.tvStep2);
        tvStep3 = findViewById(R.id.tvStep3);
        tvStep4 = findViewById(R.id.tvStep4);
        
        line1 = findViewById(R.id.line1);
        line2 = findViewById(R.id.line2);
        line3 = findViewById(R.id.line3);
        
        layoutTimelineContainer = findViewById(R.id.layoutTimelineContainer);
        layoutActiveOrderCard = findViewById(R.id.layoutActiveOrderCard);
        
        cvActiveOrder = findViewById(R.id.cvActiveOrder);
        txtActiveOrderId = findViewById(R.id.txtActiveOrderId);
        txtActiveStatusSmall = findViewById(R.id.txtActiveStatusSmall);
        txtActivePrice = findViewById(R.id.txtActivePrice);
        imgActiveSP = findViewById(R.id.imgActiveSP);
        btnHuyDon = findViewById(R.id.btnHuyDon);

        tabTatCa = findViewById(R.id.tabTatCa);
        tabDangXuLy = findViewById(R.id.tabDangXuLy);
        tabDangGiao = findViewById(R.id.tabDangGiao);
        tabDaHoanThanh = findViewById(R.id.tabDaHoanThanh);
    }

    private void setupTabListeners() {
        tabTatCa.setOnClickListener(v -> filterOrders("ALL"));
        tabDangXuLy.setOnClickListener(v -> filterOrders("PROCESSING"));
        tabDangGiao.setOnClickListener(v -> filterOrders("DELIVERING"));
        tabDaHoanThanh.setOnClickListener(v -> filterOrders("COMPLETED"));
    }

    private void filterOrders(String type) {
        updateTabUI(type);
        List<DonHangModel> filteredList = new ArrayList<>();
        
        // Luôn tìm đơn hàng active để hiển thị (các đơn chưa Xong hoặc Hủy)
        DonHangModel activeOrder = null;
        for (DonHangModel order : fullOrderList) {
            String status = order.getTrangThai().toUpperCase();
            if (!status.contains("HOÀN THÀNH") && !status.contains("ĐÃ HỦY")) {
                activeOrder = order;
                break;
            }
        }
        
        // Cập nhật UI Active Card dựa trên đơn hàng mới nhất (nếu có)
        if (activeOrder == null && !fullOrderList.isEmpty()) {
            activeOrder = fullOrderList.get(0);
        }

        if (activeOrder != null) {
            layoutActiveOrderCard.setVisibility(View.VISIBLE);
            updateActiveOrderUI(activeOrder);
        } else {
            layoutActiveOrderCard.setVisibility(View.GONE);
        }

        // Lọc danh sách hiển thị ở dưới (bao gồm cả đơn active để người dùng dễ theo dõi)
        for (DonHangModel order : fullOrderList) {
            String status = order.getTrangThai().toUpperCase();
            switch (type) {
                case "ALL":
                    filteredList.add(order);
                    break;
                case "PROCESSING":
                    if (status.contains("XÁC NHẬN") || status.contains("CHUẨN BỊ")) {
                        filteredList.add(order);
                    }
                    break;
                case "DELIVERING":
                    if (status.contains("GIAO")) {
                        filteredList.add(order);
                    }
                    break;
                case "COMPLETED":
                    if (status.contains("HOÀN THÀNH")) {
                        filteredList.add(order);
                    }
                    break;
            }
        }

        adapter = new LichSuDonHangAdapter(this, filteredList);
        rvLichSuDonHang.setLayoutManager(new LinearLayoutManager(this));
        rvLichSuDonHang.setAdapter(adapter);
    }

    private void updateTabUI(String type) {
        int selectedBg = R.drawable.bg_category_selected;
        int unselectedBg = R.drawable.bg_category_unselected;
        int white = Color.WHITE;
        int grey = Color.parseColor("#666666");
        int lightGrey = Color.parseColor("#EDEDED");

        tabTatCa.setBackgroundResource(unselectedBg);
        tabTatCa.setBackgroundTintList(ColorStateList.valueOf(lightGrey));
        tabTatCa.setTextColor(grey);
        tabTatCa.setTypeface(null, android.graphics.Typeface.NORMAL);

        tabDangXuLy.setBackgroundResource(unselectedBg);
        tabDangXuLy.setBackgroundTintList(ColorStateList.valueOf(lightGrey));
        tabDangXuLy.setTextColor(grey);
        tabDangXuLy.setTypeface(null, android.graphics.Typeface.NORMAL);

        tabDangGiao.setBackgroundResource(unselectedBg);
        tabDangGiao.setBackgroundTintList(ColorStateList.valueOf(lightGrey));
        tabDangGiao.setTextColor(grey);
        tabDangGiao.setTypeface(null, android.graphics.Typeface.NORMAL);

        tabDaHoanThanh.setBackgroundResource(unselectedBg);
        tabDaHoanThanh.setBackgroundTintList(ColorStateList.valueOf(lightGrey));
        tabDaHoanThanh.setTextColor(grey);
        tabDaHoanThanh.setTypeface(null, android.graphics.Typeface.NORMAL);

        switch (type) {
            case "ALL":
                tabTatCa.setBackgroundResource(selectedBg);
                tabTatCa.setBackgroundTintList(null);
                tabTatCa.setTextColor(white);
                tabTatCa.setTypeface(null, android.graphics.Typeface.BOLD);
                break;
            case "PROCESSING":
                tabDangXuLy.setBackgroundResource(selectedBg);
                tabDangXuLy.setBackgroundTintList(null);
                tabDangXuLy.setTextColor(white);
                tabDangXuLy.setTypeface(null, android.graphics.Typeface.BOLD);
                break;
            case "DELIVERING":
                tabDangGiao.setBackgroundResource(selectedBg);
                tabDangGiao.setBackgroundTintList(null);
                tabDangGiao.setTextColor(white);
                tabDangGiao.setTypeface(null, android.graphics.Typeface.BOLD);
                break;
            case "COMPLETED":
                tabDaHoanThanh.setBackgroundResource(selectedBg);
                tabDaHoanThanh.setBackgroundTintList(null);
                tabDaHoanThanh.setTextColor(white);
                tabDaHoanThanh.setTypeface(null, android.graphics.Typeface.BOLD);
                break;
        }
    }

    private void loadData() {
        fullOrderList = dbHelper.getDonHangByTaiKhoan(userId);
        if (fullOrderList == null) fullOrderList = new ArrayList<>();
        Collections.sort(fullOrderList, (o1, o2) -> Integer.compare(o2.getId(), o1.getId()));
        filterOrders("ALL");
    }

    private void updateActiveOrderUI(DonHangModel order) {
        DecimalFormat df = new DecimalFormat("#,###đ");
        txtActiveOrderId.setText("#DH" + order.getId());
        txtActiveStatusSmall.setText(order.getTrangThai().toUpperCase());
        txtActivePrice.setText(df.format(order.getTongTien()));
        
        // Đồng bộ load ảnh (URI hoặc Resource) cho Active Order Card
        String imagePath = order.getHinhAnhSanPhamDauTien();
        if (imagePath != null && imagePath.startsWith("content://")) {
            try {
                imgActiveSP.setImageURI(Uri.parse(imagePath));
            } catch (Exception e) {
                imgActiveSP.setImageResource(R.drawable.raucuqua);
            }
        } else if (imagePath != null && !imagePath.isEmpty()) {
            int resID = getResources().getIdentifier(imagePath, "drawable", getPackageName());
            if (resID != 0) {
                imgActiveSP.setImageResource(resID);
            } else {
                imgActiveSP.setImageResource(R.drawable.raucuqua);
            }
        } else {
            imgActiveSP.setImageResource(R.drawable.raucuqua);
        }

        resetTimeline();
        String status = order.getTrangThai().toUpperCase();
        btnHuyDon.setVisibility(View.GONE);
        layoutTimelineContainer.setVisibility(View.VISIBLE);

        if (status.contains("XÁC NHẬN")) {
            highlightStep(ivStep1, tvStep1, null, "#F57C00");
            txtTrangThaiDonHang.setText("CHỜ XÁC NHẬN");
            txtTrangThaiDonHang.setTextColor(Color.parseColor("#F57C00"));
            txtThoiGianDuKien.setText("Đang chờ...");
            txtGioDuKien.setText("Shop đang kiểm tra đơn hàng của bạn");
            imgIconTrangThai.setImageResource(R.drawable.ic_donhang);
            imgIconTrangThai.setImageTintList(ColorStateList.valueOf(Color.parseColor("#F57C00")));
            btnHuyDon.setVisibility(View.VISIBLE);
            btnHuyDon.setOnClickListener(v -> showCancelOrderDialog(order.getId()));
        } else if (status.contains("CHUẨN BỊ")) {
            highlightStep(ivStep1, tvStep1, line1, "#2E7D32");
            highlightStep(ivStep2, tvStep2, null, "#F57C00");
            txtTrangThaiDonHang.setText("ĐANG CHUẨN BỊ");
            txtTrangThaiDonHang.setTextColor(Color.parseColor("#F57C00"));
            txtThoiGianDuKien.setText("~ 10 phút");
            txtGioDuKien.setText("Sản phẩm đang được đóng gói");
            imgIconTrangThai.setImageResource(R.drawable.ic_dangcb);
            imgIconTrangThai.setImageTintList(ColorStateList.valueOf(Color.parseColor("#F57C00")));
        } else if (status.contains("GIAO")) {
            highlightStep(ivStep1, tvStep1, line1, "#2E7D32");
            highlightStep(ivStep2, tvStep2, line2, "#2E7D32");
            highlightStep(ivStep3, tvStep3, null, "#F57C00");
            txtTrangThaiDonHang.setText("ĐANG GIAO HÀNG");
            txtTrangThaiDonHang.setTextColor(Color.parseColor("#2E7D32"));
            txtThoiGianDuKien.setText("~ 15 phút");
            txtGioDuKien.setText("Shipper đang trên đường đến");
            imgIconTrangThai.setImageResource(R.drawable.ic_motorbike);
            imgIconTrangThai.setImageTintList(ColorStateList.valueOf(Color.parseColor("#2E7D32")));
        } else if (status.contains("HOÀN THÀNH")) {
            highlightStep(ivStep1, tvStep1, line1, "#2E7D32");
            highlightStep(ivStep2, tvStep2, line2, "#2E7D32");
            highlightStep(ivStep3, tvStep3, line3, "#2E7D32");
            highlightStep(ivStep4, tvStep4, null, "#2E7D32");
            txtTrangThaiDonHang.setText("ĐÃ GIAO THÀNH CÔNG");
            txtTrangThaiDonHang.setTextColor(Color.parseColor("#2E7D32"));
            txtThoiGianDuKien.setText("Cảm ơn!");
            txtGioDuKien.setText("Đơn hàng đã hoàn thành");
            imgIconTrangThai.setImageResource(R.drawable.ic_home);
            imgIconTrangThai.setImageTintList(ColorStateList.valueOf(Color.parseColor("#2E7D32")));
        } else if (status.contains("HỦY")) {
            layoutTimelineContainer.setVisibility(View.GONE);
            txtTrangThaiDonHang.setText("ĐƠN HÀNG ĐÃ HỦY");
            txtTrangThaiDonHang.setTextColor(Color.RED);
            txtThoiGianDuKien.setText("Đã hủy");
            txtGioDuKien.setText("Đơn hàng này không còn hiệu lực");
            imgIconTrangThai.setImageResource(R.drawable.ic_donhang);
            imgIconTrangThai.setImageTintList(ColorStateList.valueOf(Color.RED));
        }

        layoutActiveOrderCard.setOnClickListener(v -> {
            Intent intent = new Intent(this, ChiTietDonHangActivity.class);
            intent.putExtra("ORDER_ID", order.getId());
            startActivity(intent);
        });
    }

    private void showCancelOrderDialog(int orderId) {
        new AlertDialog.Builder(this)
                .setTitle("Hủy đơn hàng")
                .setMessage("Bạn có chắc chắn muốn hủy đơn hàng này không?")
                .setPositiveButton("Hủy đơn", (dialog, which) -> {
                    dbHelper.updateOrderStatus(orderId, "ĐÃ HỦY");
                    Toast.makeText(this, "Đã hủy đơn hàng thành công", Toast.LENGTH_SHORT).show();
                    loadData();
                })
                .setNegativeButton("Quay lại", null)
                .show();
    }

    private void resetTimeline() {
        int grey = Color.parseColor("#EEEEEE");
        int textGrey = Color.parseColor("#999999");
        int lineGrey = Color.parseColor("#DDDDDD");
        ivStep1.setBackgroundTintList(ColorStateList.valueOf(grey));
        ivStep1.setImageTintList(ColorStateList.valueOf(textGrey));
        tvStep1.setTextColor(textGrey);
        tvStep1.setTypeface(null, android.graphics.Typeface.NORMAL);
        ivStep2.setBackgroundTintList(ColorStateList.valueOf(grey));
        ivStep2.setImageTintList(ColorStateList.valueOf(textGrey));
        tvStep2.setTextColor(textGrey);
        tvStep2.setTypeface(null, android.graphics.Typeface.NORMAL);
        ivStep3.setBackgroundTintList(ColorStateList.valueOf(grey));
        ivStep3.setImageTintList(ColorStateList.valueOf(textGrey));
        tvStep3.setTextColor(textGrey);
        tvStep3.setTypeface(null, android.graphics.Typeface.NORMAL);
        ivStep4.setBackgroundTintList(ColorStateList.valueOf(grey));
        ivStep4.setImageTintList(ColorStateList.valueOf(textGrey));
        tvStep4.setTextColor(textGrey);
        tvStep4.setTypeface(null, android.graphics.Typeface.NORMAL);
        line1.setBackgroundColor(lineGrey);
        line2.setBackgroundColor(lineGrey);
        line3.setBackgroundColor(lineGrey);
    }

    private void highlightStep(ImageView iv, TextView tv, View line, String colorHex) {
        int color = Color.parseColor(colorHex);
        iv.setBackgroundTintList(ColorStateList.valueOf(color));
        iv.setImageTintList(ColorStateList.valueOf(Color.WHITE));
        tv.setTextColor(color);
        tv.setTypeface(null, android.graphics.Typeface.BOLD);
        if (line != null) line.setBackgroundColor(color);
    }
}
