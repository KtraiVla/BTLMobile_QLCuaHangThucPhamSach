package com.example.cuahangthucphamsach;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.DecimalFormat;
import java.util.List;

public class GoiYAdapter extends RecyclerView.Adapter<GoiYAdapter.ViewHolder> {
    private Context context;
    private List<SanPhamModel> list;
    private OnAddToCartListener callback;

    public interface OnAddToCartListener {
        void onAdded();
    }

    public GoiYAdapter(Context context, List<SanPhamModel> list, OnAddToCartListener callback) {
        this.context = context;
        this.list = list;
        this.callback = callback;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_goiy, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SanPhamModel sp = list.get(position);
        holder.txtName.setText(sp.getTen());
        holder.txtCate.setText(sp.getTenDanhMuc() != null ? sp.getTenDanhMuc().toUpperCase() : "SẢN PHẨM");
        
        DecimalFormat df = new DecimalFormat("###,###đ");
        holder.txtPrice.setText(df.format(sp.getGiaBan()) + " / " + sp.getDonVi());

        // Cập nhật logic load ảnh giống SanPhamAdapter
        String imagePath = sp.getHinhAnh();
        if (imagePath != null && imagePath.startsWith("content://")) {
            try {
                holder.img.setImageURI(Uri.parse(imagePath));
            } catch (Exception e) {
                holder.img.setImageResource(R.drawable.raucuqua);
            }
        } else {
            int resID = context.getResources().getIdentifier(imagePath, "drawable", context.getPackageName());
            holder.img.setImageResource(resID != 0 ? resID : R.drawable.raucuqua);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, chitietsanpham.class);
            intent.putExtra("sanpham", sp);
            context.startActivity(intent);
        });

        DatabaseHelper dbHelper = new DatabaseHelper(context);
        holder.btnAddToCart.setOnClickListener(v -> {
            if (sp.getTonKho() <= 0) {
                Toast.makeText(context, "Sản phẩm đã hết hàng", Toast.LENGTH_SHORT).show();
                return;
            }
            SharedPreferences sharedPref = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
            int userId = sharedPref.getInt("userId", 1);
            dbHelper.addProductToCart(userId, sp.getId(), 1);
            Toast.makeText(context, "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
            if (callback != null) {
                callback.onAdded();
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView img, btnAddToCart;
        TextView txtName, txtCate, txtPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgGoiY);
            txtName = itemView.findViewById(R.id.txtNameGoiY);
            txtCate = itemView.findViewById(R.id.txtCateGoiY);
            txtPrice = itemView.findViewById(R.id.txtPriceGoiY);
            btnAddToCart = itemView.findViewById(R.id.btnAddToCartGoiY);
        }
    }
}
