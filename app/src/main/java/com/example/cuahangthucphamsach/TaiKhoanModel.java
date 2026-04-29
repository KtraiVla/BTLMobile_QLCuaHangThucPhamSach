package com.example.cuahangthucphamsach;

public class TaiKhoanModel {
    private int id;
    private String tenDangNhap;
    private String matKhau;
    private String hoTen;
    private String soDienThoai;
    private String diaChi;
    private String vaiTro;
    private int trangThai; // 1: Hoạt động, 0: Bị khóa

    public TaiKhoanModel(int id, String tenDangNhap, String matKhau, String hoTen, String soDienThoai, String diaChi, String vaiTro, int trangThai) {
        this.id = id;
        this.tenDangNhap = tenDangNhap;
        this.matKhau = matKhau;
        this.hoTen = hoTen;
        this.soDienThoai = soDienThoai;
        this.diaChi = diaChi;
        this.vaiTro = vaiTro;
        this.trangThai = trangThai;
    }

    public int getId() { return id; }
    public String getTenDangNhap() { return tenDangNhap; }
    public String getMatKhau() { return matKhau; }
    public String getHoTen() { return hoTen; }
    public String getSoDienThoai() { return soDienThoai; }
    public String getDiaChi() { return diaChi; }
    public String getVaiTro() { return vaiTro; }
    public int getTrangThai() { return trangThai; }
    public void setTrangThai(int trangThai) { this.trangThai = trangThai; }
}
