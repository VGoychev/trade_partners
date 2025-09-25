package com.vgoychev.tradepartners.repository.local;

import com.vgoychev.tradepartners.data.model.Contragent;

import java.util.List;

public interface ContragentsRepositoryLocal {
    List<Contragent> getFavouriteContragents();
    void saveFavouriteContragent(Contragent contragent);
    void removeFavouriteContragent(Contragent contragent);
    void saveContragents(List<Contragent> contragents);
}
