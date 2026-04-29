package com.example.cuahangthucphamsach;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import java.text.DecimalFormat;

public class chitietsanpham extends AppCompatActivity {

    ImageView imgProduct;
    TextView txtProductName, txtProductPrice, txtProductOldPrice, txtQuantity, txtProductDesc, txtFarmName, txtBadge;
    View btnBack, btnMinus, btnPlus;
    AppCompatButton btnAddToCart, btnBuyNow;
    SanPhamModel sanPham;
    int quantity = 1;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chitietsanpham);

        dbHelper = new DatabaseHelper(this);
        anhXaView();

        sanPham = (SanPhamModel) getIntent().getSerializableExtra("sanpham");
        if (sanPham != null) {
            doDuLieu();
        }

        btnBack.setOnClickListener(v -> finish());

        btnMinus.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                txtQuantity.setText(String.valueOf(quantity));
            }
        });

        btnPlus.setOnClickListener(v -> {
            if (sanPham != null) {
                if (quantity < sanPham.getTonKho()) {
                    quantity++;
                    txtQuantity.setText(String.valueOf(quantity));
                } else {
                    Toast.makeText(this, "Số lượng trong kho chỉ còn " + sanPham.getTonKho(), Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnAddToCart.setOnClickListener(v -> {
            if (sanPham != null) {
                if (sanPham.getTonKho() <= 0) {
                    Toast.makeText(this, "Sản phẩm đã hết hàng", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (quantity > sanPham.getTonKho()) {
                    Toast.makeText(this, "Số lượng vượt quá tồn kho", Toast.LENGTH_SHORT).show();
                    return;
                }
                SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
                int userId = sharedPref.getInt("userId", 1);
                dbHelper.addProductToCart(userId, sanPham.getId(), quantity);
                Toast.makeText(this, "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
            }
        });

        btnBuyNow.setOnClickListener(v -> {
            if (sanPham != null) {
                if (sanPham.getTonKho() <= 0) {
                    Toast.makeText(this, "Sản phẩm đã hết hàng", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (quantity > sanPham.getTonKho()) {
                    Toast.makeText(this, "Số lượng vượt quá tồn kho", Toast.LENGTH_SHORT).show();
                    return;
                }
                SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
                int userId = sharedPref.getInt("userId", 1);
                dbHelper.addProductToCart(userId, sanPham.getId(), quantity);
                Intent intent = new Intent(chitietsanpham.this, giohang.class);
                startActivity(intent);
            }
        });
    }

    private void anhXaView() {
        imgProduct = findViewById(R.id.imgProduct);
        txtProductName = findViewById(R.id.txtProductNameDetail);
        txtProductPrice = findViewById(R.id.txtProductPriceDetail);
        txtProductOldPrice = findViewById(R.id.txtProductOldPriceDetail);
        txtQuantity = findViewById(R.id.txtQuantity);
        txtProductDesc = findViewById(R.id.txtProductDescDetail);
        txtFarmName = findViewById(R.id.txtFarmNameDetail);
        txtBadge = findViewById(R.id.txtBadgeDetail);
        btnBack = findViewById(R.id.btnBack);
        btnMinus = findViewById(R.id.btnMinus);
        btnPlus = findViewById(R.id.btnPlus);
        btnAddToCart = findViewById(R.id.btnAddToCartDetail);
        btnBuyNow = findViewById(R.id.btnBuyNow);
    }

    private void doDuLieu() {
        txtProductName.setText(sanPham.getTen());
        DecimalFormat df = new DecimalFormat("###,###đ");
        txtProductPrice.setText(df.format(sanPham.getGiaBan()));
        
        if (sanPham.getGiaCu() > sanPham.getGiaBan()) {
            txtProductOldPrice.setVisibility(View.VISIBLE);
            txtProductOldPrice.setText(df.format(sanPham.getGiaCu()));
            txtProductOldPrice.setPaintFlags(txtProductOldPrice.getPaintFlags() | android.graphics.Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            txtProductOldPrice.setVisibility(View.GONE);
        }

        txtProductDesc.setText(sanPham.getMoTa());
        txtFarmName.setText(sanPham.getVungCanhTac() != null ? sanPham.getVungCanhTac() : "Nông trại Xanh");
        txtBadge.setText(sanPham.getTenDanhMuc() != null ? sanPham.getTenDanhMuc() : "Sản phẩm");

        if (sanPham.getTonKho() <= 0) {
            btnAddToCart.setEnabled(false);
            btnAddToCart.setText("Hết hàng");
            btnBuyNow.setEnabled(false);
            btnBuyNow.setText("Hết hàng");
            quantity = 0;
            txtQuantity.setText("0");
        }

        // Đồng bộ logic load ảnh từ URI
        String imagePath = sanPham.getHinhAnh();
        if (imagePath != null && imagePath.startsWith("content://")) {
            try {
                imgProduct.setImageURI(Uri.parse(imagePath));
            } catch (Exception e) {
                imgProduct.setImageResource(R.drawable.raucuqua);
            }
        } else {
            int resID = getResources().getIdentifier(imagePath, "drawable", getPackageName());
            if (resID != 0) {
                imgProduct.setImageResource(resID);
            } else {
                imgProduct.setImageResource(R.drawable.raucuqua);
            }
        }
    }
}
