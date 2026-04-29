package com.example.cuahangthucphamsach;

import java.io.Serializable;

public class NhapHangModel implements Serializable {
    private int id;
    private String nhaCungCap;
    private String ngayNhap;
    private double tongTien;
    private String trangThai;
    private int soLuongSanPham;

    public NhapHangModel(int id, String nhaCungCap, String ngayNhap, double tongTien, String trangThai) {
        this.id = id;
        this.nhaCungCap = nhaCungCap;
        this.ngayNhap = ngayNhap;
        this.tongTien = tongTien;
        this.trangThai = trangThai;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNhaCungCap() { return nhaCungCap; }
    public void setNhaCungCap(String nhaCungCap) { this.nhaCungCap = nhaCungCap; }

    public String getNgayNhap() { return ngayNhap; }
    public void setNgayNhap(String ngayNhap) { this.ngayNhap = ngayNhap; }

    public double getTongTien() { return tongTien; }
    public void setTongTien(double tongTien) { this.tongTien = tongTien; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public int getSoLuongSanPham() { return soLuongSanPham; }
    public void setSoLuongSanPham(int soLuongSanPham) { this.soLuongSanPham = soLuongSanPham; }
}
