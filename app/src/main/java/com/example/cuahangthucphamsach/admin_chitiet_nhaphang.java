package com.example.cuahangthucphamsach;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Locale;

public class admin_chitiet_nhaphang extends AppCompatActivity {

    private NhapHangModel nhapHang;
    private DatabaseHelper dbHelper;
    private RecyclerView rvSanPham;
    private ChiTietNhapAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_chitiet_nhaphang);

        nhapHang = (NhapHangModel) getIntent().getSerializableExtra("nhaphang");
        dbHelper = new DatabaseHelper(this);

        initViews();
        displayInfo();
        loadItems();
    }

    private void initViews() {
        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        rvSanPham = findViewById(R.id.rvSanPham);
        rvSanPham.setLayoutManager(new LinearLayoutManager(this));
    }

    private void displayInfo() {
        if (nhapHang == null) return;
        
        ((TextView) findViewById(R.id.tvMaDon)).setText("#NH" + nhapHang.getId());
        ((TextView) findViewById(R.id.tvNgayNhap)).setText("Ngày nhập: " + nhapHang.getNgayNhap());
        ((TextView) findViewById(R.id.tvNhaCungCap)).setText("Nhà cung cấp: " + nhapHang.getNhaCungCap());
        ((TextView) findViewById(R.id.tvTrangThai)).setText("Trạng thái: " + nhapHang.getTrangThai());
        ((TextView) findViewById(R.id.tvTongTien)).setText(String.format(Locale.getDefault(), "%,.0f đ", nhapHang.getTongTien()));
    }

    private void loadItems() {
        if (nhapHang == null) return;
        List<ChiTietNhapHangModel> list = dbHelper.getChiTietNhapHang(nhapHang.getId());
        adapter = new ChiTietNhapAdapter(list);
        rvSanPham.setAdapter(adapter);
    }

    private static class ChiTietNhapAdapter extends RecyclerView.Adapter<ChiTietNhapAdapter.ViewHolder> {
        private List<ChiTietNhapHangModel> items;

        public ChiTietNhapAdapter(List<ChiTietNhapHangModel> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_nhaphang_chitiet, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            ChiTietNhapHangModel item = items.get(position);
            holder.tvTen.setText(item.getTenSanPham());
            holder.tvGia.setText(String.format(Locale.getDefault(), "Giá: %,.0f đ / %s", item.getGiaNhap(), item.getDonVi()));
            holder.tvSoLuong.setText("x" + item.getSoLuong());

            int imageRes = holder.itemView.getContext().getResources().getIdentifier(
                    item.getHinhAnh(), "drawable", holder.itemView.getContext().getPackageName());
            if (imageRes != 0) {
                holder.ivSP.setImageResource(imageRes);
            } else {
                holder.ivSP.setImageResource(R.drawable.dautay); // Placeholder
            }
        }

        @Override
        public int getItemCount() { return items.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ImageView ivSP;
            TextView tvTen, tvGia, tvSoLuong;
            ViewHolder(View v) {
                super(v);
                ivSP = v.findViewById(R.id.ivSanPham);
                tvTen = v.findViewById(R.id.tvTenSP);
                tvGia = v.findViewById(R.id.tvGiaNhap);
                tvSoLuong = v.findViewById(R.id.tvSoLuong);
            }
        }
    }
}
