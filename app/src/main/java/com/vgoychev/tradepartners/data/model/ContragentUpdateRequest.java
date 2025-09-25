package com.vgoychev.tradepartners.data.model;

import com.google.gson.annotations.SerializedName;

public class ContragentUpdateRequest {
    @SerializedName("contragent")
        private ContragentDTO contragentDTO;

    public ContragentUpdateRequest(ContragentDTO contragentDTO) {
        this.contragentDTO = contragentDTO;
    }

    public ContragentDTO getContragent() {
        return contragentDTO;
    }

    public void setContragent(ContragentDTO contragentDTO) {
        this.contragentDTO = contragentDTO;
    }
} 