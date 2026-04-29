package com.example.cuahangthucphamsach;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class admin_quanly_nguoidung extends AppCompatActivity {

    private ImageView btnBack;
    private EditText edtSearchUser;
    private RecyclerView rvUserList;
    private LinearLayout layoutEmptyUser;
    private DatabaseHelper dbHelper;
    private AdminUserAdapter adapter;
    private List<TaiKhoanModel> fullUserList;
    private List<TaiKhoanModel> filteredList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_quanly_nguoidung);

        dbHelper = new DatabaseHelper(this);
        anhXaView();
        loadData();

        btnBack.setOnClickListener(v -> finish());

        edtSearchUser.addTextChangedListener(new TextWatcher() {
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

    private void anhXaView() {
        btnBack = findViewById(R.id.btnBack);
        edtSearchUser = findViewById(R.id.edtSearchUser);
        rvUserList = findViewById(R.id.rvUserList);
        layoutEmptyUser = findViewById(R.id.layoutEmptyUser);
    }

    private void loadData() {
        fullUserList = dbHelper.getAllUsers();
        if (fullUserList == null) {
            fullUserList = new ArrayList<>();
        }
        
        filteredList = new ArrayList<>(fullUserList);
        adapter = new AdminUserAdapter(this, filteredList);
        rvUserList.setLayoutManager(new LinearLayoutManager(this));
        rvUserList.setAdapter(adapter);
        
        checkEmpty();
    }

    private void checkEmpty() {
        if (filteredList == null || filteredList.isEmpty()) {
            layoutEmptyUser.setVisibility(View.VISIBLE);
            rvUserList.setVisibility(View.GONE);
        } else {
            layoutEmptyUser.setVisibility(View.GONE);
            rvUserList.setVisibility(View.VISIBLE);
        }
    }

    private void filter(String text) {
        if (filteredList == null || fullUserList == null || adapter == null) return;
        
        filteredList.clear();
        String query = text.toLowerCase().trim();
        
        if (query.isEmpty()) {
            filteredList.addAll(fullUserList);
        } else {
            for (TaiKhoanModel user : fullUserList) {
                String name = user.getHoTen() != null ? user.getHoTen().toLowerCase() : "";
                String phone = user.getSoDienThoai() != null ? user.getSoDienThoai() : "";
                
                if (name.contains(query) || phone.contains(query)) {
                    filteredList.add(user);
                }
            }
        }
        adapter.notifyDataSetChanged();
        checkEmpty();
    }
}
