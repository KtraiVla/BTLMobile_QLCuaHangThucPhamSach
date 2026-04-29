package com.example.cuahangthucphamsach;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Paint;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.DecimalFormat;
import java.util.List;

public class SanPhamAdapter extends RecyclerView.Adapter<SanPhamAdapter.ViewHolder> {
    private Context context;
    private List<SanPhamModel> list;
    private boolean isFlashSaleAdapter = false;
    private DatabaseHelper dbHelper;
    private OnAddToCartListener callback;

    public interface OnAddToCartListener {
        void onAdded();
    }

    public SanPhamAdapter(Context context, List<SanPhamModel> list, OnAddToCartListener callback) {
        this.context = context;
        this.list = list;
        this.callback = callback;
        this.dbHelper = new DatabaseHelper(context);
    }

    public SanPhamAdapter(Context context, List<SanPhamModel> list, boolean isFlashSaleAdapter, OnAddToCartListener callback) {
        this.context = context;
        this.list = list;
        this.isFlashSaleAdapter = isFlashSaleAdapter;
        this.callback = callback;
        this.dbHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_sanpham, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        SanPhamModel sp = list.get(position);
        h.name.setText(sp.getTen());
        h.cate.setText(sp.getTenDanhMuc() != null ? sp.getTenDanhMuc().toUpperCase() : "SẢN PHẨM");

        DecimalFormat df = new DecimalFormat("###,###đ");
        h.price.setText(df.format(sp.getGiaBan()));

        if (isFlashSaleAdapter && sp.getIsFlashSale() == 1) {
            h.layoutFlashSale.setVisibility(View.VISIBLE);
            h.txtOldPrice.setVisibility(View.VISIBLE);
            h.txtDiscount.setVisibility(View.VISIBLE);
            h.txtOldPrice.setText(df.format(sp.getGiaCu()));
            h.txtOldPrice.setPaintFlags(h.txtOldPrice.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);

            if (sp.getGiaCu() > 0) {
                int discount = (int) ((1 - (sp.getGiaBan() / sp.getGiaCu())) * 100);
                h.txtDiscount.setText("-" + discount + "%");
            }

            int total = sp.getTonKho() + sp.getDaBan();
            if (total > 0) {
                int percent = (sp.getDaBan() * 100) / total;
                h.txtSoldStatus.setText("Đã bán " + percent + "%");
                h.itemView.post(() -> {
                    ViewGroup.LayoutParams params = h.progressSold.getLayoutParams();
                    int fullWidth = ((View) h.progressSold.getParent()).getWidth();
                    params.width = (fullWidth * percent) / 100;
                    h.progressSold.setLayoutParams(params);
                });
            }
        } else {
            h.layoutFlashSale.setVisibility(View.GONE);
            h.txtOldPrice.setVisibility(View.GONE);
            h.txtDiscount.setVisibility(View.GONE);
        }

        // Logic load ảnh: Ưu tiên URI từ Gallery, sau đó đến Drawable mặc định
        String imagePath = sp.getHinhAnh();
        if (imagePath != null && imagePath.startsWith("content://")) {
            try {
                h.img.setImageURI(Uri.parse(imagePath));
            } catch (Exception e) {
                h.img.setImageResource(R.drawable.raucuqua);
            }
        } else {
            int resID = context.getResources().getIdentifier(imagePath, "drawable", context.getPackageName());
            h.img.setImageResource(resID != 0 ? resID : R.drawable.raucuqua);
        }

        h.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, chitietsanpham.class);
            intent.putExtra("sanpham", sp);
            context.startActivity(intent);
        });

        h.btnAddToCart.setOnClickListener(v -> {
            if (sp.getTonKho() <= 0) {
                Toast.makeText(context, "Sản phẩm đã hết hàng", Toast.LENGTH_SHORT).show();
                return;
            }
            SharedPreferences sharedPref = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE);
            int userId = sharedPref.getInt("userId", 1);
            dbHelper.addProductToCart(userId, sp.getId(), 1);
            Toast.makeText(context, "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
            if (callback != null) callback.onAdded();
        });
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView img, btnAddToCart;
        TextView name, cate, price, txtOldPrice, txtDiscount, txtSoldStatus;
        LinearLayout layoutFlashSale;
        View progressSold;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgProduct);
            name = itemView.findViewById(R.id.txtProductName);
            cate = itemView.findViewById(R.id.txtCategory);
            price = itemView.findViewById(R.id.txtPrice);
            txtOldPrice = itemView.findViewById(R.id.txtOldPrice);
            txtDiscount = itemView.findViewById(R.id.txtDiscount);
            txtSoldStatus = itemView.findViewById(R.id.txtSoldStatus);
            layoutFlashSale = itemView.findViewById(R.id.layoutFlashSale);
            progressSold = itemView.findViewById(R.id.progressSold);
            btnAddToCart = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}
