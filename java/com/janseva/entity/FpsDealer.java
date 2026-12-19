package com.janseva.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name = "fps_dealers")
public class FpsDealer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "fps_id")
    private Integer fpsId;

    @Column(name = "user_id")
    private Integer userId;

    @Column(name = "shop_name", length = 100)
    private String shopName;

    @Column(name = "shop_address", columnDefinition = "MEDIUMTEXT")
    private String shopAddress;

    @Column(name = "district", length = 50)
    private String district;

    @Column(name = "license_no", length = 50)
    private String licenseNo;

    public Integer getFpsId() {
        return fpsId;
    }

    public void setFpsId(Integer fpsId) {
        this.fpsId = fpsId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getShopName() {
        return shopName;
    }

    public void setShopName(String shopName) {
        this.shopName = shopName;
    }

    public String getShopAddress() {
        return shopAddress;
    }

    public void setShopAddress(String shopAddress) {
        this.shopAddress = shopAddress;
    }

    public String getDistrict() {
        return district;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public String getLicenseNo() {
        return licenseNo;
    }

    public void setLicenseNo(String licenseNo) {
        this.licenseNo = licenseNo;
    }
}
