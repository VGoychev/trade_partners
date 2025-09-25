package com.vgoychev.tradepartners.repository;

import com.vgoychev.tradepartners.data.model.Contragent;
import com.vgoychev.tradepartners.data.model.ContragentDTO;
import com.vgoychev.tradepartners.data.model.ContragentUpdateRequest;

import java.util.List;

import retrofit2.Call;

public interface ContragentsRepository {
    Call<List<ContragentDTO>> getContragentsRemote();
    Call<Void> updateContragentRemote(ContragentUpdateRequest request);

    List<Contragent> getFavouriteContragentsLocal();
    void saveFavouriteContragentLocal(Contragent contragent);
    void removeFavouriteContragentLocal(Contragent contragent);
    void saveContragentsLocal(List<Contragent> contragents);
}
