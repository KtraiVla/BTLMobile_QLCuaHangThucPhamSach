package com.example.cuahangthucphamsach;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class admin_them_sanpham extends AppCompatActivity {

    private ImageView ivBack, ivPreviewImg;
    private CardView btnUploadImg;
    private Spinner spinnerCategory, spinnerUnit, spinnerNhaCungCap;
    private EditText etProductName, etProductDesc, etProductPrice, etProductStock;
    private EditText etMaLo, etVungCanhTac, etNgayNhap, etHanSuDung;
    private DatabaseHelper dbHelper;
    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri imageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_them_sanpham);

        dbHelper = new DatabaseHelper(this);
        anhXaView();
        loadDataToSpinners();
        setupEvents();
        setCurrentDate();
    }

    private void anhXaView() {
        ivBack = findViewById(R.id.ivBack);
        ivPreviewImg = findViewById(R.id.ivPreviewImg);
        btnUploadImg = findViewById(R.id.btnUploadImg);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerUnit = findViewById(R.id.spinnerUnit);
        spinnerNhaCungCap = findViewById(R.id.spinnerNhaCungCap);
        etProductName = findViewById(R.id.etProductName);
        etProductDesc = findViewById(R.id.etProductDesc);
        etProductPrice = findViewById(R.id.etProductPrice);
        etProductStock = findViewById(R.id.etProductStock);
        etMaLo = findViewById(R.id.etMaLo);
        etVungCanhTac = findViewById(R.id.etVungCanhTac);
        etNgayNhap = findViewById(R.id.etNgayNhap);
        etHanSuDung = findViewById(R.id.etHanSuDung);
    }

    private void setCurrentDate() {
        Calendar c = Calendar.getInstance();
        etNgayNhap.setText(String.format(Locale.getDefault(), "%02d-%02d-%d", c.get(Calendar.DAY_OF_MONTH), c.get(Calendar.MONTH) + 1, c.get(Calendar.YEAR)));
    }

    private void loadDataToSpinners() {
        // Load Categories
        List<DanhMucModel> categories = dbHelper.getAllDanhMuc();
        List<String> categoryNames = new ArrayList<>();
        for (DanhMucModel dm : categories) categoryNames.add(dm.getTen());
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categoryNames);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        // Load Units
        List<String> units = dbHelper.getUniqueUnits();
        ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, units);
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerUnit.setAdapter(unitAdapter);

        // Load Suppliers (Nhà cung cấp)
        List<String> suppliers = new ArrayList<>();
        suppliers.add("Nông trại Xanh");
        suppliers.add("Vườn Organic Đà Lạt");
        suppliers.add("Hải sản Miền Trung");
        suppliers.add("Thịt sạch CP");
        suppliers.add("Trái cây Miền Tây");
        suppliers.add("Hợp tác xã Nông nghiệp");
        suppliers.add("Nhập khẩu Global");
        suppliers.add("Gia vị Việt");
        suppliers.add("Trang trại Ba Vì");
        suppliers.add("Hải sản Phan Thiết");
        
        ArrayAdapter<String> supplierAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, suppliers);
        supplierAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerNhaCungCap.setAdapter(supplierAdapter);
    }

    private void showDatePicker(final EditText editText) {
        Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year1, month1, dayOfMonth) -> {
            String date = String.format(Locale.getDefault(), "%02d-%02d-%d", dayOfMonth, month1 + 1, year1);
            editText.setText(date);
        }, year, month, day);
        datePickerDialog.show();
    }

    private void setupEvents() {
        ivBack.setOnClickListener(v -> finish());
        
        etNgayNhap.setOnClickListener(v -> showDatePicker(etNgayNhap));
        etHanSuDung.setOnClickListener(v -> showDatePicker(etHanSuDung));

        btnUploadImg.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            startActivityForResult(intent, PICK_IMAGE_REQUEST);
        });
        
        findViewById(R.id.btnSave).setOnClickListener(v -> saveProduct());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            getContentResolver().takePersistableUriPermission(imageUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            ivPreviewImg.setImageURI(imageUri);
        }
    }

    private void saveProduct() {
        String name = etProductName.getText().toString().trim();
        String priceStr = etProductPrice.getText().toString().trim();
        String stockStr = etProductStock.getText().toString().trim();
        
        if (name.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập thông tin bắt buộc", Toast.LENGTH_SHORT).show();
            return;
        }

        int categoryId = 1;
        String selectedCat = spinnerCategory.getSelectedItem().toString();
        for(DanhMucModel dm : dbHelper.getAllDanhMuc()) {
            if(dm.getTen().equals(selectedCat)) { categoryId = dm.getId(); break; }
        }

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put("ten", name);
        v.put("moTa", etProductDesc.getText().toString());
        v.put("idDanhMuc", categoryId);
        v.put("donVi", spinnerUnit.getSelectedItem().toString());
        v.put("giaBan", Double.parseDouble(priceStr));
        v.put("tonKho", Integer.parseInt(stockStr));
        v.put("hinhAnh", imageUri != null ? imageUri.toString() : "raucuqua");
        v.put("maLo", etMaLo.getText().toString());
        v.put("nhaCungCap", spinnerNhaCungCap.getSelectedItem().toString());
        v.put("vungCanhTac", etVungCanhTac.getText().toString());
        v.put("ngayNhap", etNgayNhap.getText().toString());
        v.put("hanSuDung", etHanSuDung.getText().toString());
        v.put("hienThi", 1);

        if (db.insert("SanPham", null, v) != -1) {
            Toast.makeText(this, "Thêm thành công", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
