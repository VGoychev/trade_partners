package com.vgoychev.tradepartners.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;

import com.vgoychev.tradepartners.data.local.dao.ContragentDao;
import com.vgoychev.tradepartners.data.model.Contragent;

@Database(entities = {Contragent.class}, version = 1)
public abstract class RoomDatabase extends androidx.room.RoomDatabase {
    public abstract ContragentDao contragentDao();
    private static RoomDatabase INSTANCE;

    public static RoomDatabase getInstance(Context context) {
        if(INSTANCE == null){
            INSTANCE = Room.databaseBuilder(context.getApplicationContext(), RoomDatabase.class, "trade_partners")
                    .allowMainThreadQueries()
                    .build();
        }
        return INSTANCE;
    }
}
