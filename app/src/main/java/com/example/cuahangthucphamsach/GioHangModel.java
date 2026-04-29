package com.example.cuahangthucphamsach;

import java.io.Serializable;

public class GioHangModel implements Serializable {
    private int id;
    private int idTaiKhoan;
    private int idSanPham;
    private int soLuong;
    private String tenSanPham;
    private double giaBan;
    private String hinhAnh;
    private String donVi;
    private int tonKho;

    public GioHangModel(int id, int idTaiKhoan, int idSanPham, String tenSanPham, double giaBan, String hinhAnh, String donVi, int soLuong, int tonKho) {
        this.id = id;
        this.idTaiKhoan = idTaiKhoan;
        this.idSanPham = idSanPham;
        this.tenSanPham = tenSanPham;
        this.giaBan = giaBan;
        this.hinhAnh = hinhAnh;
        this.donVi = donVi;
        this.soLuong = soLuong;
        this.tonKho = tonKho;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdTaiKhoan() {
        return idTaiKhoan;
    }

    public void setIdTaiKhoan(int idTaiKhoan) {
        this.idTaiKhoan = idTaiKhoan;
    }

    public int getIdSanPham() {
        return idSanPham;
    }

    public void setIdSanPham(int idSanPham) {
        this.idSanPham = idSanPham;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public String getTenSanPham() {
        return tenSanPham;
    }

    public void setTenSanPham(String tenSanPham) {
        this.tenSanPham = tenSanPham;
    }

    public double getGiaBan() {
        return giaBan;
    }

    public void setGiaBan(double giaBan) {
        this.giaBan = giaBan;
    }

    public String getHinhAnh() {
        return hinhAnh;
    }

    public void setHinhAnh(String hinhAnh) {
        this.hinhAnh = hinhAnh;
    }

    public String getDonVi() {
        return donVi;
    }

    public void setDonVi(String donVi) {
        this.donVi = donVi;
    }

    public int getTonKho() {
        return tonKho;
    }

    public void setTonKho(int tonKho) {
        this.tonKho = tonKho;
    }
}
