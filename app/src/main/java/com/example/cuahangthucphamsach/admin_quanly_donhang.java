package com.example.cuahangthucphamsach;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class admin_quanly_donhang extends AppCompatActivity {

    private LinearLayout btnAdminHome, btnAdminProducts, btnAdminOrders, btnAdminLogout;
    private RecyclerView rvAdminOrders;
    private AdminOrderAdapter adapter;
    private DatabaseHelper dbHelper;
    private EditText edtSearch;
    private TextView tabAll, tabNew, tabPreparing, tabDelivering;
    private List<DonHangModel> fullList;
    private String currentFilter = "Tất cả";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_quanly_donhang);

        dbHelper = new DatabaseHelper(this);
        anhXaView();
        setupEvents();
        setupTabs();
        loadOrders();
    }

    private void anhXaView() {
        btnAdminHome = findViewById(R.id.btnAdminHome);
        btnAdminProducts = findViewById(R.id.btnAdminProducts);
        btnAdminOrders = findViewById(R.id.btnAdminOrders);
        btnAdminLogout = findViewById(R.id.btnAdminLogout);
        rvAdminOrders = findViewById(R.id.rvAdminOrders);
        edtSearch = findViewById(R.id.edtSearchOrder);
        tabAll = findViewById(R.id.tabAll);
        tabNew = findViewById(R.id.tabNew);
        tabPreparing = findViewById(R.id.tabPreparing);
        tabDelivering = findViewById(R.id.tabDelivering);
    }

    private void loadOrders() {
        fullList = dbHelper.getAllDonHang();
        adapter = new AdminOrderAdapter(this, new ArrayList<>(fullList));
        rvAdminOrders.setLayoutManager(new LinearLayoutManager(this));
        rvAdminOrders.setAdapter(adapter);
    }

    private void setupEvents() {
        btnAdminHome.setOnClickListener(v -> {
            startActivity(new Intent(this, admin_dashboard.class));
            finish();
            overridePendingTransition(0, 0);
        });

        btnAdminProducts.setOnClickListener(v -> {
            startActivity(new Intent(this, admin_quanly_tonkho.class));
            finish();
            overridePendingTransition(0, 0);
        });

        btnAdminLogout.setOnClickListener(v -> {
            startActivity(new Intent(this, dangnhap.class));
            finishAffinity();
        });

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterOrders(s.toString());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupTabs() {
        View.OnClickListener tabClick = v -> {
            resetTabs();
            v.setBackgroundResource(R.drawable.bg_button_green);
            ((TextView) v).setTextColor(Color.WHITE);
            
            if (v.getId() == R.id.tabAll) currentFilter = "Tất cả";
            else if (v.getId() == R.id.tabNew) currentFilter = "CHỜ XỬ LÝ";
            else if (v.getId() == R.id.tabPreparing) currentFilter = "ĐANG CHUẨN BỊ";
            else if (v.getId() == R.id.tabDelivering) currentFilter = "ĐANG GIAO";
            
            filterOrders(edtSearch.getText().toString());
        };

        tabAll.setOnClickListener(tabClick);
        tabNew.setOnClickListener(tabClick);
        tabPreparing.setOnClickListener(tabClick);
        tabDelivering.setOnClickListener(tabClick);
    }

    private void resetTabs() {
        int unselectedBg = R.drawable.bg_category_unselected;
        int unselectedColor = Color.parseColor("#666666");
        
        tabAll.setBackgroundResource(unselectedBg);
        tabAll.setTextColor(unselectedColor);
        tabNew.setBackgroundResource(unselectedBg);
        tabNew.setTextColor(unselectedColor);
        tabPreparing.setBackgroundResource(unselectedBg);
        tabPreparing.setTextColor(unselectedColor);
        tabDelivering.setBackgroundResource(unselectedBg);
        tabDelivering.setTextColor(unselectedColor);
    }

    private void filterOrders(String query) {
        List<DonHangModel> filtered = new ArrayList<>();
        String lowerQuery = query.toLowerCase().trim();
        for (DonHangModel dh : fullList) {
            String status = dh.getTrangThai() != null ? dh.getTrangThai().toUpperCase() : "";
            
            boolean matchQuery = String.valueOf(dh.getId()).contains(lowerQuery) || 
                               (dh.getTenKhachHang() != null && dh.getTenKhachHang().toLowerCase().contains(lowerQuery));
            
            boolean matchFilter = false;
            if (currentFilter.equals("Tất cả")) matchFilter = true;
            else if (currentFilter.equals("CHỜ XỬ LÝ") && (status.contains("CHỜ") || status.contains("MỚI"))) matchFilter = true;
            else if (currentFilter.equals("ĐANG CHUẨN BỊ") && status.contains("CHUẨN BỊ")) matchFilter = true;
            else if (currentFilter.equals("ĐANG GIAO") && status.contains("GIAO")) matchFilter = true;
            
            if (matchQuery && matchFilter) {
                filtered.add(dh);
            }
        }
        adapter.updateList(filtered);
    }

    class AdminOrderAdapter extends RecyclerView.Adapter<AdminOrderAdapter.ViewHolder> {
        private Context context;
        private List<DonHangModel> list;

        public AdminOrderAdapter(Context context, List<DonHangModel> list) {
            this.context = context;
            this.list = list;
        }

        public void updateList(List<DonHangModel> newList) {
            this.list = newList;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            return new ViewHolder(LayoutInflater.from(context).inflate(R.layout.item_donhang_admin, parent, false));
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            DonHangModel dh = list.get(position);
            holder.tvId.setText("#" + dh.getId());
            holder.tvTime.setText(dh.getNgayDat());
            holder.tvName.setText(dh.getTenKhachHang() != null ? dh.getTenKhachHang() : "Khách hàng");
            
            DecimalFormat df = new DecimalFormat("###,###đ");
            holder.tvSummary.setText(dh.getSoLuongMon() + " món • " + df.format(dh.getTongTien()));
            
            String status = dh.getTrangThai() != null ? dh.getTrangThai().toUpperCase() : "";
            
            // Sự kiện xem chi tiết cho Admin
            holder.btnDetail.setOnClickListener(v -> {
                Intent intent = new Intent(context, ChiTietDonHangActivity.class);
                intent.putExtra("ORDER_ID", dh.getId());
                intent.putExtra("IS_ADMIN", true);
                context.startActivity(intent);
            });

            // Click vào item cũng xem chi tiết
            holder.itemView.setOnClickListener(v -> {
                Intent intent = new Intent(context, ChiTietDonHangActivity.class);
                intent.putExtra("ORDER_ID", dh.getId());
                intent.putExtra("IS_ADMIN", true);
                context.startActivity(intent);
            });

            // LUÔN HIỆN LAYOUT ACTIONS TRƯỚC
            holder.layoutActions.setVisibility(View.VISIBLE);
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) holder.btnAction.getLayoutParams();

            if (status.contains("CHỜ") || status.contains("MỚI")) {
                holder.tvStatus.setText("CHỜ XỬ LÝ");
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_blue);
                holder.tvStatus.setTextColor(context.getResources().getColor(R.color.blue_text));
                
                holder.btnAction.setText("Xác nhận đơn");
                holder.btnAction.setBackgroundColor(Color.parseColor("#1B5E20"));
                holder.btnAction.setOnClickListener(v -> updateStatus(dh.getId(), "ĐANG CHUẨN BỊ"));
                
                holder.btnCancel.setVisibility(View.VISIBLE);
                holder.btnCancel.setOnClickListener(v -> updateStatus(dh.getId(), "ĐÃ HỦY"));
                params.weight = 0.75f;
            } 
            else if (status.contains("CHUẨN BỊ")) {
                holder.tvStatus.setText("ĐANG CHUẨN BỊ");
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_orange);
                holder.tvStatus.setTextColor(context.getResources().getColor(R.color.orange_text));
                
                holder.btnAction.setText("Chuẩn bị xong");
                holder.btnAction.setBackgroundColor(Color.parseColor("#F57C00"));
                holder.btnAction.setOnClickListener(v -> updateStatus(dh.getId(), "ĐANG GIAO"));
                
                holder.btnCancel.setVisibility(View.GONE);
                params.weight = 1.0f;
            }
            else if (status.contains("GIAO")) {
                holder.tvStatus.setText("ĐANG GIAO");
                holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_green);
                holder.tvStatus.setTextColor(context.getResources().getColor(R.color.green_text));
                
                holder.btnAction.setText("Đã giao hàng");
                holder.btnAction.setBackgroundColor(Color.parseColor("#2E7D32"));
                holder.btnAction.setOnClickListener(v -> updateStatus(dh.getId(), "HOÀN THÀNH"));
                
                holder.btnCancel.setVisibility(View.GONE);
                params.weight = 1.0f;
            }
            else {
                holder.layoutActions.setVisibility(View.GONE);
                if (status.contains("HOÀN THÀNH") || status.contains("THÀNH CÔNG")) {
                    holder.tvStatus.setText("THÀNH CÔNG");
                    holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_green);
                } else {
                    holder.tvStatus.setText("ĐÃ HỦY");
                    holder.tvStatus.setBackgroundResource(R.drawable.bg_badge_red);
                }
                holder.tvStatus.setTextColor(Color.WHITE);
            }
            holder.btnAction.setLayoutParams(params);
        }

        private void updateStatus(int orderId, String status) {
            dbHelper.updateOrderStatus(orderId, status);
            fullList = dbHelper.getAllDonHang();
            filterOrders(edtSearch.getText().toString());
            Toast.makeText(context, "Đã cập nhật: " + status, Toast.LENGTH_SHORT).show();
        }

        @Override
        public int getItemCount() { return list.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvId, tvTime, tvStatus, tvName, tvSummary;
            MaterialButton btnAction, btnCancel, btnDetail;
            LinearLayout layoutActions;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvId = itemView.findViewById(R.id.tvOrderId);
                tvTime = itemView.findViewById(R.id.tvOrderTime);
                tvStatus = itemView.findViewById(R.id.tvOrderStatus);
                tvName = itemView.findViewById(R.id.tvCustomerName);
                tvSummary = itemView.findViewById(R.id.tvOrderSummary);
                btnAction = itemView.findViewById(R.id.btnOrderAction);
                btnCancel = itemView.findViewById(R.id.btnOrderCancel);
                btnDetail = itemView.findViewById(R.id.btnViewDetail);
                layoutActions = itemView.findViewById(R.id.layoutActions);
            }
        }
    }
}
