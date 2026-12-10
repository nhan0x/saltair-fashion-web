package com.fashionweb.model.common;

import java.util.Date;

/** Một dòng của bảng colors: tên màu, mã (dùng trên URL bộ lọc) và mã hex để vẽ ô màu. */
public class Color {

    // ----- Cột trong bảng CSDL -----
    private int id;
    private String name;
    private String code;
    private String hexCode;
    private boolean deleted;
    private Date deletedAt;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getHexCode() {
        return hexCode;
    }

    public void setHexCode(String hexCode) {
        this.hexCode = hexCode;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
    }

    public Date getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(Date deletedAt) {
        this.deletedAt = deletedAt;
    }
}
