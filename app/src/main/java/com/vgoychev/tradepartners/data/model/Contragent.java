package com.vgoychev.tradepartners.data.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "contragents")
public class Contragent {
    @ColumnInfo(name = "id")
    @PrimaryKey
    private Long id;
    @ColumnInfo(name = "address")
    private String address;
    @ColumnInfo(name = "bulstat")
    private String bulstat;
    @ColumnInfo(name = "email")
    private String email;
    @ColumnInfo(name = "name")
    private String name;
    @ColumnInfo(name = "phone")
    private String phone;
    @ColumnInfo(name = "is_favourite")
    private boolean isFavourite;
    @ColumnInfo(name = "needs_sync")
    private boolean needsSync;

    public Contragent() {}

    public Contragent(String address, String bulstat, String email, Long id, String name, String phone, boolean isFavourite) {
        this.address = address;
        this.bulstat = bulstat;
        this.email = email;
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.isFavourite = isFavourite;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getBulstat() {
        return bulstat;
    }

    public void setBulstat(String bulstat) {
        this.bulstat = bulstat;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public boolean isFavourite() {
        return isFavourite;
    }

    public void setFavourite(boolean favourite) {
        isFavourite = favourite;
    }

    public boolean isNeedsSync() {
        return needsSync;
    }

    public void setNeedsSync(boolean needsSync) {
        this.needsSync = needsSync;
    }
}
