package com.stockly.api.dto;

import jakarta.validation.constraints.NotNull;

public class StockRequest {

    @NotNull
    private Integer change;

    public Integer getChange() {
        return change;
    }

    public void setChange(Integer change) {
        this.change = change;
    }
}
