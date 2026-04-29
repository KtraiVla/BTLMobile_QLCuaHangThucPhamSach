package com.example.cuahangthucphamsach;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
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
import androidx.appcompat.widget.SwitchCompat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class admin_capnhat_sanpham extends AppCompatActivity {

    private ImageView ivBack, ivProductMain, ivSmallProdImg;
    private EditText etProductName, etProductPrice, etProductStock, etProductDesc;
    private EditText etProductMaLo, etProductNgayNhap, etProductHSD;
    private Spinner spinnerCategory, spinnerUnit, spinnerNhaCungCap;
    private SwitchCompat swVisible;
    private DatabaseHelper dbHelper;
    private int productId = -1;
    private SanPhamModel currentProduct;
    private static final int PICK_IMAGE_REQUEST = 2;
    private Uri newImageUri;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_capnhat_sanpham);

        dbHelper = new DatabaseHelper(this);
        productId = getIntent().getIntExtra("PRODUCT_ID", -1);

        anhXaView();
        loadDataToSpinners();
        
        if (productId != -1) {
            loadProductDetails();
        }

        setupEvents();
    }

    private void anhXaView() {
        ivBack = findViewById(R.id.ivBack);
        ivProductMain = findViewById(R.id.ivProductMain);
        ivSmallProdImg = findViewById(R.id.ivSmallProdImg);
        
        etProductName = findViewById(R.id.etProductName);
        etProductPrice = findViewById(R.id.etProductPrice);
        etProductStock = findViewById(R.id.etProductStock);
        etProductDesc = findViewById(R.id.etProductDesc);
        etProductMaLo = findViewById(R.id.etProductMaLo);
        etProductNgayNhap = findViewById(R.id.etProductNgayNhap);
        etProductHSD = findViewById(R.id.etProductHSD);
        
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerUnit = findViewById(R.id.spinnerUnit);
        spinnerNhaCungCap = findViewById(R.id.spinnerNhaCungCap);
        
        swVisible = findViewById(R.id.swVisible);
    }

    private void loadDataToSpinners() {
        // Load Categories
        List<DanhMucModel> categories = dbHelper.getAllDanhMuc();
        List<String> categoryNames = new ArrayList<>();
        for (DanhMucModel dm : categories) {
            categoryNames.add(dm.getTen());
        }
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, categoryNames);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        // Load Units
        List<String> units = dbHelper.getUniqueUnits();
        ArrayAdapter<String> unitAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, units);
        unitAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerUnit.setAdapter(unitAdapter);

        // Load Suppliers
        List<String> suppliers = getSuppliersList();
        ArrayAdapter<String> supplierAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, suppliers);
        supplierAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerNhaCungCap.setAdapter(supplierAdapter);
    }

    private List<String> getSuppliersList() {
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
        suppliers.add("Công ty Thực phẩm Sạch");
        suppliers.add("Nông sản Việt");
        suppliers.add("Đặc sản Vùng Miền");
        suppliers.add("Vườn Rau Sạch Hà Nội");
        return suppliers;
    }

    private void loadProductDetails() {
        currentProduct = dbHelper.getSanPhamById(productId);
        if (currentProduct != null) {
            etProductName.setText(currentProduct.getTen());
            etProductPrice.setText(String.valueOf((long)currentProduct.getGiaBan()));
            etProductStock.setText(String.valueOf(currentProduct.getTonKho()));
            etProductDesc.setText(currentProduct.getMoTa());
            etProductMaLo.setText(currentProduct.getMaLo());
            etProductNgayNhap.setText(currentProduct.getNgayNhap());
            etProductHSD.setText(currentProduct.getHanSuDung());
            swVisible.setChecked(currentProduct.getHienThi() == 1);

            // Set Category
            ArrayAdapter adapterCat = (ArrayAdapter) spinnerCategory.getAdapter();
            for (int i = 0; i < adapterCat.getCount(); i++) {
                if (adapterCat.getItem(i).toString().equals(currentProduct.getTenDanhMuc())) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }

            // Set Unit
            ArrayAdapter adapterUnit = (ArrayAdapter) spinnerUnit.getAdapter();
            for (int i = 0; i < adapterUnit.getCount(); i++) {
                if (adapterUnit.getItem(i).toString().equalsIgnoreCase(currentProduct.getDonVi())) {
                    spinnerUnit.setSelection(i);
                    break;
                }
            }

            // Set Supplier
            ArrayAdapter adapterSup = (ArrayAdapter) spinnerNhaCungCap.getAdapter();
            String currentSupplier = currentProduct.getNhaCungCap();
            for (int i = 0; i < adapterSup.getCount(); i++) {
                if (adapterSup.getItem(i).toString().equalsIgnoreCase(currentSupplier)) {
                    spinnerNhaCungCap.setSelection(i);
                    break;
                }
            }

            String hinhAnh = currentProduct.getHinhAnh();
            if (hinhAnh != null && hinhAnh.startsWith("content://")) {
                try {
                    Uri uri = Uri.parse(hinhAnh);
                    ivProductMain.setImageURI(uri);
                    ivSmallProdImg.setImageURI(uri);
                } catch (Exception e) {
                    ivProductMain.setImageResource(R.drawable.raucuqua);
                    ivSmallProdImg.setImageResource(R.drawable.raucuqua);
                }
            } else {
                int resId = getResources().getIdentifier(hinhAnh, "drawable", getPackageName());
                if (resId != 0) {
                    ivProductMain.setImageResource(resId);
                    ivSmallProdImg.setImageResource(resId);
                }
            }
        }
    }

    private void showDatePicker(EditText editText) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year1, month1, dayOfMonth) -> {
            String date = String.format(Locale.getDefault(), "%02d-%02d-%d", dayOfMonth, month1 + 1, year1);
            editText.setText(date);
        }, year, month, day);
        datePickerDialog.show();
    }

    private void setupEvents() {
        ivBack.setOnClickListener(v -> finish());

        findViewById(R.id.btnChangeImg).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            startActivityForResult(intent, PICK_IMAGE_REQUEST);
        });

        etProductNgayNhap.setOnClickListener(v -> showDatePicker(etProductNgayNhap));
        etProductHSD.setOnClickListener(v -> showDatePicker(etProductHSD));

        findViewById(R.id.btnSave).setOnClickListener(v -> updateProduct());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            newImageUri = data.getData();
            getContentResolver().takePersistableUriPermission(newImageUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            ivProductMain.setImageURI(newImageUri);
            ivSmallProdImg.setImageURI(newImageUri);
        }
    }

    private void updateProduct() {
        String name = etProductName.getText().toString().trim();
        String priceStr = etProductPrice.getText().toString().trim();
        String stockStr = etProductStock.getText().toString().trim();
        String desc = etProductDesc.getText().toString().trim();
        String maLo = etProductMaLo.getText().toString().trim();
        String ngayNhap = etProductNgayNhap.getText().toString().trim();
        String hsd = etProductHSD.getText().toString().trim();

        if (name.isEmpty() || priceStr.isEmpty() || stockStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        int categoryId = 1;
        String selectedCat = spinnerCategory.getSelectedItem().toString();
        for(DanhMucModel dm : dbHelper.getAllDanhMuc()) {
            if(dm.getTen().equals(selectedCat)) {
                categoryId = dm.getId();
                break;
            }
        }

        ContentValues values = new ContentValues();
        values.put("ten", name);
        values.put("moTa", desc);
        values.put("idDanhMuc", categoryId);
        values.put("donVi", spinnerUnit.getSelectedItem().toString());
        values.put("nhaCungCap", spinnerNhaCungCap.getSelectedItem().toString());
        values.put("giaBan", Double.parseDouble(priceStr));
        values.put("tonKho", Integer.parseInt(stockStr));
        values.put("maLo", maLo);
        values.put("ngayNhap", ngayNhap);
        values.put("hanSuDung", hsd);
        values.put("hienThi", swVisible.isChecked() ? 1 : 0);
        
        if (newImageUri != null) {
            values.put("hinhAnh", newImageUri.toString());
        }

        if (dbHelper.updateSanPham(productId, values)) {
            Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
        }
    }
}
