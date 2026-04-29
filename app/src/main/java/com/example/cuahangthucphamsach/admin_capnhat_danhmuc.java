package com.example.cuahangthucphamsach;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

public class admin_capnhat_danhmuc extends AppCompatActivity {

    private EditText edtTenDM, edtMoTaDM, edtBieuTuongDM;
    private ImageView imgAnhDM, ivBack;
    private SwitchCompat swStatus;
    private LinearLayout btnDelete;
    private android.widget.Button btnSave, btnCancel;
    private DatabaseHelper dbHelper;
    private int categoryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_capnhat_danhmuc);

        dbHelper = new DatabaseHelper(this);
        categoryId = getIntent().getIntExtra("CATEGORY_ID", -1);

        if (categoryId == -1) {
            Toast.makeText(this, "Không tìm thấy danh mục", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        loadCategoryData();
        setupEvents();
    }

    private void initViews() {
        edtTenDM = findViewById(R.id.edtTenDM);
        edtMoTaDM = findViewById(R.id.edtMoTaDM);
        edtBieuTuongDM = findViewById(R.id.edtBieuTuongDM);
        imgAnhDM = findViewById(R.id.imgAnhDM);
        ivBack = findViewById(R.id.ivBack);
        swStatus = findViewById(R.id.swStatus);
        btnDelete = findViewById(R.id.btnDelete);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);
    }

    private void loadCategoryData() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        android.database.Cursor cursor = db.rawQuery("SELECT * FROM DanhMuc WHERE id = ?", new String[]{String.valueOf(categoryId)});
        if (cursor.moveToFirst()) {
            edtTenDM.setText(cursor.getString(1));
            edtMoTaDM.setText(cursor.getString(2));
            edtBieuTuongDM.setText(cursor.getString(3));
            swStatus.setChecked(cursor.getInt(5) == 1);

            String imgName = cursor.getString(4);
            if (imgName != null && !imgName.isEmpty()) {
                int resId = getResources().getIdentifier(imgName, "drawable", getPackageName());
                if (resId != 0) imgAnhDM.setImageResource(resId);
                else imgAnhDM.setImageResource(R.drawable.raucuqua); // Fallback image
            } else {
                imgAnhDM.setImageResource(R.drawable.raucuqua); // Default image if name is null
            }
        }
        cursor.close();
    }

    private void setupEvents() {
        ivBack.setOnClickListener(v -> finish());
        btnCancel.setOnClickListener(v -> finish());

        btnSave.setOnClickListener(v -> {
            String ten = edtTenDM.getText().toString().trim();
            String moTa = edtMoTaDM.getText().toString().trim();
            String bieuTuong = edtBieuTuongDM.getText().toString().trim();
            int hienThi = swStatus.isChecked() ? 1 : 0;

            if (ten.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tên danh mục", Toast.LENGTH_SHORT).show();
                return;
            }

            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("ten", ten);
            values.put("moTa", moTa);
            values.put("bieuTuong", bieuTuong);
            values.put("hienThi", hienThi);

            int result = db.update("DanhMuc", values, "id = ?", new String[]{String.valueOf(categoryId)});
            if (result > 0) {
                Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
            }
        });

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Xóa danh mục")
                    .setMessage("Bạn có chắc chắn muốn xóa danh mục này? Điều này có thể ảnh hưởng đến sản phẩm thuộc danh mục.")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        db.delete("DanhMuc", "id = ?", new String[]{String.valueOf(categoryId)});
                        Toast.makeText(this, "Đã xóa danh mục", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }
}
