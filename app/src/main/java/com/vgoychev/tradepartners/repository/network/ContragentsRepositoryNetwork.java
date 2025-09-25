package com.vgoychev.tradepartners.repository.network;

import com.vgoychev.tradepartners.data.model.ContragentDTO;
import com.vgoychev.tradepartners.data.model.ContragentUpdateRequest;

import java.util.List;

import retrofit2.Call;

public interface ContragentsRepositoryNetwork {
    Call<List<ContragentDTO>> getContragents();
    Call<Void> updateContragent(ContragentUpdateRequest request);
}
