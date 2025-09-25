package com.vgoychev.tradepartners.repository.local;

import android.content.Context;

import com.vgoychev.tradepartners.data.local.RoomDatabase;
import com.vgoychev.tradepartners.data.local.dao.ContragentDao;
import com.vgoychev.tradepartners.data.model.Contragent;

import java.util.Collections;
import java.util.List;

public class ContragentsRepositoryLocalImpl implements ContragentsRepositoryLocal {
    private final ContragentDao contragentDao;

    public ContragentsRepositoryLocalImpl(ContragentDao contragentDao) {
        this.contragentDao = contragentDao;
    }

    @Override
    public List<Contragent> getFavouriteContragents() {
        return contragentDao.getFavorites();
    }

    @Override
    public void saveFavouriteContragent(Contragent contragent) {
            contragent.setNeedsSync(true);
            contragent.setFavourite(true);
            contragentDao.insert(contragent);
    }

    @Override
    public void removeFavouriteContragent(Contragent contragent) {
        contragent.setFavourite(false);
        contragent.setNeedsSync(true);
        contragentDao.insert(contragent);
    }

    @Override
    public void saveContragents(List<Contragent> contragents) {
        contragentDao.insertOrUpdate(contragents);
    }
}
