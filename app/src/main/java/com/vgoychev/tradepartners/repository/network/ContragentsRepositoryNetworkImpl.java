package com.vgoychev.tradepartners.repository.network;

import com.vgoychev.tradepartners.data.model.ContragentDTO;
import com.vgoychev.tradepartners.data.model.ContragentUpdateRequest;
import com.vgoychev.tradepartners.data.remote.ApiClient;
import com.vgoychev.tradepartners.data.remote.ContragentsService;

import java.util.List;

import retrofit2.Call;

public class ContragentsRepositoryNetworkImpl implements ContragentsRepositoryNetwork {
    private final ContragentsService contragentsService;

    public ContragentsRepositoryNetworkImpl() {
        this.contragentsService = ApiClient.getClient().create(ContragentsService.class);
    }

    @Override
    public Call<List<ContragentDTO>> getContragents() {
        return contragentsService.getContragents();
    }

    @Override
    public Call<Void> updateContragent(ContragentUpdateRequest request) {
        return contragentsService.updateContragent(request);
    }
}
