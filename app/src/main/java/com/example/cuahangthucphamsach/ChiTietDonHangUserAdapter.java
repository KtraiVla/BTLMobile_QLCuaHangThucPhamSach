package com.example.cuahangthucphamsach;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.DecimalFormat;
import java.util.List;

public class ChiTietDonHangUserAdapter extends RecyclerView.Adapter<ChiTietDonHangUserAdapter.ViewHolder> {
    private Context context;
    private List<ChiTietDonHangModel_User> list;

    public ChiTietDonHangUserAdapter(Context context, List<ChiTietDonHangModel_User> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_chi_tiet_don_hang, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChiTietDonHangModel_User item = list.get(position);
        holder.txtName.setText(item.getTenSanPham());
        holder.txtQty.setText("Số lượng: x" + item.getSoLuong());
        
        DecimalFormat df = new DecimalFormat("###,###đ");
        holder.txtPrice.setText(df.format(item.getGia()));

        String path = item.getHinhAnh();
        if (path != null && path.startsWith("content://")) {
            try {
                holder.img.setImageURI(Uri.parse(path));
            } catch (Exception e) {
                holder.img.setImageResource(R.drawable.raucuqua);
            }
        } else if (path != null && !path.isEmpty()) {
            int resID = context.getResources().getIdentifier(path, "drawable", context.getPackageName());
            holder.img.setImageResource(resID != 0 ? resID : R.drawable.raucuqua);
        } else {
            holder.img.setImageResource(R.drawable.raucuqua);
        }
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView img;
        TextView txtName, txtQty, txtPrice;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            img = itemView.findViewById(R.id.imgProduct);
            txtName = itemView.findViewById(R.id.txtProductName);
            txtQty = itemView.findViewById(R.id.txtQuantity);
            txtPrice = itemView.findViewById(R.id.txtProductPrice);
        }
    }
}
