package com.example.cuahangthucphamsach;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.cardview.widget.CardView;

public class admin_them_danhmuc extends AppCompatActivity {

    private ImageView ivBack, ivPreview;
    private EditText etTenDanhMuc, etMoTa;
    private CardView btnChonAnh, btnSubmit;
    private LinearLayout layoutUpload;
    private SwitchCompat swVisible;
    private DatabaseHelper dbHelper;
    private Uri imageUri;
    private String selectedIcon = "ic_leaf"; // Default icon
    private static final int PICK_IMAGE_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_them_danhmuc);

        dbHelper = new DatabaseHelper(this);
        initViews();
        setupEvents();
    }

    private void initViews() {
        ivBack = findViewById(R.id.ivBack);
        ivPreview = findViewById(R.id.ivPreview);
        etTenDanhMuc = findViewById(R.id.etTenDanhMuc);
        etMoTa = findViewById(R.id.etMoTa);
        btnChonAnh = findViewById(R.id.btnChonAnh);
        btnSubmit = findViewById(R.id.btnSubmit);
        layoutUpload = findViewById(R.id.layoutUpload);
        swVisible = findViewById(R.id.swVisible);

        // Icon selection logic (simple version)
        View icon1 = findViewById(R.id.icon1);
        View icon2 = findViewById(R.id.icon2);

        if (icon1 != null) {
            icon1.setOnClickListener(v -> {
                selectedIcon = "ic_leaf";
                updateIconSelection(icon1, icon2);
            });
        }
        if (icon2 != null) {
            icon2.setOnClickListener(v -> {
                selectedIcon = "ic_apple";
                updateIconSelection(icon2, icon1);
            });
        }
    }

    private void updateIconSelection(View selected, View unselected) {
        if (selected instanceof CardView) {
            ((CardView) selected).setCardBackgroundColor(getResources().getColor(android.R.color.holo_green_dark));
        }
        if (unselected instanceof CardView) {
            ((CardView) unselected).setCardBackgroundColor(0xFFEDEDED);
        }
    }

    private void setupEvents() {
        ivBack.setOnClickListener(v -> finish());

        btnChonAnh.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            startActivityForResult(intent, PICK_IMAGE_REQUEST);
        });

        btnSubmit.setOnClickListener(v -> saveCategory());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            // Cấp quyền truy cập lâu dài cho URI
            getContentResolver().takePersistableUriPermission(imageUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            
            ivPreview.setImageURI(imageUri);
            ivPreview.setVisibility(View.VISIBLE);
            layoutUpload.setVisibility(View.GONE);
        }
    }

    private void saveCategory() {
        String ten = etTenDanhMuc.getText().toString().trim();
        String moTa = etMoTa.getText().toString().trim();

        if (ten.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên danh mục", Toast.LENGTH_SHORT).show();
            return;
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("ten", ten);
        values.put("moTa", moTa);
        values.put("bieuTuong", selectedIcon);
        values.put("hinhAnh", imageUri != null ? imageUri.toString() : "");
        values.put("hienThi", swVisible.isChecked() ? 1 : 0);

        long result = db.insert("DanhMuc", null, values);
        if (result != -1) {
            Toast.makeText(this, "Thêm danh mục thành công!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Có lỗi xảy ra, vui lòng thử lại", Toast.LENGTH_SHORT).show();
        }
    }
}
