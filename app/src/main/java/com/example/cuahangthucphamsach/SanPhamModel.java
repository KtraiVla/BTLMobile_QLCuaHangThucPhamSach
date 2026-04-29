package com.example.cuahangthucphamsach;

import java.io.Serializable;

public class SanPhamModel implements Serializable {
    private int id;
    private String ten;
    private String moTa;
    private int idDanhMuc;
    private String tenDanhMuc;
    private String donVi;
    private double giaBan;
    private double giaCu;
    private int tonKho;
    private int daBan; // Số lượng đã bán
    private String hinhAnh;
    private String maLo;
    private String nhaCungCap;
    private String vungCanhTac;
    private String ngayNhap;
    private String hanSuDung;
    private int hienThi;
    private int isFlashSale;

    public SanPhamModel(int id, String ten, String moTa, int idDanhMuc, String tenDanhMuc, String donVi,
                        double giaBan, double giaCu, int tonKho, int daBan, String hinhAnh, String maLo,
                        String nhaCungCap, String vungCanhTac, String ngayNhap,
                        String hanSuDung, int hienThi, int isFlashSale) {
        this.id = id;
        this.ten = ten;
        this.moTa = moTa;
        this.idDanhMuc = idDanhMuc;
        this.tenDanhMuc = tenDanhMuc;
        this.donVi = donVi;
        this.giaBan = giaBan;
        this.giaCu = giaCu;
        this.tonKho = tonKho;
        this.daBan = daBan;
        this.hinhAnh = hinhAnh;
        this.maLo = maLo;
        this.nhaCungCap = nhaCungCap;
        this.vungCanhTac = vungCanhTac;
        this.ngayNhap = ngayNhap;
        this.hanSuDung = hanSuDung;
        this.hienThi = hienThi;
        this.isFlashSale = isFlashSale;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }

    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }

    public int getIdDanhMuc() { return idDanhMuc; }
    public void setIdDanhMuc(int idDanhMuc) { this.idDanhMuc = idDanhMuc; }

    public String getTenDanhMuc() { return tenDanhMuc; }
    public void setTenDanhMuc(String tenDanhMuc) { this.tenDanhMuc = tenDanhMuc; }

    public String getDonVi() { return donVi; }
    public void setDonVi(String donVi) { this.donVi = donVi; }

    public double getGiaBan() { return giaBan; }
    public void setGiaBan(double giaBan) { this.giaBan = giaBan; }

    public double getGiaCu() { return giaCu; }
    public void setGiaCu(double giaCu) { this.giaCu = giaCu; }

    public int getTonKho() { return tonKho; }
    public void setTonKho(int tonKho) { this.tonKho = tonKho; }

    public int getDaBan() { return daBan; }
    public void setDaBan(int daBan) { this.daBan = daBan; }

    public String getHinhAnh() { return hinhAnh; }
    public void setHinhAnh(String hinhAnh) { this.hinhAnh = hinhAnh; }

    public String getMaLo() { return maLo; }
    public void setMaLo(String maLo) { this.maLo = maLo; }

    public String getNhaCungCap() { return nhaCungCap; }
    public void setNhaCungCap(String nhaCungCap) { this.nhaCungCap = nhaCungCap; }

    public String getVungCanhTac() { return vungCanhTac; }
    public void setVungCanhTac(String vungCanhTac) { this.vungCanhTac = vungCanhTac; }

    public String getNgayNhap() { return ngayNhap; }
    public void setNgayNhap(String ngayNhap) { this.ngayNhap = ngayNhap; }

    public String getHanSuDung() { return hanSuDung; }
    public void setHanSuDung(String hanSuDung) { this.hanSuDung = hanSuDung; }

    public int getHienThi() { return hienThi; }
    public void setHienThi(int hienThi) { this.hienThi = hienThi; }

    public int getIsFlashSale() { return isFlashSale; }
    public void setIsFlashSale(int isFlashSale) { this.isFlashSale = isFlashSale; }
}
