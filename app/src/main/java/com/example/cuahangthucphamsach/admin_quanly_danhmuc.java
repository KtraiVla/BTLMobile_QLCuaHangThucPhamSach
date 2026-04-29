package com.example.cuahangthucphamsach;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class admin_quanly_danhmuc extends AppCompatActivity {

    private RecyclerView rvDanhMuc;
    private AdminDanhMucAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<DanhMucModel> fullList;
    private TextView txtTongDanhMuc;
    private EditText edtSearch;
    private ImageView btnBack;
    private FloatingActionButton fabAddCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_quanly_danhmuc);

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupEvents();
        loadData();
    }

    private void initViews() {
        rvDanhMuc = findViewById(R.id.rvDanhMuc);
        txtTongDanhMuc = findViewById(R.id.txtTongDanhMuc);
        edtSearch = findViewById(R.id.edtSearch);
        btnBack = findViewById(R.id.btnBack);
        fabAddCategory = findViewById(R.id.fabAddCategory);

        rvDanhMuc.setLayoutManager(new LinearLayoutManager(this));
    }

    private void setupEvents() {
        btnBack.setOnClickListener(v -> finish());

        fabAddCategory.setOnClickListener(v -> {
            startActivity(new Intent(this, admin_them_danhmuc.class));
        });

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void loadData() {
        fullList = dbHelper.getAllDanhMuc();
        txtTongDanhMuc.setText(fullList.size() + " Danh mục");
        
        adapter = new AdminDanhMucAdapter(this, fullList, dbHelper, new AdminDanhMucAdapter.OnCategoryChangeListener() {
            @Override
            public void onChanged() {
                loadData();
            }
        });
        rvDanhMuc.setAdapter(adapter);
    }

    private void filter(String text) {
        List<DanhMucModel> filteredList = new ArrayList<>();
        for (DanhMucModel item : fullList) {
            if (item.getTen().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }
        adapter.updateList(filteredList);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }
}