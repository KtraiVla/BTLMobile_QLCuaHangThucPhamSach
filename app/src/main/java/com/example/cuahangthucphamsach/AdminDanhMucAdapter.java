package com.example.cuahangthucphamsach;

import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AdminDanhMucAdapter extends RecyclerView.Adapter<AdminDanhMucAdapter.ViewHolder> {

    private Context context;
    private List<DanhMucModel> list;
    private DatabaseHelper dbHelper;
    private OnCategoryChangeListener listener;
    private String[] colors = {"#E8F5E9", "#FFF3E0", "#FFEBEE", "#F3E5F5", "#FFFDE7", "#E0F2F1", "#EFEBE9", "#F1F8E9"};

    public interface OnCategoryChangeListener {
        void onChanged();
    }

    public AdminDanhMucAdapter(Context context, List<DanhMucModel> list, DatabaseHelper dbHelper, OnCategoryChangeListener listener) {
        this.context = context;
        this.list = list;
        this.dbHelper = dbHelper;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_danhmuc, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DanhMucModel dm = list.get(position);
        holder.txtTen.setText(dm.getTen());
        
        // Load icon hoặc hình ảnh tùy chỉnh
        if (dm.getHinhAnh() != null && !dm.getHinhAnh().isEmpty()) {
            try {
                Uri uri = Uri.parse(dm.getHinhAnh());
                holder.imgIcon.setImageURI(uri);
                // Với ảnh từ gallery, thường không cần tint màu xanh lá
                holder.imgIcon.setImageTintList(null); 
            } catch (Exception e) {
                loadDefaultIcon(holder, dm);
            }
        } else {
            loadDefaultIcon(holder, dm);
        }

        // Color style
        int colorIndex = position % colors.length;
        holder.cvIcon.setCardBackgroundColor(Color.parseColor(colors[colorIndex]));

        // Hiển thị/Ẩn (Tránh trigger listener khi bind)
        holder.swHienThi.setOnCheckedChangeListener(null);
        holder.swHienThi.setChecked(dm.getHienThi() == 1);
        holder.swHienThi.setOnCheckedChangeListener((buttonView, isChecked) -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put("hienThi", isChecked ? 1 : 0);
            db.update("DanhMuc", values, "id = ?", new String[]{String.valueOf(dm.getId())});
        });

        // Số lượng sản phẩm
        List<SanPhamModel> products = dbHelper.getSanPhamByDanhMuc(dm.getId());
        holder.txtSoSanPham.setText(products.size() + " sản phẩm");

        // Sự kiện Sửa
        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, admin_capnhat_danhmuc.class);
            intent.putExtra("CATEGORY_ID", dm.getId());
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        });

        // Sự kiện Xóa
        holder.btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Xóa danh mục")
                    .setMessage("Bạn có chắc chắn muốn xóa '" + dm.getTen() + "'?")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        db.delete("DanhMuc", "id = ?", new String[]{String.valueOf(dm.getId())});
                        Toast.makeText(context, "Đã xóa danh mục", Toast.LENGTH_SHORT).show();
                        if (listener != null) listener.onChanged();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }

    private void loadDefaultIcon(ViewHolder holder, DanhMucModel dm) {
        int resID = context.getResources().getIdentifier(dm.getBieuTuong(), "drawable", context.getPackageName());
        if (resID != 0) {
            holder.imgIcon.setImageResource(resID);
        } else {
            holder.imgIcon.setImageResource(R.drawable.ic_leaf);
        }
        // Khôi phục tint cho icon hệ thống
        holder.imgIcon.setColorFilter(Color.parseColor("#2E7D32"));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public void updateList(List<DanhMucModel> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgIcon, btnEdit, btnDelete;
        TextView txtTen, txtSoSanPham;
        SwitchCompat swHienThi;
        CardView cvIcon;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgIcon = itemView.findViewById(R.id.imgIcon);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            txtTen = itemView.findViewById(R.id.txtTen);
            txtSoSanPham = itemView.findViewById(R.id.txtSoSanPham);
            swHienThi = itemView.findViewById(R.id.swHienThi);
            cvIcon = itemView.findViewById(R.id.cvIcon);
        }
    }
}