package com.example.cuahangthucphamsach;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "CuaHangThucPham.db";
    private static final int DATABASE_VERSION = 25; // Tăng version để cập nhật database

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS DanhMuc (id INTEGER PRIMARY KEY AUTOINCREMENT, ten TEXT, moTa TEXT, bieuTuong TEXT, hinhAnh TEXT, hienThi INTEGER)");
        db.execSQL("CREATE TABLE IF NOT EXISTS SanPham (id INTEGER PRIMARY KEY AUTOINCREMENT, ten TEXT, moTa TEXT, idDanhMuc INTEGER, donVi TEXT, giaBan REAL, giaCu REAL, tonKho INTEGER, daBan INTEGER, hinhAnh TEXT, maLo TEXT, nhaCungCap TEXT, vungCanhTac TEXT, ngayNhap TEXT, hanSuDung TEXT, hienThi INTEGER, isFlashSale INTEGER, FOREIGN KEY(idDanhMuc) REFERENCES DanhMuc(id))");
        db.execSQL("CREATE TABLE IF NOT EXISTS TaiKhoan (id INTEGER PRIMARY KEY AUTOINCREMENT, tenDangNhap TEXT UNIQUE, matKhau TEXT, hoTen TEXT, tenNguoiNhan TEXT, soDienThoai TEXT, diaChi TEXT, vaiTro TEXT, trangThai INTEGER DEFAULT 1)");
        db.execSQL("CREATE TABLE IF NOT EXISTS GioHang (id INTEGER PRIMARY KEY AUTOINCREMENT, idTaiKhoan INTEGER, idSanPham INTEGER, soLuong INTEGER, FOREIGN KEY(idTaiKhoan) REFERENCES TaiKhoan(id), FOREIGN KEY(idSanPham) REFERENCES SanPham(id))");
        db.execSQL("CREATE TABLE IF NOT EXISTS DonHang (id INTEGER PRIMARY KEY AUTOINCREMENT, idTaiKhoan INTEGER, ngayDat TEXT, tongTien REAL, phiShip REAL, trangThai TEXT, diaChiGiao TEXT, soDienThoai TEXT, phuongThucThanhToan TEXT, FOREIGN KEY(idTaiKhoan) REFERENCES TaiKhoan(id))");
        db.execSQL("CREATE TABLE IF NOT EXISTS ChiTietDonHang (id INTEGER PRIMARY KEY AUTOINCREMENT, idDonHang INTEGER, idSanPham INTEGER, soLuong INTEGER, gia REAL, FOREIGN KEY(idDonHang) REFERENCES DonHang(id), FOREIGN KEY(idSanPham) REFERENCES SanPham(id))");
        db.execSQL("CREATE TABLE IF NOT EXISTS NhapHang (id INTEGER PRIMARY KEY AUTOINCREMENT, nhaCungCap TEXT, ngayNhap TEXT, tongTien REAL, trangThai TEXT)");
        db.execSQL("CREATE TABLE IF NOT EXISTS ChiTietNhapHang (id INTEGER PRIMARY KEY AUTOINCREMENT, idNhapHang INTEGER, idSanPham INTEGER, soLuong INTEGER, giaNhap REAL, FOREIGN KEY(idNhapHang) REFERENCES NhapHang(id), FOREIGN KEY(idSanPham) REFERENCES SanPham(id))");
        insertSampleData(db);
    }

    private void insertSampleData(SQLiteDatabase db) {
        db.execSQL("INSERT OR IGNORE INTO TaiKhoan (id, tenDangNhap, matKhau, hoTen, tenNguoiNhan, vaiTro, diaChi, soDienThoai, trangThai) VALUES (1, 'admin', '123', 'Quản Trị Viên', 'Quản Trị Viên', 'admin', 'Cửa hàng 123 Hà Nội', '0123456789', 1)");
        db.execSQL("INSERT OR IGNORE INTO TaiKhoan (id, tenDangNhap, matKhau, hoTen, tenNguoiNhan, vaiTro, diaChi, soDienThoai, trangThai) VALUES (2, 'user', '123', 'Nguyễn An', 'Nguyễn An', 'user', 'Số 1 Đại Cồ Việt, Hà Nội', '0987654321', 1)");
        db.execSQL("INSERT OR IGNORE INTO TaiKhoan (id, tenDangNhap, matKhau, hoTen, tenNguoiNhan, vaiTro, diaChi, soDienThoai, trangThai) VALUES (3, 'user2', '123', 'Trần Bình', 'Trần Bình', 'user', 'Số 2 Giải Phóng, Hà Nội', '0912345678', 0)");

        db.execSQL("INSERT OR IGNORE INTO DanhMuc (id, ten, bieuTuong, hienThi) VALUES (1, 'Rau Củ', 'ic_raucu', 1)");
        db.execSQL("INSERT OR IGNORE INTO DanhMuc (id, ten, bieuTuong, hienThi) VALUES (2, 'Trái Cây', 'ic_traicay', 1)");
        db.execSQL("INSERT OR IGNORE INTO DanhMuc (id, ten, bieuTuong, hienThi) VALUES (3, 'Thịt Sạch', 'ic_meat', 1)");

        db.execSQL("INSERT OR IGNORE INTO SanPham (id, ten, moTa, idDanhMuc, donVi, giaBan, giaCu, tonKho, daBan, hinhAnh, hienThi, isFlashSale) VALUES " +
                "(1, 'Dâu tây Đà Lạt', 'Dâu tây tươi sạch', 2, 'Hộp', 120000, 150000, 50, 15, 'dautay', 1, 1)");
        db.execSQL("INSERT OR IGNORE INTO SanPham (id, ten, moTa, idDanhMuc, donVi, giaBan, giaCu, tonKho, daBan, hinhAnh, hienThi, isFlashSale) VALUES " +
                "(2, 'Súp lơ xanh', 'Súp lơ tươi sạch', 1, 'Cái', 22000, 30000, 100, 45, 'sup_lo', 1, 1)");
        db.execSQL("INSERT OR IGNORE INTO SanPham (id, ten, moTa, idDanhMuc, donVi, giaBan, giaCu, tonKho, daBan, hinhAnh, hienThi, isFlashSale) VALUES " +
                "(3, 'Cam sành Hàm Yên', 'Cam ngọt mọng nước', 2, 'Kg', 35000, 50000, 200, 80, 'ic_traicay', 1, 1)");

        db.execSQL("UPDATE SanPham SET isFlashSale = 1 WHERE id IN (1, 2, 3)");
    }

    public double getRevenueByDate(String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(tongTien) FROM DonHang WHERE trangThai = 'HOÀN THÀNH' AND ngayDat LIKE ?", new String[]{date + "%"});
        double total = 0;
        if (cursor.moveToFirst()) { total = cursor.getDouble(0); }
        cursor.close();
        return total;
    }

    public List<SanPhamModel> getTopSellingProducts(int limit) {
        List<SanPhamModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM SanPham ORDER BY daBan DESC LIMIT ?", new String[]{String.valueOf(limit)});
        if (cursor.moveToFirst()) {
            do {
                list.add(new SanPhamModel(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getInt(3), "", cursor.getString(4), cursor.getDouble(5), cursor.getDouble(6), cursor.getInt(7), cursor.getInt(8), cursor.getString(9), cursor.getString(10), cursor.getString(11), cursor.getString(12), cursor.getString(13), cursor.getString(14), cursor.getInt(15), cursor.getInt(16)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public Map<String, Double> getRevenueByCategory() {
        Map<String, Double> map = new HashMap<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT DanhMuc.ten, SUM(ChiTietDonHang.soLuong * ChiTietDonHang.gia) " +
                     "FROM ChiTietDonHang " +
                     "JOIN SanPham ON ChiTietDonHang.idSanPham = SanPham.id " +
                     "JOIN DanhMuc ON SanPham.idDanhMuc = DanhMuc.id " +
                     "JOIN DonHang ON ChiTietDonHang.idDonHang = DonHang.id " +
                     "WHERE DonHang.trangThai = 'HOÀN THÀNH' " +
                     "GROUP BY DanhMuc.id";
        Cursor cursor = db.rawQuery(sql, null);
        if (cursor.moveToFirst()) {
            do {
                map.put(cursor.getString(0), cursor.getDouble(1));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return map;
    }

    public List<SanPhamModel> getFlashSaleSanPham() {
        List<SanPhamModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT SanPham.*, DanhMuc.ten as tenDM FROM SanPham LEFT JOIN DanhMuc ON SanPham.idDanhMuc = DanhMuc.id WHERE isFlashSale = 1 AND SanPham.hienThi = 1 ORDER BY SanPham.id DESC";
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new SanPhamModel(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getInt(3), cursor.getString(17), cursor.getString(4), cursor.getDouble(5), cursor.getDouble(6), cursor.getInt(7), cursor.getInt(8), cursor.getString(9), cursor.getString(10), cursor.getString(11), cursor.getString(12), cursor.getString(13), cursor.getString(14), cursor.getInt(15), cursor.getInt(16)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public int getTotalOrders() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM DonHang", null);
        int count = 0;
        if (cursor.moveToFirst()) { count = cursor.getInt(0); }
        cursor.close();
        return count;
    }

    public double getTotalRevenue() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(tongTien) FROM DonHang WHERE trangThai = 'HOÀN THÀNH'", null);
        double total = 0;
        if (cursor.moveToFirst()) { total = cursor.getDouble(0); }
        cursor.close();
        return total;
    }

    public int getOrdersByStatus(String status) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM DonHang WHERE trangThai = ?", new String[]{status});
        int count = 0;
        if (cursor.moveToFirst()) { count = cursor.getInt(0); }
        cursor.close();
        return count;
    }

    public List<DonHangModel> getAllDonHang() {
        List<DonHangModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT DonHang.*, TaiKhoan.hoTen FROM DonHang LEFT JOIN TaiKhoan ON DonHang.idTaiKhoan = TaiKhoan.id ORDER BY DonHang.id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                DonHangModel dh = new DonHangModel(cursor.getInt(0), cursor.getInt(1), cursor.getString(2), cursor.getDouble(3), cursor.getDouble(4), cursor.getString(5), cursor.getString(6), cursor.getString(7), cursor.getString(8), "Sản phẩm", "dautay");
                dh.setTenKhachHang(cursor.getString(9)); 
                Cursor c2 = db.rawQuery("SELECT SanPham.ten, SanPham.hinhAnh, ChiTietDonHang.soLuong FROM ChiTietDonHang JOIN SanPham ON ChiTietDonHang.idSanPham = SanPham.id WHERE idDonHang = ? LIMIT 1", new String[]{String.valueOf(dh.getId())});
                if (c2.moveToFirst()) { dh.setTenSanPham(c2.getString(0)); dh.setHinhAnh(c2.getString(1)); dh.setSoLuongMon(c2.getInt(2)); }
                c2.close();
                list.add(dh);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<DonHangModel> getRecentOrders(int limit) {
        List<DonHangModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM DonHang ORDER BY id DESC LIMIT ?", new String[]{String.valueOf(limit)});
        if (cursor.moveToFirst()) {
            do {
                DonHangModel dh = new DonHangModel(cursor.getInt(0), cursor.getInt(1), cursor.getString(2), cursor.getDouble(3), cursor.getDouble(4), cursor.getString(5), cursor.getString(6), cursor.getString(7), cursor.getString(8), "Sản phẩm", "dautay");
                Cursor c2 = db.rawQuery("SELECT SanPham.ten, SanPham.hinhAnh, ChiTietDonHang.soLuong FROM ChiTietDonHang JOIN SanPham ON ChiTietDonHang.idSanPham = SanPham.id WHERE idDonHang = ? LIMIT 1", new String[]{String.valueOf(dh.getId())});
                if (c2.moveToFirst()) { dh.setTenSanPham(c2.getString(0)); dh.setHinhAnh(c2.getString(1)); dh.setSoLuongMon(c2.getInt(2)); }
                c2.close();
                list.add(dh);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<TaiKhoanModel> getAllUsers() {
        List<TaiKhoanModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, tenDangNhap, matKhau, hoTen, soDienThoai, diaChi, vaiTro, trangThai FROM TaiKhoan WHERE vaiTro = 'user' ORDER BY id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new TaiKhoanModel(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3), cursor.getString(4), cursor.getString(5), cursor.getString(6), cursor.getInt(7)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<DanhMucModel> getAllDanhMuc() {
        List<DanhMucModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM DanhMuc", null);
        if (cursor.moveToFirst()) {
            do { list.add(new DanhMucModel(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getString(3), cursor.getString(4), cursor.getInt(5))); } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<SanPhamModel> getAllSanPham() {
        List<SanPhamModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT SanPham.*, DanhMuc.ten as tenDM FROM SanPham LEFT JOIN DanhMuc ON SanPham.idDanhMuc = DanhMuc.id ORDER BY SanPham.id DESC";
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new SanPhamModel(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getInt(3), cursor.getString(17), cursor.getString(4), cursor.getDouble(5), cursor.getDouble(6), cursor.getInt(7), cursor.getInt(8), cursor.getString(9), cursor.getString(10), cursor.getString(11), cursor.getString(12), cursor.getString(13), cursor.getString(14), cursor.getInt(15), cursor.getInt(16)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<SanPhamModel> getAllSanPhamPublic() {
        List<SanPhamModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT SanPham.*, DanhMuc.ten as tenDM FROM SanPham LEFT JOIN DanhMuc ON SanPham.idDanhMuc = DanhMuc.id WHERE SanPham.hienThi = 1 ORDER BY SanPham.id DESC";
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new SanPhamModel(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getInt(3), cursor.getString(17), cursor.getString(4), cursor.getDouble(5), cursor.getDouble(6), cursor.getInt(7), cursor.getInt(8), cursor.getString(9), cursor.getString(10), cursor.getString(11), cursor.getString(12), cursor.getString(13), cursor.getString(14), cursor.getInt(15), cursor.getInt(16)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<SanPhamModel> getSanPhamByDanhMuc(int categoryId) {
        List<SanPhamModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT SanPham.*, DanhMuc.ten as tenDM FROM SanPham LEFT JOIN DanhMuc ON SanPham.idDanhMuc = DanhMuc.id WHERE idDanhMuc = ? ORDER BY SanPham.id DESC";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(categoryId)});
        if (cursor.moveToFirst()) {
            do {
                list.add(new SanPhamModel(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getInt(3), cursor.getString(17), cursor.getString(4), cursor.getDouble(5), cursor.getDouble(6), cursor.getInt(7), cursor.getInt(8), cursor.getString(9), cursor.getString(10), cursor.getString(11), cursor.getString(12), cursor.getString(13), cursor.getString(14), cursor.getInt(15), cursor.getInt(16)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public SanPhamModel getSanPhamById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT SanPham.*, DanhMuc.ten as tenDM FROM SanPham LEFT JOIN DanhMuc ON SanPham.idDanhMuc = DanhMuc.id WHERE SanPham.id = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(id)});
        SanPhamModel sp = null;
        if (cursor.moveToFirst()) {
            sp = new SanPhamModel(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getInt(3), cursor.getString(17), cursor.getString(4), cursor.getDouble(5), cursor.getDouble(6), cursor.getInt(7), cursor.getInt(8), cursor.getString(9), cursor.getString(10), cursor.getString(11), cursor.getString(12), cursor.getString(13), cursor.getString(14), cursor.getInt(15), cursor.getInt(16));
        }
        cursor.close();
        return sp;
    }

    public boolean updateSanPham(int id, ContentValues values) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.update("SanPham", values, "id = ?", new String[]{String.valueOf(id)});
        return rows > 0;
    }

    public List<String> getUniqueUnits() {
        List<String> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT DISTINCT donVi FROM SanPham WHERE donVi IS NOT NULL AND donVi != ''", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        if (!list.contains("Kg")) list.add("Kg");
        if (!list.contains("Bó")) list.add("Bó");
        if (!list.contains("Hộp")) list.add("Hộp");
        if (!list.contains("Cái")) list.add("Cái");
        if (!list.contains("Túi")) list.add("Túi");
        return list;
    }

    public int getTotalProducts() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM SanPham", null);
        int count = 0;
        if (cursor.moveToFirst()) { count = cursor.getInt(0); }
        cursor.close();
        return count;
    }

    public int getLowStockCount(int threshold) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM SanPham WHERE tonKho <= ?", new String[]{String.valueOf(threshold)});
        int count = 0;
        if (cursor.moveToFirst()) { count = cursor.getInt(0); }
        cursor.close();
        return count;
    }

    public boolean updateOrderStatus(int orderId, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("trangThai", status);
        int rows = db.update("DonHang", values, "id = ?", new String[]{String.valueOf(orderId)});
        return rows > 0;
    }

    public List<DonHangModel> getDonHangByTaiKhoan(int userId) {
        List<DonHangModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM DonHang WHERE idTaiKhoan = ? ORDER BY id DESC", new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            do {
                DonHangModel dh = new DonHangModel(cursor.getInt(0), cursor.getInt(1), cursor.getString(2), cursor.getDouble(3), cursor.getDouble(4), cursor.getString(5), cursor.getString(6), cursor.getString(7), cursor.getString(8), "Sản phẩm", "dautay");
                Cursor c2 = db.rawQuery("SELECT SanPham.ten, SanPham.hinhAnh, ChiTietDonHang.soLuong FROM ChiTietDonHang JOIN SanPham ON ChiTietDonHang.idSanPham = SanPham.id WHERE idDonHang = ? LIMIT 1", new String[]{String.valueOf(dh.getId())});
                if (c2.moveToFirst()) { dh.setTenSanPham(c2.getString(0)); dh.setHinhAnh(c2.getString(1)); dh.setSoLuongMon(c2.getInt(2)); }
                c2.close();
                list.add(dh);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<ChiTietDonHangModel_User> getChiTietDonHangUser(int orderId) {
        List<ChiTietDonHangModel_User> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT ChiTietDonHang.*, SanPham.ten, SanPham.hinhAnh " +
                     "FROM ChiTietDonHang " +
                     "JOIN SanPham ON ChiTietDonHang.idSanPham = SanPham.id " +
                     "WHERE idDonHang = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(orderId)});
        if (cursor.moveToFirst()) {
            do {
                list.add(new ChiTietDonHangModel_User(cursor.getInt(0), cursor.getInt(1), cursor.getInt(2), cursor.getString(5), cursor.getString(6), cursor.getInt(3), cursor.getDouble(4)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public String getHoTen(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT hoTen FROM TaiKhoan WHERE id = ?", new String[]{String.valueOf(userId)});
        String result = "";
        if (cursor.moveToFirst()) { result = cursor.getString(0); }
        cursor.close();
        return result;
    }

    public String getTenNguoiNhan(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT tenNguoiNhan FROM TaiKhoan WHERE id = ?", new String[]{String.valueOf(userId)});
        String result = "";
        if (cursor.moveToFirst()) { 
            result = cursor.getString(0); 
            if (result == null || result.isEmpty()) result = getHoTen(userId);
        }
        cursor.close();
        return result;
    }

    public String getSoDienThoai(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT soDienThoai FROM TaiKhoan WHERE id = ?", new String[]{String.valueOf(userId)});
        String result = "";
        if (cursor.moveToFirst()) { result = cursor.getString(0); }
        cursor.close();
        return result;
    }

    public String getDiaChi(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT diaChi FROM TaiKhoan WHERE id = ?", new String[]{String.valueOf(userId)});
        String result = "";
        if (cursor.moveToFirst()) { result = cursor.getString(0); }
        cursor.close();
        return result;
    }

    public boolean updateShippingInfo(int userId, String tenNhan, String sdt, String diaChi) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("tenNguoiNhan", tenNhan);
        values.put("soDienThoai", sdt);
        values.put("diaChi", diaChi);
        int rows = db.update("TaiKhoan", values, "id = ?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    public boolean addProductToCart(int userId, int productId, int quantity) {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT id, soLuong FROM GioHang WHERE idTaiKhoan = ? AND idSanPham = ?", new String[]{String.valueOf(userId), String.valueOf(productId)});
        if (cursor.moveToFirst()) {
            int currentQty = cursor.getInt(1);
            ContentValues values = new ContentValues();
            values.put("soLuong", currentQty + quantity);
            db.update("GioHang", values, "id = ?", new String[]{String.valueOf(cursor.getInt(0))});
        } else {
            ContentValues values = new ContentValues();
            values.put("idTaiKhoan", userId);
            values.put("idSanPham", productId);
            values.put("soLuong", quantity);
            db.insert("GioHang", null, values);
        }
        cursor.close();
        return true;
    }

    public List<GioHangModel> getGioHang(int userId) {
        List<GioHangModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT GioHang.*, SanPham.ten, SanPham.giaBan, SanPham.hinhAnh, SanPham.donVi, SanPham.tonKho " +
                     "FROM GioHang JOIN SanPham ON GioHang.idSanPham = SanPham.id " +
                     "WHERE idTaiKhoan = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(userId)});
        if (cursor.moveToFirst()) {
            do {
                list.add(new GioHangModel(cursor.getInt(0), cursor.getInt(1), cursor.getInt(2), cursor.getString(4), cursor.getDouble(5), cursor.getString(6), cursor.getString(7), cursor.getInt(3), cursor.getInt(8)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public int getCartCount(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(soLuong) FROM GioHang WHERE idTaiKhoan = ?", new String[]{String.valueOf(userId)});
        int count = 0;
        if (cursor.moveToFirst()) { count = cursor.getInt(0); }
        cursor.close();
        return count;
    }

    public boolean updateCartQuantity(int cartId, int quantity) {
        SQLiteDatabase db = this.getWritableDatabase();
        if (quantity <= 0) {
            return db.delete("GioHang", "id = ?", new String[]{String.valueOf(cartId)}) > 0;
        }
        ContentValues values = new ContentValues();
        values.put("soLuong", quantity);
        return db.update("GioHang", values, "id = ?", new String[]{String.valueOf(cartId)}) > 0;
    }

    public long placeOrder(int userId, String date, double total, double ship, String status, String address, String sdt, String payment, List<GioHangModel> items) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put("idTaiKhoan", userId);
            values.put("ngayDat", date);
            values.put("tongTien", total);
            values.put("phiShip", ship);
            values.put("trangThai", status);
            values.put("diaChiGiao", address);
            values.put("soDienThoai", sdt);
            values.put("phuongThucThanhToan", payment);
            long orderId = db.insert("DonHang", null, values);

            if (orderId != -1) {
                for (GioHangModel item : items) {
                    ContentValues v2 = new ContentValues();
                    v2.put("idDonHang", orderId);
                    v2.put("idSanPham", item.getIdSanPham());
                    v2.put("soLuong", item.getSoLuong());
                    v2.put("gia", item.getGiaBan());
                    db.insert("ChiTietDonHang", null, v2);
                    db.execSQL("UPDATE SanPham SET tonKho = tonKho - ?, daBan = daBan + ? WHERE id = ?", new Object[]{item.getSoLuong(), item.getSoLuong(), item.getIdSanPham()});
                }
                db.delete("GioHang", "idTaiKhoan = ?", new String[]{String.valueOf(userId)});
                db.setTransactionSuccessful();
            }
            return orderId;
        } finally {
            db.endTransaction();
        }
    }

    public List<NhapHangModel> getAllNhapHang() {
        List<NhapHangModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM NhapHang ORDER BY id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                list.add(new NhapHangModel(cursor.getInt(0), cursor.getString(1), cursor.getString(2), cursor.getDouble(3), cursor.getString(4)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<ChiTietNhapHangModel> getChiTietNhapHang(int nhapId) {
        List<ChiTietNhapHangModel> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String sql = "SELECT ChiTietNhapHang.*, SanPham.ten, SanPham.hinhAnh, SanPham.donVi " +
                     "FROM ChiTietNhapHang JOIN SanPham ON ChiTietNhapHang.idSanPham = SanPham.id " +
                     "WHERE idNhapHang = ?";
        Cursor cursor = db.rawQuery(sql, new String[]{String.valueOf(nhapId)});
        if (cursor.moveToFirst()) {
            do {
                list.add(new ChiTietNhapHangModel(cursor.getInt(0), cursor.getInt(1), cursor.getInt(2), cursor.getString(5), cursor.getString(6), cursor.getInt(3), cursor.getDouble(4), cursor.getString(7)));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public long taoDonNhapHang(String nhaCC, String ngay, double tong, List<SanPhamModel> items) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues v = new ContentValues();
            v.put("nhaCungCap", nhaCC);
            v.put("ngayNhap", ngay);
            v.put("tongTien", tong);
            v.put("trangThai", "HOÀN THÀNH");
            long nhapId = db.insert("NhapHang", null, v);
            if (nhapId != -1) {
                for (SanPhamModel sp : items) {
                    ContentValues v2 = new ContentValues();
                    v2.put("idNhapHang", nhapId);
                    v2.put("idSanPham", sp.getId());
                    v2.put("soLuong", sp.getTonKho()); 
                    v2.put("giaNhap", sp.getGiaBan() * 0.7); 
                    db.insert("ChiTietNhapHang", null, v2);
                    db.execSQL("UPDATE SanPham SET tonKho = tonKho + ? WHERE id = ?", new Object[]{sp.getTonKho(), sp.getId()});
                }
                db.setTransactionSuccessful();
            }
            return nhapId;
        } finally {
            db.endTransaction();
        }
    }

    public Cursor getAccount(String user, String pass) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT id, vaiTro, hoTen, trangThai FROM TaiKhoan WHERE (tenDangNhap = ? OR soDienThoai = ?) AND matKhau = ?", new String[]{user, user, pass});
    }

    public int getTotalOrdersByUser(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM DonHang WHERE idTaiKhoan = ?", new String[]{String.valueOf(userId)});
        int count = 0;
        if (cursor.moveToFirst()) { count = cursor.getInt(0); }
        cursor.close();
        return count;
    }

    public double getTotalSpendingByUser(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(tongTien) FROM DonHang WHERE idTaiKhoan = ? AND trangThai = 'HOÀN THÀNH'", new String[]{String.valueOf(userId)});
        double total = 0;
        if (cursor.moveToFirst()) { total = cursor.getDouble(0); }
        cursor.close();
        return total;
    }

    public boolean updateUserStatus(int userId, int status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("trangThai", status);
        int rows = db.update("TaiKhoan", values, "id = ?", new String[]{String.valueOf(userId)});
        return rows > 0;
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 25) {
            db.execSQL("ALTER TABLE TaiKhoan ADD COLUMN tenNguoiNhan TEXT");
            db.execSQL("UPDATE TaiKhoan SET tenNguoiNhan = hoTen");
        }
    }
}
