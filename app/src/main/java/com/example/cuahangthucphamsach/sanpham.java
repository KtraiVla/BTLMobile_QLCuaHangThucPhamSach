package com.example.cuahangthucphamsach;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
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
import java.util.List;

public class sanpham extends AppCompatActivity {

    LinearLayout btnHome, btnProducts, btnCart, btnAccount, layoutDefaultContent, layoutFilteredResults;
    RecyclerView rvGoiY, rvRauCu, rvTraiCay, rvThit, rvCombo, rvFilteredProducts;
    DatabaseHelper dbHelper;
    SanPhamAdapter raucuAdapter, traicayAdapter, thitAdapter, comboAdapter, filteredAdapter;
    GoiYAdapter goiyAdapter;
    TextView txtCartBadge, tabAll, tabRauCu, tabTraiCay, tabThit, tabHaiSan, tabHatKho, tabCombo, txtFilterTitle;
    FrameLayout btnGoToCart;
    EditText edtSearch;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sanpham);

        dbHelper = new DatabaseHelper(this);
        SharedPreferences sharedPref = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
        userId = sharedPref.getInt("userId", 1);

        anhXaView();
        loadData();
        updateCartBadge();
        setupEvents();

        // Xử lý Intent từ trang chủ
        int categoryId = getIntent().getIntExtra("CATEGORY_ID", -1);
        String categoryName = getIntent().getStringExtra("CATEGORY_NAME");
        if (categoryId != -1) {
            TextView targetTab = null;
            if (categoryId == 1) targetTab = tabRauCu;
            else if (categoryId == 2) targetTab = tabTraiCay;
            else if (categoryId == 3) targetTab = tabThit;
            else if (categoryId == 4) targetTab = tabHaiSan;
            else if (categoryId == 5) targetTab = tabHatKho;
            else if (categoryId == 8) targetTab = tabCombo;

            if (targetTab != null) {
                filterByCategory(categoryId, categoryName, targetTab);
            }
        }
    }

    private void anhXaView() {
        btnHome = findViewById(R.id.btnHome);
        btnProducts = findViewById(R.id.btnProducts);
        btnCart = findViewById(R.id.btnCart);
        btnAccount = findViewById(R.id.btnAccount);
        txtCartBadge = findViewById(R.id.txtCartBadge);
        btnGoToCart = findViewById(R.id.btnGoToCart);
        edtSearch = findViewById(R.id.edtSearch);

        rvGoiY = findViewById(R.id.rvGoiY);
        rvCombo = findViewById(R.id.rvCombo);
        rvRauCu = findViewById(R.id.rvRauCu);
        rvTraiCay = findViewById(R.id.rvTraiCay);
        rvThit = findViewById(R.id.rvThit);
        rvFilteredProducts = findViewById(R.id.rvFilteredProducts);

        tabAll = findViewById(R.id.tabAll);
        tabRauCu = findViewById(R.id.tabRauCu);
        tabTraiCay = findViewById(R.id.tabTraiCay);
        tabThit = findViewById(R.id.tabThit);
        tabHaiSan = findViewById(R.id.tabHaiSan);
        tabHatKho = findViewById(R.id.tabHatKho);
        tabCombo = findViewById(R.id.tabCombo);

        layoutDefaultContent = findViewById(R.id.layoutDefaultContent);
        layoutFilteredResults = findViewById(R.id.layoutFilteredResults);
        txtFilterTitle = findViewById(R.id.txtFilterTitle);
    }

    private void setupEvents() {
        btnHome.setOnClickListener(v -> {
            startActivity(new Intent(this, trangchu.class));
            finish();
        });
        btnAccount.setOnClickListener(v -> startActivity(new Intent(this, taikhoan.class)));
        btnCart.setOnClickListener(v -> startActivity(new Intent(this, giohang.class)));
        btnGoToCart.setOnClickListener(v -> startActivity(new Intent(this, giohang.class)));

        // Search logic
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().trim().isEmpty()) {
                    showDefaultContent();
                    highlightTab(tabAll);
                } else {
                    performSearch(s.toString().trim());
                }
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Tab click logic
        tabAll.setOnClickListener(v -> {
            highlightTab(tabAll);
            showDefaultContent();
        });

        tabRauCu.setOnClickListener(v -> filterByCategory(1, "Rau củ", tabRauCu));
        tabTraiCay.setOnClickListener(v -> filterByCategory(2, "Trái cây", tabTraiCay));
        tabThit.setOnClickListener(v -> filterByCategory(3, "Thịt tươi", tabThit));
        tabHaiSan.setOnClickListener(v -> filterByCategory(4, "Hải sản", tabHaiSan));
        tabHatKho.setOnClickListener(v -> filterByCategory(5, "Hạt khô", tabHatKho));
        tabCombo.setOnClickListener(v -> filterByCategory(8, "Combo tiết kiệm", tabCombo));
    }

    private void filterByCategory(int categoryId, String title, TextView tabView) {
        highlightTab(tabView);
        List<SanPhamModel> filteredList = dbHelper.getSanPhamByDanhMuc(categoryId);
        displayFilteredResults(filteredList, "Danh mục: " + title);
    }

    private void performSearch(String query) {
        resetTabUI(); // Khi tìm kiếm thì không chọn tab nào
        List<SanPhamModel> allProducts = dbHelper.getAllSanPhamPublic();
        List<SanPhamModel> results = new ArrayList<>();
        for (SanPhamModel sp : allProducts) {
            if (sp.getTen().toLowerCase().contains(query.toLowerCase())) {
                results.add(sp);
            }
        }
        displayFilteredResults(results, "Kết quả tìm kiếm cho '" + query + "'");
    }

    private void displayFilteredResults(List<SanPhamModel> list, String title) {
        layoutDefaultContent.setVisibility(View.GONE);
        layoutFilteredResults.setVisibility(View.VISIBLE);
        txtFilterTitle.setText(title);

        filteredAdapter = new SanPhamAdapter(this, list, false, this::updateCartBadge);
        rvFilteredProducts.setLayoutManager(new GridLayoutManager(this, 2));
        rvFilteredProducts.setAdapter(filteredAdapter);
    }

    private void showDefaultContent() {
        layoutDefaultContent.setVisibility(View.VISIBLE);
        layoutFilteredResults.setVisibility(View.GONE);
    }

    private void highlightTab(TextView selectedTab) {
        resetTabUI();
        selectedTab.setBackgroundResource(R.drawable.bg_category_selected);
        selectedTab.setBackgroundTintList(null); // Reset tint của bg_category_unselected nếu có
        selectedTab.setTextColor(android.graphics.Color.WHITE);
        selectedTab.setTypeface(null, android.graphics.Typeface.BOLD);
    }

    private void resetTabUI() {
        int unselectedBg = R.drawable.bg_category_unselected;
        int unselectedColor = android.graphics.Color.parseColor("#666666");
        int lightGrey = android.graphics.Color.parseColor("#EDEDED");

        TextView[] tabs = {tabAll, tabRauCu, tabTraiCay, tabThit, tabHaiSan, tabHatKho, tabCombo};
        for (TextView tab : tabs) {
            tab.setBackgroundResource(unselectedBg);
            tab.setBackgroundTintList(android.content.res.ColorStateList.valueOf(lightGrey));
            tab.setTextColor(unselectedColor);
            tab.setTypeface(null, android.graphics.Typeface.NORMAL);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartBadge();
    }

    public void updateCartBadge() {
        int count = dbHelper.getCartCount(userId);
        txtCartBadge.setText(String.valueOf(count));
    }

    private void loadData() {
        List<SanPhamModel> listGoiY = dbHelper.getAllSanPhamPublic();
        goiyAdapter = new GoiYAdapter(this, listGoiY, this::updateCartBadge);
        rvGoiY.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvGoiY.setAdapter(goiyAdapter);

        List<SanPhamModel> listCombo = dbHelper.getSanPhamByDanhMuc(8);
        comboAdapter = new SanPhamAdapter(this, listCombo, false, this::updateCartBadge);
        rvCombo.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvCombo.setAdapter(comboAdapter);

        List<SanPhamModel> listRauCu = dbHelper.getSanPhamByDanhMuc(1);
        raucuAdapter = new SanPhamAdapter(this, listRauCu, false, this::updateCartBadge);
        rvRauCu.setLayoutManager(new GridLayoutManager(this, 2));
        rvRauCu.setAdapter(raucuAdapter);

        List<SanPhamModel> listTraiCay = dbHelper.getSanPhamByDanhMuc(2);
        traicayAdapter = new SanPhamAdapter(this, listTraiCay, false, this::updateCartBadge);
        rvTraiCay.setLayoutManager(new GridLayoutManager(this, 2));
        rvTraiCay.setAdapter(traicayAdapter);

        List<SanPhamModel> listThit = dbHelper.getSanPhamByDanhMuc(3);
        thitAdapter = new SanPhamAdapter(this, listThit, false, this::updateCartBadge);
        rvThit.setLayoutManager(new GridLayoutManager(this, 2));
        rvThit.setAdapter(thitAdapter);
    }
}
