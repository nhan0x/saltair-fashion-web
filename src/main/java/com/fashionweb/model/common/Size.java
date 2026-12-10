package com.fashionweb.model.common;

import java.util.Date;

/** Một dòng của bảng sizes; sortOrder giữ thứ tự S, M, L, XL khi hiển thị. */
public class Size {

    // ----- Cột trong bảng CSDL -----
    private int id;
    private String name;
    private int sortOrder;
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

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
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
