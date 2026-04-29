package com.example.cuahangthucphamsach;

public class DonHangModel {
    private int id;
    private int idTaiKhoan;
    private String ngayDat;
    private double tongTien;
    private double phiShip;
    private String trangThai;
    private String diaChiGiao;
    private String soDienThoai;
    private String phuongThucThanhToan;
    private String tenSanPhamDauTien; 
    private String hinhAnhSanPhamDauTien;
    private String tenKhachHang;
    private int soLuongMon;

    public DonHangModel(int id, int idTaiKhoan, String ngayDat, double tongTien, double phiShip, String trangThai, String diaChiGiao, String soDienThoai, String phuongThucThanhToan, String tenSanPhamDauTien, String hinhAnhSanPhamDauTien) {
        this.id = id;
        this.idTaiKhoan = idTaiKhoan;
        this.ngayDat = ngayDat;
        this.tongTien = tongTien;
        this.phiShip = phiShip;
        this.trangThai = trangThai;
        this.diaChiGiao = diaChiGiao;
        this.soDienThoai = soDienThoai;
        this.phuongThucThanhToan = phuongThucThanhToan;
        this.tenSanPhamDauTien = tenSanPhamDauTien;
        this.hinhAnhSanPhamDauTien = hinhAnhSanPhamDauTien;
    }

    public int getId() { return id; }
    public String getNgayDat() { return ngayDat; }
    public double getTongTien() { return tongTien; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
    public String getTenSanPhamDauTien() { return tenSanPhamDauTien; }
    public String getHinhAnhSanPhamDauTien() { return hinhAnhSanPhamDauTien; }
    
    public void setTenSanPham(String ten) { this.tenSanPhamDauTien = ten; }
    public void setHinhAnh(String hinh) { this.hinhAnhSanPhamDauTien = hinh; }

    public String getTenKhachHang() { return tenKhachHang; }
    public void setTenKhachHang(String tenKhachHang) { this.tenKhachHang = tenKhachHang; }
    
    public int getSoLuongMon() { return soLuongMon; }
    public void setSoLuongMon(int soLuongMon) { this.soLuongMon = soLuongMon; }

    public int getIdTaiKhoan() { return idTaiKhoan; }
    public double getPhiShip() { return phiShip; }
    public String getDiaChiGiao() { return diaChiGiao; }
    public String getSoDienThoai() { return soDienThoai; }
    public String getPhuongThucThanhToan() { return phuongThucThanhToan; }
}
