package com.example.cuahangthucphamsach;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.RecyclerView;
import java.text.DecimalFormat;
import java.util.List;

public class LichSuDonHangAdapter extends RecyclerView.Adapter<LichSuDonHangAdapter.ViewHolder> {
    private Context context;
    private List<DonHangModel> list;
    private DatabaseHelper dbHelper;

    public LichSuDonHangAdapter(Context context, List<DonHangModel> list) {
        this.context = context;
        this.list = list;
        this.dbHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_donhang_lichsu, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DonHangModel dh = list.get(position);
        holder.txtTenSP.setText(dh.getTenSanPhamDauTien() != null ? dh.getTenSanPhamDauTien() : "Đơn hàng #" + dh.getId());
        holder.txtNgayDat.setText(dh.getNgayDat());
        
        DecimalFormat df = new DecimalFormat("###,###đ");
        holder.txtGia.setText(df.format(dh.getTongTien()));
        holder.txtTrangThai.setText(dh.getTrangThai());

        // Đồng bộ load ảnh (URI hoặc Resource)
        String imagePath = dh.getHinhAnhSanPhamDauTien();
        if (imagePath != null && imagePath.startsWith("content://")) {
            try {
                holder.imgSP.setImageURI(Uri.parse(imagePath));
            } catch (Exception e) {
                holder.imgSP.setImageResource(R.drawable.raucuqua);
            }
        } else if (imagePath != null && !imagePath.isEmpty()) {
            int resID = context.getResources().getIdentifier(imagePath, "drawable", context.getPackageName());
            if (resID != 0) {
                holder.imgSP.setImageResource(resID);
            } else {
                holder.imgSP.setImageResource(R.drawable.raucuqua);
            }
        } else {
            holder.imgSP.setImageResource(R.drawable.raucuqua);
        }

        // Logic cho khách hàng: Nếu đang giao thì hiện nút "Đã nhận"
        if (dh.getTrangThai().equals("ĐANG GIAO")) {
            holder.btn1.setVisibility(View.VISIBLE);
            holder.btn1.setText("Đã nhận hàng");
            holder.btn1.setOnClickListener(v -> {
                dbHelper.updateOrderStatus(dh.getId(), "HOÀN THÀNH");
                dh.setTrangThai("HOÀN THÀNH");
                notifyItemChanged(position);
                Toast.makeText(context, "Xác nhận đã nhận hàng thành công!", Toast.LENGTH_SHORT).show();
            });
        } else if (dh.getTrangThai().equals("HOÀN THÀNH")) {
            holder.btn1.setVisibility(View.VISIBLE);
            holder.btn1.setText("Đặt lại");
            holder.btn1.setOnClickListener(null); // Logic đặt lại nếu cần
        } else {
            holder.btn1.setVisibility(View.GONE);
        }

        // Sự kiện click nút Chi tiết
        holder.btn3.setOnClickListener(v -> {
            Intent intent = new Intent(context, ChiTietDonHangActivity.class);
            intent.putExtra("ORDER_ID", dh.getId());
            context.startActivity(intent);
        });

        // Click vào item cũng xem chi tiết
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ChiTietDonHangActivity.class);
            intent.putExtra("ORDER_ID", dh.getId());
            context.startActivity(intent);
        });

        // Tùy chỉnh màu sắc trạng thái
        String status = dh.getTrangThai().toUpperCase();
        if (status.contains("HỦY")) {
            holder.txtTrangThai.setTextColor(android.graphics.Color.parseColor("#D32F2F"));
            holder.txtTrangThai.setBackgroundResource(R.drawable.bg_badge_red);
        } else if (status.contains("HOÀN THÀNH")) {
            holder.txtTrangThai.setTextColor(android.graphics.Color.parseColor("#2E7D32"));
            holder.txtTrangThai.setBackgroundResource(R.drawable.bg_badge_green);
        } else if (status.contains("CHỜ XÁC NHẬN")) {
            holder.txtTrangThai.setTextColor(android.graphics.Color.parseColor("#F57C00"));
            holder.txtTrangThai.setBackgroundResource(R.drawable.bg_badge_orange);
        } else if (status.contains("CHUẨN BỊ") || status.contains("XỬ LÝ")) {
            holder.txtTrangThai.setTextColor(android.graphics.Color.parseColor("#F57C00"));
            holder.txtTrangThai.setBackgroundResource(R.drawable.bg_badge_orange);
        } else {
            holder.txtTrangThai.setTextColor(android.graphics.Color.parseColor("#1976D2"));
            holder.txtTrangThai.setBackgroundResource(R.drawable.bg_badge_blue);
        }
    }

    @Override
    public int getItemCount() { return list.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgSP;
        TextView txtTenSP, txtNgayDat, txtGia, txtTrangThai;
        AppCompatButton btn1, btn2, btn3;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgSP = itemView.findViewById(R.id.imgSP);
            txtTenSP = itemView.findViewById(R.id.txtTenSP);
            txtNgayDat = itemView.findViewById(R.id.txtNgayDat);
            txtGia = itemView.findViewById(R.id.txtGia);
            txtTrangThai = itemView.findViewById(R.id.txtTrangThai);
            btn1 = itemView.findViewById(R.id.btnAction1);
            btn2 = itemView.findViewById(R.id.btnAction2);
            btn3 = itemView.findViewById(R.id.btnAction3);
        }
    }
}
