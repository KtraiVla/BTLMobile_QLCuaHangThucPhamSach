package com.example.cuahangthucphamsach;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class admin_dashboard extends AppCompatActivity {

    private TextView tvTotalOrders, tvTotalRevenue, tvProcessingOrders, tvCompletedOrders;
    private LinearLayout layoutRecentOrders, layoutChartBars, layoutChartLabels;
    private LinearLayout layoutCategoryStats, layoutTopSelling;
    private PieChartView pieChartCategory;
    private DatabaseHelper dbHelper;
    private DecimalFormat formatter = new DecimalFormat("#,###đ");
    private LinearLayout btnAdminHome, btnAdminProducts, btnAdminOrders, btnAdminLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        dbHelper = new DatabaseHelper(this);
        anhXaView();
        loadData();
        setupEvents();
        setupRevenueChart();
        setupCategoryStats();
        setupTopSellingProducts();
    }

    private void anhXaView() {
        tvTotalOrders = findViewById(R.id.tvTotalOrders);
        tvTotalRevenue = findViewById(R.id.tvTotalRevenue);
        tvProcessingOrders = findViewById(R.id.tvProcessingOrders);
        tvCompletedOrders = findViewById(R.id.tvCompletedOrders);
        layoutRecentOrders = findViewById(R.id.layoutRecentOrders);
        layoutChartBars = findViewById(R.id.layoutChartBars);
        layoutChartLabels = findViewById(R.id.layoutChartLabels);
        layoutCategoryStats = findViewById(R.id.layoutCategoryStats);
        layoutTopSelling = findViewById(R.id.layoutTopSelling);
        pieChartCategory = findViewById(R.id.pieChartCategory);
        
        btnAdminHome = findViewById(R.id.btnAdminHome);
        btnAdminProducts = findViewById(R.id.btnAdminProducts);
        btnAdminOrders = findViewById(R.id.btnAdminOrders);
        btnAdminLogout = findViewById(R.id.btnAdminLogout);
    }

    private void loadData() {
        tvTotalOrders.setText(String.valueOf(dbHelper.getTotalOrders()));
        tvTotalRevenue.setText(formatter.format(dbHelper.getTotalRevenue()));
        
        int processingCount = 0;
        List<DonHangModel> allOrders = dbHelper.getAllDonHang();
        for (DonHangModel order : allOrders) {
            String status = order.getTrangThai().toUpperCase();
            if (!status.contains("HOÀN THÀNH") && !status.contains("ĐÃ HỦY")) {
                processingCount++;
            }
        }
        tvProcessingOrders.setText(String.valueOf(processingCount));
        tvCompletedOrders.setText(String.valueOf(dbHelper.getOrdersByStatus("HOÀN THÀNH")));

        List<DonHangModel> recentOrders = dbHelper.getRecentOrders(5);
        layoutRecentOrders.removeAllViews();
        for (DonHangModel order : recentOrders) {
            addOrderToLayout(order);
        }
    }

    private void setupCategoryStats() {
        layoutCategoryStats.removeAllViews();
        Map<String, Double> categoryRevenue = dbHelper.getRevenueByCategory();
        double totalRevenue = 0;
        for (Double val : categoryRevenue.values()) totalRevenue += val;

        List<PieChartView.PieEntry> pieEntries = new ArrayList<>();
        int colorIndex = 0;
        int[] colors = {
            Color.parseColor("#4CAF50"), Color.parseColor("#2196F3"),
            Color.parseColor("#FF9800"), Color.parseColor("#F44336"),
            Color.parseColor("#9C27B0"), Color.parseColor("#00BCD4")
        };

        for (Map.Entry<String, Double> entry : categoryRevenue.entrySet()) {
            pieEntries.add(new PieChartView.PieEntry(entry.getKey(), entry.getValue().floatValue()));
            
            double percentage = totalRevenue > 0 ? (entry.getValue() / totalRevenue) * 100 : 0;

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(0, 0, 0, dpToPx(12));

            LinearLayout header = new LinearLayout(this);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            
            View colorBox = new View(this);
            LinearLayout.LayoutParams boxParams = new LinearLayout.LayoutParams(dpToPx(12), dpToPx(12));
            boxParams.rightMargin = dpToPx(8);
            colorBox.setLayoutParams(boxParams);
            colorBox.setBackgroundColor(colors[colorIndex % colors.length]);

            TextView tvName = new TextView(this);
            tvName.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
            tvName.setText(entry.getKey() + " (" + String.format(Locale.getDefault(), "%.1f%%", percentage) + ")");
            tvName.setTextColor(Color.BLACK);
            tvName.setTextSize(13);

            TextView tvVal = new TextView(this);
            tvVal.setText(formatter.format(entry.getValue()));
            tvVal.setTextColor(Color.parseColor("#666666"));
            tvVal.setTextSize(12);

            header.addView(colorBox);
            header.addView(tvName);
            header.addView(tvVal);
            row.addView(header);
            
            layoutCategoryStats.addView(row);
            colorIndex++;
        }
        
        if (pieChartCategory != null) {
            pieChartCategory.setData(pieEntries);
        }
    }

    private void setupTopSellingProducts() {
        layoutTopSelling.removeAllViews();
        List<SanPhamModel> topProducts = dbHelper.getTopSellingProducts(5);
        
        for (SanPhamModel sp : topProducts) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, dpToPx(10), 0, dpToPx(10));
            row.setGravity(Gravity.CENTER_VERTICAL);
            
            TextView tvName = new TextView(this);
            tvName.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
            tvName.setText(sp.getTen());
            tvName.setTextColor(Color.BLACK);
            tvName.setTextSize(14);
            
            TextView tvSold = new TextView(this);
            tvSold.setText("Đã bán: " + sp.getDaBan());
            tvSold.setTextColor(Color.parseColor("#666666"));
            tvSold.setTextSize(12);
            tvSold.setBackgroundResource(R.drawable.bg_badge_blue);
            tvSold.setPadding(dpToPx(8), dpToPx(2), dpToPx(8), dpToPx(2));
            tvSold.setTextColor(Color.parseColor("#1976D2"));

            row.addView(tvName);
            row.addView(tvSold);
            layoutTopSelling.addView(row);
            
            View divider = new View(this);
            divider.setLayoutParams(new LinearLayout.LayoutParams(-1, dpToPx(1)));
            divider.setBackgroundColor(Color.parseColor("#F5F5F5"));
            layoutTopSelling.addView(divider);
        }
    }

    private void setupRevenueChart() {
        layoutChartBars.removeAllViews();
        layoutChartLabels.removeAllViews();

        List<Double> revenues = new ArrayList<>();
        List<String> dayLabels = new ArrayList<>();
        SimpleDateFormat sdfDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        SimpleDateFormat sdfDay = new SimpleDateFormat("EE", Locale.ENGLISH);

        Calendar cal = Calendar.getInstance();
        for (int i = 0; i < 7; i++) {
            String dateStr = sdfDate.format(cal.getTime());
            String dayStr = sdfDay.format(cal.getTime());
            
            if (dayStr.contains("Mon")) dayStr = "T2";
            else if (dayStr.contains("Tue")) dayStr = "T3";
            else if (dayStr.contains("Wed")) dayStr = "T4";
            else if (dayStr.contains("Thu")) dayStr = "T5";
            else if (dayStr.contains("Fri")) dayStr = "T6";
            else if (dayStr.contains("Sat")) dayStr = "T7";
            else if (dayStr.contains("Sun")) dayStr = "CN";

            revenues.add(dbHelper.getRevenueByDate(dateStr));
            dayLabels.add(dayStr);
            cal.add(Calendar.DATE, -1);
        }

        Collections.reverse(revenues);
        Collections.reverse(dayLabels);

        double maxRevenue = Collections.max(revenues);
        double chartMax = maxRevenue == 0 ? 1000000 : maxRevenue * 1.25;

        for (int i = 0; i < 7; i++) {
            double revenue = revenues.get(i);
            String label = dayLabels.get(i);

            LinearLayout container = new LinearLayout(this);
            container.setOrientation(LinearLayout.VERTICAL);
            container.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            LinearLayout.LayoutParams containerParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f);
            container.setLayoutParams(containerParams);

            TextView tvValue = new TextView(this);
            String valueStr = "";
            if (revenue >= 1000000) {
                valueStr = new DecimalFormat("#.#").format(revenue / 1000000.0) + "tr";
            } else if (revenue >= 1000) {
                valueStr = new DecimalFormat("#").format(revenue / 1000.0) + "k";
            } else if (revenue > 0) {
                valueStr = (int)revenue + "đ";
            } else {
                valueStr = "0";
            }
            tvValue.setText(valueStr);
            tvValue.setTextSize(10);
            tvValue.setGravity(Gravity.CENTER);
            tvValue.setTextColor(Color.parseColor("#333333"));
            tvValue.setTypeface(null, android.graphics.Typeface.BOLD);
            tvValue.setPadding(0, 0, 0, dpToPx(4));

            View bar = new View(this);
            int barHeight = (int) ((revenue / chartMax) * 110); 
            if (barHeight < 4 && revenue > 0) barHeight = 4;

            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(dpToPx(20), dpToPx(barHeight));
            bar.setLayoutParams(barParams);
            
            GradientDrawable shape = new GradientDrawable();
            shape.setShape(GradientDrawable.RECTANGLE);
            float radius = (float) dpToPx(6);
            shape.setCornerRadii(new float[]{radius, radius, radius, radius, 0, 0, 0, 0});
            
            if (revenue == maxRevenue && revenue > 0) {
                shape.setColor(Color.parseColor("#2E7D32"));
            } else {
                shape.setColor(Color.parseColor("#A5D6A7"));
            }
            bar.setBackground(shape);

            container.addView(tvValue);
            container.addView(bar);
            layoutChartBars.addView(container);

            TextView tvLabel = new TextView(this);
            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            tvLabel.setLayoutParams(labelParams);
            tvLabel.setText(label);
            tvLabel.setGravity(Gravity.CENTER);
            tvLabel.setTextSize(11);
            tvLabel.setTextColor(Color.parseColor("#666666"));
            if (i == 6) {
                tvLabel.setTextColor(Color.parseColor("#2E7D32"));
                tvLabel.setTypeface(null, android.graphics.Typeface.BOLD);
            }
            layoutChartLabels.addView(tvLabel);
        }
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }

    private void addOrderToLayout(DonHangModel order) {
        View view = LayoutInflater.from(this).inflate(R.layout.item_order_recent, layoutRecentOrders, false);
        
        TextView tvOrderId = view.findViewById(R.id.tvRecentOrderId);
        TextView tvCustomer = view.findViewById(R.id.tvRecentCustomer);
        TextView tvAmount = view.findViewById(R.id.tvRecentAmount);
        TextView tvStatus = view.findViewById(R.id.tvRecentStatus);
        ImageView imgProduct = view.findViewById(R.id.imgRecentProduct);

        tvOrderId.setText("#DH-" + order.getId());
        tvCustomer.setText(order.getTenSanPhamDauTien() != null ? order.getTenSanPhamDauTien() : "N/A");
        tvAmount.setText(formatter.format(order.getTongTien()));
        tvStatus.setText(order.getTrangThai());

        String status = order.getTrangThai().toUpperCase();
        if (status.contains("HỦY")) {
            tvStatus.setTextColor(Color.parseColor("#D32F2F"));
            tvStatus.setBackgroundResource(R.drawable.bg_badge_red);
        } else if (status.contains("HOÀN THÀNH")) {
            tvStatus.setTextColor(Color.parseColor("#2E7D32"));
            tvStatus.setBackgroundResource(R.drawable.bg_badge_green);
        } else if (status.contains("CHỜ XÁC NHẬN") || status.contains("CHUẨN BỊ") || status.contains("XỬ LÝ")) {
            tvStatus.setTextColor(Color.parseColor("#F57C00"));
            tvStatus.setBackgroundResource(R.drawable.bg_badge_orange);
        } else {
            tvStatus.setTextColor(Color.parseColor("#1976D2"));
            tvStatus.setBackgroundResource(R.drawable.bg_badge_blue);
        }

        String imageName = order.getHinhAnhSanPhamDauTien();
        if (imageName != null && imageName.startsWith("content://")) {
            try { imgProduct.setImageURI(Uri.parse(imageName)); } 
            catch (Exception e) { imgProduct.setImageResource(R.drawable.raucuqua); }
        } else if (imageName != null && !imageName.isEmpty()) {
            int resId = getResources().getIdentifier(imageName, "drawable", getPackageName());
            imgProduct.setImageResource(resId != 0 ? resId : R.drawable.raucuqua);
        } else {
            imgProduct.setImageResource(R.drawable.raucuqua);
        }

        layoutRecentOrders.addView(view);
    }

    private void setupEvents() {
        btnAdminLogout.setOnClickListener(v -> {
            startActivity(new Intent(this, dangnhap.class));
            finish();
        });

        findViewById(R.id.btnAdminAddProduct).setOnClickListener(v -> {
            startActivity(new Intent(this, admin_them_sanpham.class));
        });
        
        findViewById(R.id.btnAdminManageUsers).setOnClickListener(v -> {
            startActivity(new Intent(this, admin_quanly_nguoidung.class));
        });

        findViewById(R.id.btnAdminManageCatalog).setOnClickListener(v -> {
            startActivity(new Intent(this, admin_quanly_danhmuc.class));
        });

        View btnManageImport = findViewById(R.id.btnAdminManageImport);
        if (btnManageImport != null) {
            btnManageImport.setOnClickListener(v -> {
                startActivity(new Intent(this, admin_quanly_nhaphang.class));
            });
        }

        btnAdminProducts.setOnClickListener(v -> {
            startActivity(new Intent(this, admin_quanly_tonkho.class));
            finish();
            overridePendingTransition(0, 0);
        });

        btnAdminOrders.setOnClickListener(v -> {
            startActivity(new Intent(this, admin_quanly_donhang.class));
            finish();
            overridePendingTransition(0, 0);
        });

        findViewById(R.id.tvAdminSeeAllOrders).setOnClickListener(v -> {
            startActivity(new Intent(this, admin_quanly_donhang.class));
        });
    }
}
