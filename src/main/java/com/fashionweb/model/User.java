package com.fashionweb.model;

import java.util.Date;
import com.fashionweb.constant.Role;

/**
 * Một dòng của bảng users. Cố ý không có trường mật khẩu: mật khẩu băm chỉ đọc riêng khi đăng nhập, không bao giờ
 * nằm trong đối tượng lưu vào session hay đưa sang JSP.
 */
public class User {

    // ----- Cột trong bảng CSDL -----
    private int id;
    private String email;
    private String fullName;
    private String phone;
    private Role role;
    private Date createdAt;
    private Date updatedAt;

    // ----- Chỉ dùng để hiển thị trên giao diện, KHÔNG có cột trong CSDL -----
    private int orderCount;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public int getOrderCount() {
        return orderCount;
    }

    public void setOrderCount(int orderCount) {
        this.orderCount = orderCount;
    }
}
