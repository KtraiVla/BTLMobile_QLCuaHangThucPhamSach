package com.example.cuahangthucphamsach;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.text.DecimalFormat;
import java.util.Collections;
import java.util.List;

public class taikhoan extends AppCompatActivity {

    LinearLayout btnHome, btnProducts, btnCart, btnAccount;
    LinearLayout btnDonHangAction, btnYeuThichAction, btnDiaChiAction, btnHoTroAction;
    CardView cardOrderTracking, cardRecentOrder;
    TextView btnXemTatCaDonHang, tvUserRank, tvUserName, tvPointsValue, tvOrdersValue;
    TextView tvTrackingStatus, tvTrackingTime, tvTrackingDesc;
    ImageView imgTrackingIcon, imgHistoryItem;
    TextView tvHistoryOrderId, tvHistoryItemName, tvHistoryOrderInfo, tvHistoryStatus;
    
    // Timeline views
    ImageView ivTrackStep1, ivTrackStep2, ivTrackStep3, ivTrackStep4;
    TextView tvTrackStep1, tvTrackStep2, tvTrackStep3, tvTrackStep4;
    View lineTrack1, lineTrack2, lineTrack3, layoutTimeline;

    View btnLogout;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_taikhoan);

        dbHelper = new DatabaseHelper(this);
        anhXaView();

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(taikhoan.this, trangchu.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        btnProducts.setOnClickListener(v -> {
            startActivity(new Intent(taikhoan.this, sanpham.class));
            finish();
        });

        btnCart.setOnClickListener(v -> {
            startActivity(new Intent(taikhoan.this, giohang.class));
            finish();
        });

        btnLogout.setOnClickListener(v -> {
            SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
            sharedPref.edit().clear().apply();
            Intent intent = new Intent(taikhoan.this, dangnhap.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        View.OnClickListener openOrderListener = v -> {
            startActivity(new Intent(taikhoan.this, donhang.class));
        };
        cardOrderTracking.setOnClickListener(openOrderListener);
        btnDonHangAction.setOnClickListener(openOrderListener);
        btnXemTatCaDonHang.setOnClickListener(openOrderListener);

        btnDiaChiAction.setOnClickListener(v -> {
            startActivity(new Intent(taikhoan.this, DiaChiActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserData();
        loadActiveOrder();
        loadOrderHistory();
    }

    private void anhXaView() {
        btnHome = findViewById(R.id.btnHome);
        btnProducts = findViewById(R.id.btnProducts);
        btnCart = findViewById(R.id.btnCart);
        btnAccount = findViewById(R.id.btnAccount);
        
        btnDonHangAction = findViewById(R.id.btnDonHangAction);
        btnYeuThichAction = findViewById(R.id.btnYeuThichAction);
        btnDiaChiAction = findViewById(R.id.btnDiaChiAction);
        btnHoTroAction = findViewById(R.id.btnHoTroAction);

        cardOrderTracking = findViewById(R.id.cardOrderTracking);
        btnXemTatCaDonHang = findViewById(R.id.btnXemTatCaDonHang);
        btnLogout = findViewById(R.id.btnLogout);

        tvUserRank = findViewById(R.id.tvUserRank);
        tvUserName = findViewById(R.id.tvUserName);
        tvPointsValue = findViewById(R.id.tvPointsValue);
        tvOrdersValue = findViewById(R.id.tvOrdersValue);

        tvTrackingStatus = findViewById(R.id.tvTrackingStatus);
        tvTrackingTime = findViewById(R.id.tvTrackingTime);
        tvTrackingDesc = findViewById(R.id.tvTrackingDesc);
        imgTrackingIcon = findViewById(R.id.imgTrackingIcon);

        cardRecentOrder = findViewById(R.id.cardRecentOrder);
        imgHistoryItem = findViewById(R.id.imgHistoryItem);
        tvHistoryOrderId = findViewById(R.id.tvHistoryOrderId);
        tvHistoryItemName = findViewById(R.id.tvHistoryItemName);
        tvHistoryOrderInfo = findViewById(R.id.tvHistoryOrderInfo);
        tvHistoryStatus = findViewById(R.id.tvHistoryStatus);

        // Timeline views
        ivTrackStep1 = findViewById(R.id.ivTrackStep1);
        ivTrackStep2 = findViewById(R.id.ivTrackStep2);
        ivTrackStep3 = findViewById(R.id.ivTrackStep3);
        ivTrackStep4 = findViewById(R.id.ivTrackStep4);
        tvTrackStep1 = findViewById(R.id.tvTrackStep1);
        tvTrackStep2 = findViewById(R.id.tvTrackStep2);
        tvTrackStep3 = findViewById(R.id.tvTrackStep3);
        tvTrackStep4 = findViewById(R.id.tvTrackStep4);
        lineTrack1 = findViewById(R.id.lineTrack1);
        lineTrack2 = findViewById(R.id.lineTrack2);
        lineTrack3 = findViewById(R.id.lineTrack3);
        layoutTimeline = findViewById(R.id.layoutTimeline);
    }

    private void loadUserData() {
        SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        int userId = sharedPref.getInt("userId", 1); 

        String hoTen = dbHelper.getHoTen(userId);
        List<DonHangModel> allOrders = dbHelper.getDonHangByTaiKhoan(userId);
        
        int completedOrdersCount = 0;
        double totalSpent = 0;
        if (allOrders != null) {
            for (DonHangModel dh : allOrders) {
                if (dh.getTrangThai().toUpperCase().contains("HOÀN THÀNH")) {
                    totalSpent += dh.getTongTien();
                    completedOrdersCount++;
                }
            }
        }

        int points = (int)(totalSpent / 1000); 
        String rank = points >= 2000 ? "Thành viên Kim Cương" : (points >= 500 ? "Thành viên Vàng" : (points >= 100 ? "Thành viên Bạc" : "Thành viên Mới"));

        tvUserName.setText(hoTen);
        tvUserRank.setText(rank);
        tvPointsValue.setText(new DecimalFormat("#,###").format(points));
        tvOrdersValue.setText(String.format("%02d", completedOrdersCount));
    }

    private void loadActiveOrder() {
        SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        int userId = sharedPref.getInt("userId", 1);
        List<DonHangModel> allOrders = dbHelper.getDonHangByTaiKhoan(userId); 
        
        if (allOrders == null || allOrders.isEmpty()) {
            cardOrderTracking.setVisibility(View.GONE);
            return;
        }

        Collections.sort(allOrders, (o1, o2) -> Integer.compare(o2.getId(), o1.getId()));

        DonHangModel active = null;
        for (DonHangModel dh : allOrders) {
            String s = dh.getTrangThai().toUpperCase();
            if (!s.contains("HOÀN THÀNH") && !s.contains("ĐÃ HỦY")) {
                active = dh;
                break;
            }
        }

        if (active == null) {
            active = allOrders.get(0);
        }

        cardOrderTracking.setVisibility(View.VISIBLE);
        updateTrackingUI(active);
    }

    private void updateTrackingUI(DonHangModel dh) {
        String status = dh.getTrangThai().toUpperCase();
        resetTimeline();
        layoutTimeline.setVisibility(View.VISIBLE);

        if (status.contains("CHỜ XÁC NHẬN")) {
            highlightStep(ivTrackStep1, tvTrackStep1, null, "#F57C00");
            tvTrackingStatus.setText("CHỜ XÁC NHẬN");
            tvTrackingStatus.setTextColor(Color.parseColor("#F57C00"));
            tvTrackingTime.setText("Đang chờ...");
            tvTrackingDesc.setText("Shop đang kiểm tra đơn hàng");
            imgTrackingIcon.setImageResource(R.drawable.ic_donhang);
            imgTrackingIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#F57C00")));
        } else if (status.contains("ĐANG CHUẨN BỊ")) {
            highlightStep(ivTrackStep1, tvTrackStep1, lineTrack1, "#2E7D32");
            highlightStep(ivTrackStep2, tvTrackStep2, null, "#F57C00");
            tvTrackingStatus.setText("ĐANG CHUẨN BỊ");
            tvTrackingStatus.setTextColor(Color.parseColor("#F57C00"));
            tvTrackingTime.setText("~ 10 phút");
            tvTrackingDesc.setText("Sản phẩm đang được đóng gói");
            imgTrackingIcon.setImageResource(R.drawable.ic_dangcb);
            imgTrackingIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#F57C00")));
        } else if (status.contains("ĐANG GIAO")) {
            highlightStep(ivTrackStep1, tvTrackStep1, lineTrack1, "#2E7D32");
            highlightStep(ivTrackStep2, tvTrackStep2, lineTrack2, "#2E7D32");
            highlightStep(ivTrackStep3, tvTrackStep3, null, "#F57C00");
            tvTrackingStatus.setText("ĐANG GIAO HÀNG");
            tvTrackingStatus.setTextColor(Color.parseColor("#2E7D32"));
            tvTrackingTime.setText("~ 15 phút");
            tvTrackingDesc.setText("Shipper đang trên đường đến");
            imgTrackingIcon.setImageResource(R.drawable.ic_motorbike);
            imgTrackingIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#2E7D32")));
        } else if (status.contains("HOÀN THÀNH")) {
            highlightStep(ivTrackStep1, tvTrackStep1, lineTrack1, "#2E7D32");
            highlightStep(ivTrackStep2, tvTrackStep2, lineTrack2, "#2E7D32");
            highlightStep(ivTrackStep3, tvTrackStep3, lineTrack3, "#2E7D32");
            highlightStep(ivTrackStep4, tvTrackStep4, null, "#2E7D32");
            tvTrackingStatus.setText("ĐÃ GIAO XONG");
            tvTrackingStatus.setTextColor(Color.parseColor("#2E7D32"));
            tvTrackingTime.setText("Cảm ơn!");
            tvTrackingDesc.setText("Đơn hàng đã hoàn thành");
            imgTrackingIcon.setImageResource(R.drawable.ic_home);
            imgTrackingIcon.setImageTintList(ColorStateList.valueOf(Color.parseColor("#2E7D32")));
        } else if (status.contains("ĐÃ HỦY")) {
            layoutTimeline.setVisibility(View.GONE);
            tvTrackingStatus.setText("ĐÃ HỦY");
            tvTrackingStatus.setTextColor(Color.RED);
            tvTrackingTime.setText("Đơn hàng đã hủy");
            tvTrackingDesc.setText("Bấm để xem chi tiết");
            imgTrackingIcon.setImageResource(R.drawable.ic_donhang);
            imgTrackingIcon.setImageTintList(ColorStateList.valueOf(Color.RED));
        }
    }

    private void resetTimeline() {
        int grey = Color.parseColor("#EEEEEE");
        int textGrey = Color.parseColor("#999999");
        int lineGrey = Color.parseColor("#DDDDDD");

        ivTrackStep1.setBackgroundTintList(ColorStateList.valueOf(grey));
        ivTrackStep1.setImageTintList(ColorStateList.valueOf(textGrey));
        tvTrackStep1.setTextColor(textGrey);
        
        ivTrackStep2.setBackgroundTintList(ColorStateList.valueOf(grey));
        ivTrackStep2.setImageTintList(ColorStateList.valueOf(textGrey));
        tvTrackStep2.setTextColor(textGrey);

        ivTrackStep3.setBackgroundTintList(ColorStateList.valueOf(grey));
        ivTrackStep3.setImageTintList(ColorStateList.valueOf(textGrey));
        tvTrackStep3.setTextColor(textGrey);

        ivTrackStep4.setBackgroundTintList(ColorStateList.valueOf(grey));
        ivTrackStep4.setImageTintList(ColorStateList.valueOf(textGrey));
        tvTrackStep4.setTextColor(textGrey);

        lineTrack1.setBackgroundColor(lineGrey);
        lineTrack2.setBackgroundColor(lineGrey);
        lineTrack3.setBackgroundColor(lineGrey);
    }

    private void highlightStep(ImageView iv, TextView tv, View line, String colorHex) {
        int color = Color.parseColor(colorHex);
        iv.setBackgroundTintList(ColorStateList.valueOf(color));
        iv.setImageTintList(ColorStateList.valueOf(Color.WHITE));
        tv.setTextColor(color);
        if (line != null) {
            line.setBackgroundColor(color);
        }
    }

    private void loadOrderHistory() {
        SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        int userId = sharedPref.getInt("userId", 1);
        List<DonHangModel> allOrders = dbHelper.getDonHangByTaiKhoan(userId);
        
        if (allOrders == null || allOrders.isEmpty()) {
            cardRecentOrder.setVisibility(View.GONE);
            return;
        }

        Collections.sort(allOrders, (o1, o2) -> Integer.compare(o2.getId(), o1.getId()));

        DonHangModel historyOrder = null;
        for (DonHangModel dh : allOrders) {
            String s = dh.getTrangThai().toUpperCase();
            if (s.contains("HOÀN THÀNH") || s.contains("ĐÃ HỦY")) {
                historyOrder = dh;
                break;
            }
        }

        if (historyOrder == null) {
            cardRecentOrder.setVisibility(View.GONE);
            return;
        }
        
        cardRecentOrder.setVisibility(View.VISIBLE);
        tvHistoryOrderId.setText("#DH-" + historyOrder.getId());
        tvHistoryItemName.setText(historyOrder.getTenSanPhamDauTien());
        tvHistoryOrderInfo.setText(historyOrder.getNgayDat() + " • " + new DecimalFormat("#,###").format(historyOrder.getTongTien()) + "đ");

        tvHistoryStatus.setText(historyOrder.getTrangThai().toUpperCase());
        if (historyOrder.getTrangThai().toUpperCase().contains("HOÀN THÀNH")) {
            tvHistoryStatus.setTextColor(Color.parseColor("#2E7D32"));
            tvHistoryStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E8F5E9")));
        } else {
            tvHistoryStatus.setTextColor(Color.RED);
            tvHistoryStatus.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFEBEE")));
        }

        int resId = getResources().getIdentifier(historyOrder.getHinhAnhSanPhamDauTien(), "drawable", getPackageName());
        if (resId != 0) imgHistoryItem.setImageResource(resId);
    }
}
