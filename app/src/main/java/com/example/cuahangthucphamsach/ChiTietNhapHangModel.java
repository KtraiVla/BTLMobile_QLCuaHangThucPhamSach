package com.example.cuahangthucphamsach;

import java.io.Serializable;

public class ChiTietNhapHangModel implements Serializable {
    private int id;
    private int idNhapHang;
    private int idSanPham;
    private String tenSanPham;
    private String hinhAnh;
    private int soLuong;
    private double giaNhap;
    private String donVi;

    public ChiTietNhapHangModel(int id, int idNhapHang, int idSanPham, String tenSanPham, String hinhAnh, int soLuong, double giaNhap, String donVi) {
        this.id = id;
        this.idNhapHang = idNhapHang;
        this.idSanPham = idSanPham;
        this.tenSanPham = tenSanPham;
        this.hinhAnh = hinhAnh;
        this.soLuong = soLuong;
        this.giaNhap = giaNhap;
        this.donVi = donVi;
    }

    public int getId() { return id; }
    public int getIdNhapHang() { return idNhapHang; }
    public int getIdSanPham() { return idSanPham; }
    public String getTenSanPham() { return tenSanPham; }
    public String getHinhAnh() { return hinhAnh; }
    public int getSoLuong() { return soLuong; }
    public double getGiaNhap() { return giaNhap; }
    public String getDonVi() { return donVi; }
}
