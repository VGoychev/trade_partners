package com.vgoychev.tradepartners.repository;

import com.vgoychev.tradepartners.data.model.Contragent;
import com.vgoychev.tradepartners.data.model.ContragentDTO;
import com.vgoychev.tradepartners.data.model.ContragentUpdateRequest;
import com.vgoychev.tradepartners.repository.local.ContragentsRepositoryLocal;
import com.vgoychev.tradepartners.repository.network.ContragentsRepositoryNetwork;

import java.util.Collections;
import java.util.List;

import retrofit2.Call;

public class ContragentsRepositoryImpl implements ContragentsRepository {
    private final ContragentsRepositoryNetwork networkRepo;
    private final ContragentsRepositoryLocal localRepo;

    public ContragentsRepositoryImpl(ContragentsRepositoryNetwork networkRepo,
                                     ContragentsRepositoryLocal localRepo) {
        this.networkRepo = networkRepo;
        this.localRepo = localRepo;
    }

    @Override
    public Call<List<ContragentDTO>> getContragentsRemote() {
        return networkRepo.getContragents();
    }

    @Override
    public Call<Void> updateContragentRemote(ContragentUpdateRequest request) {
        return networkRepo.updateContragent(request);
    }

    @Override
    public List<Contragent> getFavouriteContragentsLocal() {
        return localRepo.getFavouriteContragents();
    }


    @Override
    public void saveFavouriteContragentLocal(Contragent contragent) {
        localRepo.saveFavouriteContragent(contragent);
    }

    @Override
    public void removeFavouriteContragentLocal(Contragent contragent) {
        localRepo.removeFavouriteContragent(contragent);
    }

    @Override
    public void saveContragentsLocal(List<Contragent> contragents) {
        localRepo.saveContragents(contragents);
    }
}
