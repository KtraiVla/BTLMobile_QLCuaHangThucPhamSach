package com.example.cuahangthucphamsach;

import android.content.Context;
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

public class GioHangAdapter extends RecyclerView.Adapter<GioHangAdapter.ViewHolder> {
    private Context context;
    private List<GioHangModel> list;
    private OnQuantityChangeListener callback;

    public interface OnQuantityChangeListener {
        void onChange();
    }

    public GioHangAdapter(Context context, List<GioHangModel> list, OnQuantityChangeListener callback) {
        this.context = context;
        this.list = list;
        this.callback = callback;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_giohang, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GioHangModel item = list.get(position);
        holder.name.setText(item.getTenSanPham());
        holder.unit.setText(item.getDonVi());
        holder.quantity.setText(String.valueOf(item.getSoLuong()));

        DecimalFormat df = new DecimalFormat("###,###đ");
        holder.price.setText(df.format(item.getGiaBan()));

        // Logic load ảnh đồng bộ: Kiểm tra URI (Gallery) hoặc Resource (Drawable)
        String imagePath = item.getHinhAnh();
        if (imagePath != null && imagePath.startsWith("content://")) {
            try {
                holder.img.setImageURI(Uri.parse(imagePath));
            } catch (Exception e) {
                holder.img.setImageResource(R.drawable.raucuqua);
            }
        } else if (imagePath != null && !imagePath.isEmpty()) {
            int resID = context.getResources().getIdentifier(imagePath, "drawable", context.getPackageName());
            holder.img.setImageResource(resID != 0 ? resID : R.drawable.raucuqua);
        } else {
            holder.img.setImageResource(R.drawable.raucuqua);
        }

        DatabaseHelper db = new DatabaseHelper(context);

        holder.btnPlus.setOnClickListener(v -> {
            int currentPos = holder.getAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;
            
            if (item.getSoLuong() < item.getTonKho()) {
                int newQty = item.getSoLuong() + 1;
                item.setSoLuong(newQty);
                db.updateCartQuantity(item.getId(), newQty);
                notifyItemChanged(currentPos);
                if (callback != null) callback.onChange();
            } else {
                Toast.makeText(context, "Số lượng trong kho chỉ còn " + item.getTonKho(), Toast.LENGTH_SHORT).show();
            }
        });

        holder.btnMinus.setOnClickListener(v -> {
            int currentPos = holder.getAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;
            
            int newQty = item.getSoLuong() - 1;
            if (newQty > 0) {
                item.setSoLuong(newQty);
                db.updateCartQuantity(item.getId(), newQty);
                notifyItemChanged(currentPos);
            } else {
                db.updateCartQuantity(item.getId(), 0);
                list.remove(currentPos);
                notifyItemRemoved(currentPos);
                notifyItemRangeChanged(currentPos, list.size());
            }
            if (callback != null) callback.onChange();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView img, btnMinus, btnPlus;
        TextView name, unit, price, quantity;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgProduct);
            name = itemView.findViewById(R.id.txtProductName);
            unit = itemView.findViewById(R.id.txtUnit);
            price = itemView.findViewById(R.id.txtPrice);
            quantity = itemView.findViewById(R.id.txtQuantity);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnPlus = itemView.findViewById(R.id.btnPlus);
        }
    }
}
