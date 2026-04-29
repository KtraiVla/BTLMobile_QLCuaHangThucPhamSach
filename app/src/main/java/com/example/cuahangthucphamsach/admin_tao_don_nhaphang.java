package com.example.cuahangthucphamsach;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.cardview.widget.CardView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class admin_tao_don_nhaphang extends AppCompatActivity {

    private ImageView ivBack;
    private AppCompatButton btnConfirm;
    private CardView cvAddFromWarehouse, cvSelectSupplier;
    private TextView tvSelectedSupplier, tvTotalQuantity, tvTotalPrice;
    private LinearLayout layoutProductList;
    private DatabaseHelper dbHelper;
    private List<SanPhamModel> selectedProducts = new ArrayList<>();
    private String selectedSupplier = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_tao_don_nhaphang);

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupListeners();
    }

    private void initViews() {
        ivBack = findViewById(R.id.ivBack);
        btnConfirm = findViewById(R.id.btnConfirm);
        cvAddFromWarehouse = findViewById(R.id.cvAddFromWarehouse);
        cvSelectSupplier = findViewById(R.id.cvSelectSupplier);
        tvSelectedSupplier = findViewById(R.id.tvSelectedSupplier);
        tvTotalQuantity = findViewById(R.id.tvTotalQuantity);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        layoutProductList = findViewById(R.id.layoutProductList);
    }

    private void setupListeners() {
        ivBack.setOnClickListener(v -> finish());

        cvSelectSupplier.setOnClickListener(v -> showSupplierDialog());

        cvAddFromWarehouse.setOnClickListener(v -> showProductSelectionDialog());

        btnConfirm.setOnClickListener(v -> confirmImport());
    }

    private void showSupplierDialog() {
        String[] suppliers = {"Nông trại Đà Lạt Green", "HTX Rau sạch Sóc Sơn", "Vườn trái cây Mekong", "Công ty CP Thực phẩm CP"};
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Chọn nhà cung cấp");
        builder.setItems(suppliers, (dialog, which) -> {
            selectedSupplier = suppliers[which];
            tvSelectedSupplier.setText(selectedSupplier);
            tvSelectedSupplier.setTextColor(getResources().getColor(android.R.color.black));
        });
        builder.show();
    }

    private void showProductSelectionDialog() {
        List<SanPhamModel> allProducts = dbHelper.getAllSanPham();
        String[] productNames = new String[allProducts.size()];
        for (int i = 0; i < allProducts.size(); i++) {
            productNames[i] = allProducts.get(i).getTen();
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Chọn sản phẩm từ kho");
        builder.setItems(productNames, (dialog, which) -> {
            SanPhamModel selected = allProducts.get(which);
            addProductToList(selected);
        });
        builder.show();
    }

    private void addProductToList(SanPhamModel product) {
        // Kiểm tra xem sản phẩm đã có trong danh sách chưa
        for (SanPhamModel sp : selectedProducts) {
            if (sp.getId() == product.getId()) {
                Toast.makeText(this, "Sản phẩm đã có trong danh sách", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        // Tạo bản sao để lưu thông tin nhập hàng (mượn tonKho để lưu số lượng nhập)
        SanPhamModel importItem = new SanPhamModel(
                product.getId(), product.getTen(), product.getMoTa(),
                product.getIdDanhMuc(), product.getTenDanhMuc(), product.getDonVi(),
                product.getGiaBan(), product.getGiaCu(), 1, // Mặc định số lượng 1
                product.getDaBan(), product.getHinhAnh(), product.getMaLo(),
                product.getNhaCungCap(), product.getVungCanhTac(), product.getNgayNhap(),
                product.getHanSuDung(), product.getHienThi(), product.getIsFlashSale()
        );

        selectedProducts.add(importItem);
        renderProductList();
        updateSummary();
    }

    private void renderProductList() {
        layoutProductList.removeAllViews();
        for (int i = 0; i < selectedProducts.size(); i++) {
            final int index = i;
            SanPhamModel sp = selectedProducts.get(i);
            View itemView = LayoutInflater.from(this).inflate(R.layout.item_nhaphang_chon, layoutProductList, false);

            TextView tvName = itemView.findViewById(R.id.tvProductName);
            TextView tvUnit = itemView.findViewById(R.id.tvProductUnit);
            ImageView ivProd = itemView.findViewById(R.id.ivProduct);
            ImageView ivRemove = itemView.findViewById(R.id.ivRemove);
            EditText etQuantity = itemView.findViewById(R.id.etQuantity);
            EditText etPrice = itemView.findViewById(R.id.etPrice);

            tvName.setText(sp.getTen());
            tvUnit.setText(sp.getDonVi());
            
            // Set image
            int resId = getResources().getIdentifier(sp.getHinhAnh(), "drawable", getPackageName());
            if (resId != 0) {
                ivProd.setImageResource(resId);
            }

            etQuantity.setText(String.valueOf(sp.getTonKho()));
            etPrice.setText(String.valueOf((int)sp.getGiaBan()));

            etQuantity.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override
                public void afterTextChanged(Editable s) {
                    try {
                        int qty = Integer.parseInt(s.toString());
                        sp.setTonKho(qty);
                        updateSummary();
                    } catch (Exception e) {}
                }
            });

            etPrice.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override
                public void afterTextChanged(Editable s) {
                    try {
                        double price = Double.parseDouble(s.toString());
                        sp.setGiaBan(price);
                        updateSummary();
                    } catch (Exception e) {}
                }
            });

            ivRemove.setOnClickListener(v -> {
                selectedProducts.remove(index);
                renderProductList();
                updateSummary();
            });

            layoutProductList.addView(itemView);
        }
    }

    private void updateSummary() {
        int totalQty = 0;
        double totalPrice = 0;
        for (SanPhamModel sp : selectedProducts) {
            totalQty += sp.getTonKho();
            totalPrice += sp.getTonKho() * sp.getGiaBan();
        }
        tvTotalQuantity.setText(String.valueOf(totalQty));
        tvTotalPrice.setText(String.format(Locale.getDefault(), "%,.0f đ", totalPrice));
    }

    private void confirmImport() {
        if (selectedSupplier.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn nhà cung cấp", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedProducts.isEmpty()) {
            Toast.makeText(this, "Vui lòng thêm sản phẩm", Toast.LENGTH_SHORT).show();
            return;
        }

        double total = 0;
        for (SanPhamModel sp : selectedProducts) {
            total += sp.getTonKho() * sp.getGiaBan();
        }

        String date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        long result = dbHelper.taoDonNhapHang(selectedSupplier, date, total, selectedProducts);

        if (result != -1) {
            Toast.makeText(this, "Nhập hàng thành công!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Có lỗi xảy ra!", Toast.LENGTH_SHORT).show();
        }
    }
}
