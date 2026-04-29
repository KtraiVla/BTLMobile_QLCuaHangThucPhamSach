package com.example.cuahangthucphamsach;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.text.DecimalFormat;
import java.util.List;

public class AdminUserAdapter extends RecyclerView.Adapter<AdminUserAdapter.UserViewHolder> {

    private Context context;
    private List<TaiKhoanModel> userList;
    private DatabaseHelper dbHelper;

    public AdminUserAdapter(Context context, List<TaiKhoanModel> userList) {
        this.context = context;
        this.userList = userList;
        this.dbHelper = new DatabaseHelper(context);
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_admin_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        if (userList == null || position >= userList.size()) return;
        
        TaiKhoanModel user = userList.get(position);
        if (user == null) return;

        holder.tvUserName.setText(user.getHoTen() != null ? user.getHoTen() : "Không tên");
        holder.tvUserPhone.setText(user.getSoDienThoai() != null ? user.getSoDienThoai() : "Không có SĐT");
        
        updateStatusUI(holder, user.getTrangThai());

        int totalOrders = dbHelper.getTotalOrdersByUser(user.getId());
        double totalSpending = dbHelper.getTotalSpendingByUser(user.getId());
        
        holder.tvTotalOrders.setText(String.valueOf(totalOrders));
        
        DecimalFormat df = new DecimalFormat("#,###");
        if (totalSpending >= 1000) {
            holder.tvTotalSpending.setText(df.format(totalSpending / 1000) + "k");
        } else {
            holder.tvTotalSpending.setText(df.format(totalSpending));
        }

        holder.btnLockUnlock.setOnClickListener(v -> {
            boolean currentlyActive = user.getTrangThai() == 1;
            String title = currentlyActive ? "Khóa tài khoản" : "Mở khóa tài khoản";
            String message = currentlyActive ? "Người dùng này sẽ không thể đăng nhập vào hệ thống nữa." : "Bạn có chắc chắn muốn mở khóa tài khoản này?";

            new MaterialAlertDialogBuilder(context)
                    .setTitle(title)
                    .setMessage(message)
                    .setCancelable(false)
                    .setPositiveButton("Xác nhận", (dialog, which) -> {
                        int newStatus = currentlyActive ? 0 : 1;
                        if (dbHelper.updateUserStatus(user.getId(), newStatus)) {
                            user.setTrangThai(newStatus);
                            updateStatusUI(holder, newStatus);
                            Toast.makeText(context, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(context, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }

    private void updateStatusUI(UserViewHolder holder, int status) {
        if (status == 1) {
            holder.tvUserStatusTag.setText("HOẠT ĐỘNG");
            holder.tvUserStatusTag.setBackgroundResource(R.drawable.bg_pill_active);
            holder.tvUserStatusTag.setTextColor(Color.parseColor("#28A745"));
            holder.btnLockUnlock.setText("Khóa tài khoản");
            holder.btnLockUnlock.setTextColor(Color.parseColor("#FF4D4D"));
            holder.btnLockUnlock.setBackgroundResource(R.drawable.bg_pill_button_red);
        } else {
            holder.tvUserStatusTag.setText("BỊ KHÓA");
            holder.tvUserStatusTag.setBackgroundResource(R.drawable.bg_pill_locked);
            holder.tvUserStatusTag.setTextColor(Color.parseColor("#DC3545"));
            holder.btnLockUnlock.setText("Mở khóa");
            holder.btnLockUnlock.setTextColor(Color.parseColor("#28A745"));
            holder.btnLockUnlock.setBackgroundResource(R.drawable.bg_pill_button_green);
        }
    }

    @Override
    public int getItemCount() {
        return userList != null ? userList.size() : 0;
    }

    public static class UserViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserName, tvUserPhone, tvUserStatusTag, tvTotalOrders, tvTotalSpending, btnLockUnlock;

        public UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserPhone = itemView.findViewById(R.id.tvUserPhone);
            tvUserStatusTag = itemView.findViewById(R.id.tvUserStatusTag);
            tvTotalOrders = itemView.findViewById(R.id.tvTotalOrders);
            tvTotalSpending = itemView.findViewById(R.id.tvTotalSpending);
            btnLockUnlock = itemView.findViewById(R.id.btnLockUnlock);
        }
    }
}
