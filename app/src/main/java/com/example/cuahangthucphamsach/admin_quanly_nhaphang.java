package com.example.cuahangthucphamsach;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;

public class admin_quanly_nhaphang extends AppCompatActivity {

    private RecyclerView rvNhapHang;
    private NhapHangAdapter adapter;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_quanly_nhaphang);
        
        dbHelper = new DatabaseHelper(this);
        rvNhapHang = findViewById(R.id.rvNhapHang);
        rvNhapHang.setLayoutManager(new LinearLayoutManager(this));

        FloatingActionButton fabAddImport = findViewById(R.id.fabAddImport);
        fabAddImport.setOnClickListener(v -> {
            Intent intent = new Intent(admin_quanly_nhaphang.this, admin_tao_don_nhaphang.class);
            startActivity(intent);
        });

        ImageView ivBack = findViewById(R.id.ivBack);
        if (ivBack != null) {
            ivBack.setOnClickListener(v -> finish());
        } else {
            findViewById(R.id.layoutHeaderAdmin).setOnClickListener(v -> finish());
        }
        
        loadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        List<NhapHangModel> list = dbHelper.getAllNhapHang();
        adapter = new NhapHangAdapter(list);
        rvNhapHang.setAdapter(adapter);
    }
}
