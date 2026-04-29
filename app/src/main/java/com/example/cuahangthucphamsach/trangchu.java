package com.example.cuahangthucphamsach;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class trangchu extends AppCompatActivity {

    RecyclerView rvDanhMuc, rvFlashSale, rvCombo, rvSanPhamMoi, rvGoiY, rvSearchResults;
    DanhMucAdapter danhMucAdapter;
    SanPhamAdapter flashSaleAdapter, sanPhamMoiAdapter, comboAdapter, searchResultAdapter;
    GoiYAdapter goiyAdapter;
    DatabaseHelper dbHelper;
    TextView txtCartBadge, btnBackToHome, txtAddressHome, txtFlashSaleTimer;
    FrameLayout btnGoToCart;
    EditText edtSearch;
    LinearLayout layoutDefaultContent, layoutSearchResults;
    int userId;
    CountDownTimer countDownTimer;

    LinearLayout btnHome, btnProducts, btnCart, btnAccount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trangchu);

        anhXaView();
        dbHelper = new DatabaseHelper(this);
        
        SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        userId = sharedPref.getInt("userId", 1);

        loadData();
        updateCartBadge();
        setupSearch();
        startFlashSaleCountdown();

        btnProducts.setOnClickListener(v -> startActivity(new Intent(trangchu.this, sanpham.class)));
        btnCart.setOnClickListener(v -> startActivity(new Intent(trangchu.this, giohang.class)));
        btnAccount.setOnClickListener(v -> startActivity(new Intent(trangchu.this, taikhoan.class)));
        btnGoToCart.setOnClickListener(v -> startActivity(new Intent(trangchu.this, giohang.class)));
        
        btnBackToHome.setOnClickListener(v -> {
            edtSearch.setText("");
            showDefaultContent();
        });
    }

    private void startFlashSaleCountdown() {
        // Ví dụ: Flash Sale kết thúc vào cuối ngày hôm nay
        Calendar now = Calendar.getInstance();
        Calendar endOfDay = Calendar.getInstance();
        endOfDay.set(Calendar.HOUR_OF_DAY, 23);
        endOfDay.set(Calendar.MINUTE, 59);
        endOfDay.set(Calendar.SECOND, 59);

        long millisInFuture = endOfDay.getTimeInMillis() - now.getTimeInMillis();

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        countDownTimer = new CountDownTimer(millisInFuture, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int hours = (int) (millisUntilFinished / (1000 * 60 * 60));
                int minutes = (int) (millisUntilFinished / (1000 * 60)) % 60;
                int seconds = (int) (millisUntilFinished / 1000) % 60;

                txtFlashSaleTimer.setText(String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds));
            }

            @Override
            public void onFinish() {
                txtFlashSaleTimer.setText("00:00:00");
            }
        }.start();
    }

    private void setupSearch() {
        edtSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(edtSearch.getText().toString());
                return true;
            }
            return false;
        });

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().trim().isEmpty()) {
                    showDefaultContent();
                } else {
                    performSearch(s.toString().trim());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void performSearch(String query) {
        if (query.isEmpty()) {
            showDefaultContent();
            return;
        }

        List<SanPhamModel> allProducts = dbHelper.getAllSanPhamPublic();
        List<SanPhamModel> filteredList = new ArrayList<>();

        for (SanPhamModel sp : allProducts) {
            if (sp.getTen().toLowerCase().contains(query.toLowerCase())) {
                filteredList.add(sp);
            }
        }

        layoutDefaultContent.setVisibility(View.GONE);
        layoutSearchResults.setVisibility(View.VISIBLE);

        searchResultAdapter = new SanPhamAdapter(this, filteredList, false, this::updateCartBadge);
        rvSearchResults.setLayoutManager(new GridLayoutManager(this, 2));
        rvSearchResults.setAdapter(searchResultAdapter);
    }

    private void showDefaultContent() {
        layoutDefaultContent.setVisibility(View.VISIBLE);
        layoutSearchResults.setVisibility(View.GONE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartBadge();
        updateAddress();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }

    private void updateAddress() {
        String address = dbHelper.getDiaChi(userId);
        if (address != null && !address.isEmpty()) {
            txtAddressHome.setText(address);
        } else {
            txtAddressHome.setText("Thêm địa chỉ giao hàng");
        }
    }

    private void anhXaView() {
        rvDanhMuc = findViewById(R.id.rvDanhMuc);
        rvFlashSale = findViewById(R.id.rvFlashSale);
        rvCombo = findViewById(R.id.rvCombo);
        rvSanPhamMoi = findViewById(R.id.rvSanPhamMoi);
        rvGoiY = findViewById(R.id.rvGoiY);
        rvSearchResults = findViewById(R.id.rvSearchResults);
        
        txtCartBadge = findViewById(R.id.txtCartBadge);
        btnGoToCart = findViewById(R.id.btnGoToCart);
        edtSearch = findViewById(R.id.edtSearch);
        btnBackToHome = findViewById(R.id.btnBackToHome);
        txtAddressHome = findViewById(R.id.txtAddressHome);
        txtFlashSaleTimer = findViewById(R.id.txtFlashSaleTimer);
        
        layoutDefaultContent = findViewById(R.id.layoutDefaultContent);
        layoutSearchResults = findViewById(R.id.layoutSearchResults);

        btnHome = findViewById(R.id.btnHome);
        btnProducts = findViewById(R.id.btnProducts);
        btnCart = findViewById(R.id.btnCart);
        btnAccount = findViewById(R.id.btnAccount);
    }

    public void updateCartBadge() {
        int count = dbHelper.getCartCount(userId);
        txtCartBadge.setText(String.valueOf(count));
    }

    private void loadData() {
        List<DanhMucModel> listDM = dbHelper.getAllDanhMuc();
        rvDanhMuc.setLayoutManager(new GridLayoutManager(this, 4));
        danhMucAdapter = new DanhMucAdapter(this, listDM);
        rvDanhMuc.setAdapter(danhMucAdapter);

        List<SanPhamModel> listFlash = dbHelper.getFlashSaleSanPham();
        flashSaleAdapter = new SanPhamAdapter(this, listFlash, true, this::updateCartBadge);
        rvFlashSale.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvFlashSale.setAdapter(flashSaleAdapter);

        List<SanPhamModel> listCombo = dbHelper.getSanPhamByDanhMuc(8);
        comboAdapter = new SanPhamAdapter(this, listCombo, false, this::updateCartBadge);
        rvCombo.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvCombo.setAdapter(comboAdapter);

        List<SanPhamModel> listNew = dbHelper.getAllSanPhamPublic();
        if(listNew.size() > 4) listNew = listNew.subList(0, 4);
        sanPhamMoiAdapter = new SanPhamAdapter(this, listNew, false, this::updateCartBadge);
        rvSanPhamMoi.setLayoutManager(new GridLayoutManager(this, 2));
        rvSanPhamMoi.setAdapter(sanPhamMoiAdapter);

        List<SanPhamModel> listGoiY = dbHelper.getAllSanPhamPublic();
        goiyAdapter = new GoiYAdapter(this, listGoiY, this::updateCartBadge);
        rvGoiY.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvGoiY.setAdapter(goiyAdapter);
    }
}
