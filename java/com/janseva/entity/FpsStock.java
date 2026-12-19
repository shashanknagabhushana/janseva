package com.janseva.entity;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "fps_stock")
public class FpsStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "stock_id")
    private Integer stockId;

    @Column(name = "fps_user_id")
    private Integer fpsUserId;

    @Column(name = "rice_qty", precision = 10, scale = 2)
    private BigDecimal riceQty;

    @Column(name = "wheat_qty", precision = 10, scale = 2)
    private BigDecimal wheatQty;

    @Column(name = "sugar_qty", precision = 10, scale = 2)
    private BigDecimal sugarQty;

    @Column(name = "kerosene_qty", precision = 10, scale = 2)
    private BigDecimal keroseneQty;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    public Integer getStockId() {
        return stockId;
    }

    public void setStockId(Integer stockId) {
        this.stockId = stockId;
    }

    public Integer getFpsUserId() {
        return fpsUserId;
    }

    public void setFpsUserId(Integer fpsUserId) {
        this.fpsUserId = fpsUserId;
    }

    public BigDecimal getRiceQty() {
        return riceQty;
    }

    public void setRiceQty(BigDecimal riceQty) {
        this.riceQty = riceQty;
    }

    public BigDecimal getWheatQty() {
        return wheatQty;
    }

    public void setWheatQty(BigDecimal wheatQty) {
        this.wheatQty = wheatQty;
    }

    public BigDecimal getSugarQty() {
        return sugarQty;
    }

    public void setSugarQty(BigDecimal sugarQty) {
        this.sugarQty = sugarQty;
    }

    public BigDecimal getKeroseneQty() {
        return keroseneQty;
    }

    public void setKeroseneQty(BigDecimal keroseneQty) {
        this.keroseneQty = keroseneQty;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
