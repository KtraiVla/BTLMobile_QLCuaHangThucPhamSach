package com.example.cuahangthucphamsach;

import android.content.ContentValues;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.cardview.widget.CardView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public class admin_quanly_tonkho extends AppCompatActivity {

    private LinearLayout btnAdminHome, btnAdminProducts, btnAdminOrders, btnAdminLogout;
    private TextView tvTotalProducts, tvLowStockCount;
    private LinearLayout layoutInventoryItems;
    private View btnAddProduct;
    private EditText edtSearchInventory;
    private ChipGroup chipGroupCategories;
    private DatabaseHelper dbHelper;
    private List<SanPhamModel> fullProductList = new ArrayList<>();
    private String currentSelectedCategory = "Tất cả danh mục";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_quanly_tonkho);

        dbHelper = new DatabaseHelper(this);
        anhXaView();
        setupEvents();
        setupSearch();
        loadCategories();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void anhXaView() {
        btnAdminHome = findViewById(R.id.btnAdminHome);
        btnAdminProducts = findViewById(R.id.btnAdminProducts);
        btnAdminOrders = findViewById(R.id.btnAdminOrders);
        btnAdminLogout = findViewById(R.id.btnAdminLogout);
        btnAddProduct = findViewById(R.id.btnAddProduct);
        edtSearchInventory = findViewById(R.id.edtSearchInventory);
        chipGroupCategories = findViewById(R.id.chipGroupCategories);

        tvTotalProducts = findViewById(R.id.tvTotalProducts);
        tvLowStockCount = findViewById(R.id.tvLowStockCount);
        layoutInventoryItems = findViewById(R.id.layoutInventoryItems);
        
        findViewById(R.id.ivBackHeader).setOnClickListener(v -> finish());
    }

    private void loadCategories() {
        chipGroupCategories.removeAllViews();
        
        // Thêm chip "Tất cả"
        addCategoryChip("Tất cả danh mục", true);
        
        List<DanhMucModel> listDM = dbHelper.getAllDanhMuc();
        for (DanhMucModel dm : listDM) {
            addCategoryChip(dm.getTen(), false);
        }
    }

    private void addCategoryChip(String categoryName, boolean isDefault) {
        Chip chip = new Chip(this);
        chip.setText(categoryName);
        chip.setCheckable(true);
        chip.setClickable(true);
        
        // Style cho Chip
        chip.setChipBackgroundColorResource(android.R.color.white);
        chip.setChipStrokeColorResource(android.R.color.darker_gray);
        chip.setChipStrokeWidth(1f);
        
        if (isDefault) {
            chip.setChecked(true);
        }

        chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                currentSelectedCategory = categoryName;
                applyFilters();
            }
        });

        chipGroupCategories.addView(chip);
    }

    private void setupSearch() {
        edtSearchInventory.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilters();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void applyFilters() {
        String query = edtSearchInventory.getText().toString().trim().toLowerCase();
        
        layoutInventoryItems.removeAllViews();
        for (SanPhamModel sp : fullProductList) {
            boolean matchesSearch = query.isEmpty() || 
                    sp.getTen().toLowerCase().contains(query) || 
                    (sp.getMaLo() != null && sp.getMaLo().toLowerCase().contains(query));
            
            boolean matchesCategory = currentSelectedCategory.equals("Tất cả danh mục") || 
                    (sp.getTenDanhMuc() != null && sp.getTenDanhMuc().equals(currentSelectedCategory));

            if (matchesSearch && matchesCategory) {
                addInventoryItem(sp);
            }
        }
    }

    private void loadData() {
        tvTotalProducts.setText(String.valueOf(dbHelper.getTotalProducts()));
        tvLowStockCount.setText(String.valueOf(dbHelper.getLowStockCount(5)));
        fullProductList = dbHelper.getAllSanPham();
        applyFilters();
    }

    private void addInventoryItem(SanPhamModel sp) {
        View itemView = LayoutInflater.from(this).inflate(R.layout.item_inventory_admin, layoutInventoryItems, false);

        ImageView img = itemView.findViewById(R.id.ivProdImg);
        TextView tvStatusBadge = itemView.findViewById(R.id.tvStatusBadge);
        TextView tvName = itemView.findViewById(R.id.tvProdName);
        TextView tvSKU = itemView.findViewById(R.id.tvProdSKU);
        TextView tvStock = itemView.findViewById(R.id.tvProdStock);
        TextView tvExpiry = itemView.findViewById(R.id.tvProdExpiry);
        ProgressBar progress = itemView.findViewById(R.id.pbStockLevel);
        SwitchCompat swStatus = itemView.findViewById(R.id.swProdStatus);
        ImageView ivEditProduct = itemView.findViewById(R.id.ivEditProduct);

        tvName.setText(sp.getTen());
        tvSKU.setText("Mã: " + (sp.getMaLo() != null ? sp.getMaLo() : "N/A"));
        tvStock.setText("Tồn: " + String.format("%02d", sp.getTonKho()) + " " + sp.getDonVi());
        
        // Tính toán hạn sử dụng còn lại
        if (sp.getHanSuDung() != null && !sp.getHanSuDung().isEmpty()) {
            long daysLeft = calculateDaysRemaining(sp.getHanSuDung());
            if (daysLeft < 0) {
                tvExpiry.setText("• Hết hạn\n" + Math.abs(daysLeft) + " ngày");
                tvExpiry.setTextColor(Color.RED);
            } else if (daysLeft == 0) {
                tvExpiry.setText("• Hết hạn\nhôm nay");
                tvExpiry.setTextColor(Color.RED);
            } else {
                tvExpiry.setText("• Còn HSD:\n" + daysLeft + " ngày");
                if (daysLeft <= 3) tvExpiry.setTextColor(Color.parseColor("#FF9800")); // Cam nếu sắp hết hạn
                else tvExpiry.setTextColor(Color.parseColor("#999999"));
            }
        } else {
            tvExpiry.setText("• HSD: N/A");
            tvExpiry.setTextColor(Color.parseColor("#999999"));
        }

        updateBadgeUI(tvStatusBadge, progress, sp.getTonKho(), sp.getHienThi());

        // Thiết lập trạng thái Switch
        swStatus.setChecked(sp.getHienThi() == 1);
        
        swStatus.setOnClickListener(v -> {
            boolean isChecked = swStatus.isChecked();
            if (!isChecked) {
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Xác nhận ngừng kinh doanh")
                        .setMessage("Sản phẩm '" + sp.getTen() + "' sẽ bị ẩn khỏi cửa hàng.")
                        .setCancelable(false)
                        .setPositiveButton("Ngừng bán", (dialog, which) -> {
                            updateProductVisibility(sp, 0);
                            updateBadgeUI(tvStatusBadge, progress, sp.getTonKho(), 0);
                        })
                        .setNegativeButton("Quay lại", (dialog, which) -> swStatus.setChecked(true))
                        .show();
            } else {
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Mở bán sản phẩm")
                        .setMessage("Sản phẩm sẽ được hiển thị công khai trở lại.")
                        .setCancelable(false)
                        .setPositiveButton("Mở bán", (dialog, which) -> {
                            updateProductVisibility(sp, 1);
                            updateBadgeUI(tvStatusBadge, progress, sp.getTonKho(), 1);
                        })
                        .setNegativeButton("Quay lại", (dialog, which) -> swStatus.setChecked(false))
                        .show();
            }
        });

        loadProductImage(img, sp.getHinhAnh());

        ivEditProduct.setOnClickListener(v -> {
            Intent intent = new Intent(this, admin_capnhat_sanpham.class);
            intent.putExtra("PRODUCT_ID", sp.getId());
            startActivity(intent);
        });

        layoutInventoryItems.addView(itemView);
    }

    private long calculateDaysRemaining(String expiryDateStr) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());
        try {
            Date expiryDate = sdf.parse(expiryDateStr);
            if (expiryDate == null) return 0;

            // Đưa ngày hiện tại về 00:00:00 để so sánh chính xác theo số ngày
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            long currentMillis = cal.getTimeInMillis();

            long expiryMillis = expiryDate.getTime();
            long diffMillis = expiryMillis - currentMillis;
            
            return TimeUnit.DAYS.convert(diffMillis, TimeUnit.MILLISECONDS);
        } catch (ParseException e) {
            return 0;
        }
    }

    private void updateProductVisibility(SanPhamModel sp, int status) {
        ContentValues values = new ContentValues();
        values.put("hienThi", status);
        if (dbHelper.updateSanPham(sp.getId(), values)) {
            sp.setHienThi(status);
            String msg = (status == 1) ? "Đã mở bán lại" : "Đã ngừng kinh doanh";
            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Lỗi cập nhật Database!", Toast.LENGTH_SHORT).show();
            loadData();
        }
    }

    private void updateBadgeUI(TextView badge, ProgressBar pb, int stock, int hienThi) {
        if (hienThi == 0) {
            badge.setText("Ngừng bán");
            badge.setBackgroundResource(R.drawable.bg_badge_red);
            badge.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            pb.setProgress(0);
        } else if (stock <= 0) {
            badge.setText("Hết hàng");
            badge.setBackgroundResource(R.drawable.bg_badge_red);
            badge.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            pb.setProgress(0);
        } else if (stock <= 5) {
            badge.setText("Sắp hết");
            badge.setBackgroundResource(R.drawable.bg_badge_orange); 
            badge.setTextColor(getResources().getColor(android.R.color.holo_orange_dark));
            pb.setProgress(25);
        } else {
            badge.setText("Đang bán");
            badge.setBackgroundResource(R.drawable.bg_badge_green);
            badge.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            pb.setProgress(75);
        }
    }

    private void loadProductImage(ImageView img, String path) {
        if (path != null && path.startsWith("content://")) {
            try { img.setImageURI(Uri.parse(path)); } catch (Exception e) { img.setImageResource(R.drawable.raucuqua); }
        } else {
            int resId = getResources().getIdentifier(path, "drawable", getPackageName());
            img.setImageResource(resId != 0 ? resId : R.drawable.raucuqua);
        }
    }

    private void setupEvents() {
        btnAdminHome.setOnClickListener(v -> {
            startActivity(new Intent(this, admin_dashboard.class));
            finish();
            overridePendingTransition(0, 0);
        });
        btnAdminOrders.setOnClickListener(v -> {
            startActivity(new Intent(this, admin_quanly_donhang.class));
            finish();
            overridePendingTransition(0, 0);
        });
        btnAdminLogout.setOnClickListener(v -> {
            startActivity(new Intent(this, dangnhap.class));
            finishAffinity();
        });
        btnAddProduct.setOnClickListener(v -> startActivity(new Intent(this, admin_them_sanpham.class)));
    }
}
