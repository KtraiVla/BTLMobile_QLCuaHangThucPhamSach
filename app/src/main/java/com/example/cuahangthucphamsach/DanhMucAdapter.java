package com.example.cuahangthucphamsach;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class DanhMucAdapter extends RecyclerView.Adapter<DanhMucAdapter.ViewHolder> {

    private Context context;
    private List<DanhMucModel> list;
    // Danh sách màu sắc đậm hơn và rực rỡ hơn theo yêu cầu
    private String[] colors = {
        "#C8E6C9", // Rau củ - Xanh lá đậm hơn
        "#FFE0B2", // Trái cây - Cam đậm hơn
        "#FFCDD2", // Thịt - Đỏ đậm hơn
        "#E1BEE7", // Hải sản - Tím đậm hơn
        "#FFF9C4", // Hạt khô - Vàng đậm hơn
        "#B2EBF2", // Gia vị - Xanh dương nhạt đậm hơn
        "#D7CCC8", // Nước ép - Nâu đậm hơn
        "#DCEDC8"  // Combo - Xanh lá mạ đậm hơn
    };

    public DanhMucAdapter(Context context, List<DanhMucModel> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_danhmuc, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DanhMucModel dm = list.get(position);
        holder.txtTen.setText(dm.getTen());
        
        // Kiểm tra xem có hình ảnh từ thư viện không
        if (dm.getHinhAnh() != null && !dm.getHinhAnh().isEmpty()) {
            try {
                Uri uri = Uri.parse(dm.getHinhAnh());
                holder.imgIcon.setImageURI(uri);
                // Xóa bộ lọc màu nếu là ảnh từ thư viện để giữ màu gốc
                holder.imgIcon.setColorFilter(null);
            } catch (Exception e) {
                loadDefaultIcon(holder, dm);
            }
        } else {
            loadDefaultIcon(holder, dm);
        }

        // Set màu nền đậm hơn xoay vòng
        int colorIndex = position % colors.length;
        holder.cardDanhMuc.setCardBackgroundColor(Color.parseColor(colors[colorIndex]));

        // Sự kiện click để chuyển sang trang sản phẩm với filter
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, sanpham.class);
            intent.putExtra("CATEGORY_ID", dm.getId());
            intent.putExtra("CATEGORY_NAME", dm.getTen());
            context.startActivity(intent);
        });
    }

    private void loadDefaultIcon(ViewHolder holder, DanhMucModel dm) {
        // Lấy icon từ drawable theo tên bieuTuong lưu trong DB
        int resID = context.getResources().getIdentifier(dm.getBieuTuong(), "drawable", context.getPackageName());
        if (resID != 0) {
            holder.imgIcon.setImageResource(resID);
        } else {
            holder.imgIcon.setImageResource(R.drawable.ic_raucu); // fallback
        }
        // Có thể áp dụng lại màu tint cho icon mặc định nếu cần
        // holder.imgIcon.setColorFilter(Color.parseColor("#2E7D32"));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgIcon;
        TextView txtTen;
        CardView cardDanhMuc;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgIcon = itemView.findViewById(R.id.imgDanhMuc);
            txtTen = itemView.findViewById(R.id.txtTenDanhMuc);
            cardDanhMuc = itemView.findViewById(R.id.cardDanhMuc);
        }
    }
}
