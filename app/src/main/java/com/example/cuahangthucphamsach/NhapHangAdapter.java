package com.example.cuahangthucphamsach;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Locale;

public class NhapHangAdapter extends RecyclerView.Adapter<NhapHangAdapter.ViewHolder> {

    private List<NhapHangModel> list;

    public NhapHangAdapter(List<NhapHangModel> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_nhaphang_lichsu, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NhapHangModel item = list.get(position);
        holder.tvMaDon.setText("#NH" + item.getId());
        holder.tvNgay.setText(item.getNgayNhap());
        holder.tvNCC.setText(item.getNhaCungCap());
        holder.tvTongTien.setText(String.format(Locale.getDefault(), "%,.0f đ", item.getTongTien()));
        holder.tvSoLuong.setText(item.getSoLuongSanPham() + " sản phẩm");
        holder.tvTrangThai.setText(item.getTrangThai());
        
        if (item.getTrangThai().equals("ĐÃ NHẬP")) {
            holder.viewIndicator.setBackgroundColor(0xFF4CAF50);
        } else {
            holder.viewIndicator.setBackgroundColor(0xFFFF9800);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), admin_chitiet_nhaphang.class);
            intent.putExtra("nhaphang", item);
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMaDon, tvNgay, tvNCC, tvTongTien, tvSoLuong, tvTrangThai;
        View viewIndicator;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMaDon = itemView.findViewById(R.id.tvMaDonNhap);
            tvNgay = itemView.findViewById(R.id.tvNgayNhap);
            tvNCC = itemView.findViewById(R.id.tvNhaCungCap);
            tvTongTien = itemView.findViewById(R.id.tvTongTien);
            tvSoLuong = itemView.findViewById(R.id.tvSoLuongSP);
            tvTrangThai = itemView.findViewById(R.id.tvTrangThai);
            viewIndicator = itemView.findViewById(R.id.viewStatusIndicator);
        }
    }
}
