package com.vgoychev.tradepartners.data.local.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.vgoychev.tradepartners.data.model.Contragent;

import java.util.List;

@Dao
public interface ContragentDao {
    @Query("SELECT * FROM contragents WHERE is_favourite = 1")
    List<Contragent> getFavorites();

    @Query("SELECT * FROM contragents WHERE needs_sync = 1")
    List<Contragent> getPendingSync();

    @Update
    void update(Contragent contragent);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Contragent contragent);

    @Query("UPDATE contragents SET needs_sync = 0 WHERE id = :id")
    void markSynced(Long id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdate(List<Contragent> contragents);

}
