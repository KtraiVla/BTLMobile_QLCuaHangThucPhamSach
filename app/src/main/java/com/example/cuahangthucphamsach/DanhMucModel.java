package com.example.cuahangthucphamsach;

public class DanhMucModel {
    private int id;
    private String ten;
    private String moTa;
    private String bieuTuong; // Tên drawable (ví dụ: "ic_raucu")
    private String hinhAnh;
    private int hienThi;

    public DanhMucModel(int id, String ten, String moTa, String bieuTuong, String hinhAnh, int hienThi) {
        this.id = id;
        this.ten = ten;
        this.moTa = moTa;
        this.bieuTuong = bieuTuong;
        this.hinhAnh = hinhAnh;
        this.hienThi = hienThi;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
    public String getBieuTuong() { return bieuTuong; }
    public void setBieuTuong(String bieuTuong) { this.bieuTuong = bieuTuong; }
    public String getHinhAnh() { return hinhAnh; }
    public void setHinhAnh(String hinhAnh) { this.hinhAnh = hinhAnh; }
    public int getHienThi() { return hienThi; }
    public void setHienThi(int hienThi) { this.hienThi = hienThi; }
}
