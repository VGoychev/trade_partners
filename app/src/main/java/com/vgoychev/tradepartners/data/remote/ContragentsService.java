package com.vgoychev.tradepartners.data.remote;

import com.vgoychev.tradepartners.data.model.ContragentDTO;
import com.vgoychev.tradepartners.data.model.ContragentUpdateRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface ContragentsService {
    @POST("GetContragents")
    Call<List<ContragentDTO>> getContragents();

    @POST("UpdateContragents")
    Call<Void> updateContragent(@Body ContragentUpdateRequest request);
}
