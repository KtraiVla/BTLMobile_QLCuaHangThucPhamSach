package com.example.cuahangthucphamsach;

public class ChiTietDonHangModel_User {
    private int id;
    private int idDonHang;
    private int idSanPham;
    private String tenSanPham;
    private String hinhAnh;
    private int soLuong;
    private double gia;

    public ChiTietDonHangModel_User(int id, int idDonHang, int idSanPham, String tenSanPham, String hinhAnh, int soLuong, double gia) {
        this.id = id;
        this.idDonHang = idDonHang;
        this.idSanPham = idSanPham;
        this.tenSanPham = tenSanPham;
        this.hinhAnh = hinhAnh;
        this.soLuong = soLuong;
        this.gia = gia;
    }

    public int getId() { return id; }
    public int getIdDonHang() { return idDonHang; }
    public int getIdSanPham() { return idSanPham; }
    public String getTenSanPham() { return tenSanPham; }
    public String getHinhAnh() { return hinhAnh; }
    public int getSoLuong() { return soLuong; }
    public double getGia() { return gia; }
}
