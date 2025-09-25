package com.vgoychev.tradepartners.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.MutableLiveData;

import com.vgoychev.tradepartners.data.local.RoomDatabase;
import com.vgoychev.tradepartners.data.model.Contragent;
import com.vgoychev.tradepartners.data.model.ContragentDTO;
import com.vgoychev.tradepartners.data.model.ContragentUpdateRequest;
import com.vgoychev.tradepartners.data.model.mapper.ContragentMapper;
import com.vgoychev.tradepartners.repository.ContragentsRepository;
import com.vgoychev.tradepartners.repository.ContragentsRepositoryImpl;
import com.vgoychev.tradepartners.repository.local.ContragentsRepositoryLocal;
import com.vgoychev.tradepartners.repository.local.ContragentsRepositoryLocalImpl;
import com.vgoychev.tradepartners.repository.network.ContragentsRepositoryNetwork;
import com.vgoychev.tradepartners.repository.network.ContragentsRepositoryNetworkImpl;
import com.vgoychev.tradepartners.utils.SingleLiveEvent;
import com.vgoychev.tradepartners.utils.network.NetworkUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ContragentsViewModel extends AndroidViewModel {
    private final ContragentsRepositoryNetwork networkRepo;
    private final ContragentsRepositoryLocal localRepo;
    private final ContragentsRepository contragentsRepository;
    private final MutableLiveData<List<Contragent>> favouriteContragents = new MutableLiveData<>();
    private final MutableLiveData<List<Contragent>> contragents = new MutableLiveData<>();
    private final SingleLiveEvent<String> error = new SingleLiveEvent<>();
    private final SingleLiveEvent<Boolean> updateSuccess = new SingleLiveEvent<>();
    private final RoomDatabase db;

    public ContragentsViewModel(@NonNull Application application) {
        super(application);
        this.db = RoomDatabase.getInstance(getApplication());
        this.networkRepo = new ContragentsRepositoryNetworkImpl();
        this.localRepo = new ContragentsRepositoryLocalImpl(db.contragentDao());
        this.contragentsRepository = new ContragentsRepositoryImpl(networkRepo, localRepo);
    }

    public MutableLiveData<List<Contragent>> getContragents() {
        return contragents;
    }

    public SingleLiveEvent<String> getError() {
        return error;
    }

    public MutableLiveData<List<Contragent>> getFavouriteContragentsLiveData() {
        if (favouriteContragents.getValue() == null) {
            loadFavouritesOffline();
        }
        return favouriteContragents;
    }

    public SingleLiveEvent<Boolean> getUpdateSuccess() {
        return updateSuccess;
    }

    public void fetchContragents() {
        if (NetworkUtils.isConnected(getApplication())) {
            contragentsRepository.getContragentsRemote().enqueue(new Callback<List<ContragentDTO>>() {
                @Override
                public void onResponse(Call<List<ContragentDTO>> call, Response<List<ContragentDTO>> response) {
                    if (response.isSuccessful() && response.body() != null) {
                        List<Contragent> apiList = ContragentMapper.toModelList(response.body());

                        Executors.newSingleThreadExecutor().execute(() -> {
                            List<Contragent> localFavourites = contragentsRepository.getFavouriteContragentsLocal();


                            for (Contragent contragent : apiList) {
                                for (Contragent fav : localFavourites) {
                                    if (contragent.getId().equals(fav.getId())) {
                                        contragent.setFavourite(true);
                                        break;
                                    }
                                }
                            }


                            contragentsRepository.saveContragentsLocal(apiList);


                            contragents.postValue(apiList);
                            updateFavouritesFromList(apiList);
                        });
                    } else {
                        error.postValue("Failed to fetch from API");
                    }
                }

                @Override
                public void onFailure(Call<List<ContragentDTO>> call, Throwable t) {
                    error.postValue("Failed to fetch from API");
                }
            });
        } else {

            // Offline: load only favorites from local DB
            loadFavouritesOffline();
        }
    }

    private void updateFavouritesFromList(List<Contragent> allContragents) {
        List<Contragent> favourites = new ArrayList<>();
        for (Contragent contragent : allContragents) {
            if (contragent.isFavourite()) {
                favourites.add(contragent);
            }
        }
        favouriteContragents.postValue(favourites);
    }

    private void loadFavouritesOffline() {
        Executors.newSingleThreadExecutor().execute(() -> {
            List<Contragent> localFavourites = contragentsRepository.getFavouriteContragentsLocal();
            favouriteContragents.postValue(localFavourites);


            if (contragents.getValue() == null || contragents.getValue().isEmpty()) {
                contragents.postValue(localFavourites);
            }
        });
    }

    public void toggleFavourite(Contragent contragent) {
        Executors.newSingleThreadExecutor().execute(() -> {
            if (contragent.isFavourite()) {
                contragentsRepository.saveFavouriteContragentLocal(contragent);
            } else {
                contragentsRepository.removeFavouriteContragentLocal(contragent);
            }


            List<Contragent> currentFavourites = favouriteContragents.getValue();
            if (currentFavourites != null) {
                List<Contragent> updated = new ArrayList<>(currentFavourites);
                if (contragent.isFavourite()) {

                    boolean exists = false;
                    for (Contragent existing : updated) {
                        if (existing.getId().equals(contragent.getId())) {
                            exists = true;
                            break;
                        }
                    }
                    if (!exists) {
                        updated.add(contragent);
                    }
                } else {
                    updated.removeIf(c -> c.getId().equals(contragent.getId()));
                }
                favouriteContragents.postValue(updated);
            }


            List<Contragent> all = contragents.getValue();
            if (all != null) {
                List<Contragent> updatedAll = new ArrayList<>(all);
                for (int i = 0; i < updatedAll.size(); i++) {
                    if (updatedAll.get(i).getId().equals(contragent.getId())) {
                        updatedAll.set(i, contragent);
                        break;
                    }
                }
                contragents.postValue(updatedAll);
            }
        });
    }

    public void updateContragent(Contragent contragent) {

        List<Contragent> currentList = contragents.getValue();
        List<Contragent> backupList = currentList != null ? new ArrayList<>(currentList) : null;
        List<Contragent> currentFavourites = favouriteContragents.getValue();
        List<Contragent> backupFavourites = currentFavourites != null ? new ArrayList<>(currentFavourites) : null;


        updateContragentInLists(contragent);


        ContragentDTO contragentDTO = ContragentMapper.toDTO(contragent);
        ContragentUpdateRequest request = new ContragentUpdateRequest(contragentDTO);

        contragentsRepository.updateContragentRemote(request).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(@NonNull Call<Void> call, @NonNull Response<Void> response) {
                if (response.isSuccessful()) {
                    updateSuccess.postValue(true);


                    Executors.newSingleThreadExecutor().execute(() -> {

                        if (contragent.isFavourite()) {
                            contragentsRepository.saveFavouriteContragentLocal(contragent);
                        }

                        List<Contragent> localFavourites = contragentsRepository.getFavouriteContragentsLocal();
                        favouriteContragents.postValue(localFavourites);
                    });
                } else {
                    error.postValue("Failed to update contragent: " + response.message());

                    rollbackChanges(backupList, backupFavourites);
                }
            }

            @Override
            public void onFailure(@NonNull Call<Void> call, @NonNull Throwable t) {
                error.postValue("Error updating contragent: " + t.getMessage());

                rollbackChanges(backupList, backupFavourites);
            }
        });
    }

    private void updateContragentInLists(Contragent updatedContragent) {

        List<Contragent> currentList = contragents.getValue();
        if (currentList != null) {
            List<Contragent> updatedList = new ArrayList<>(currentList);
            for (int i = 0; i < updatedList.size(); i++) {
                if (updatedList.get(i).getId().equals(updatedContragent.getId())) {
                    updatedList.set(i, updatedContragent);
                    break;
                }
            }
            contragents.postValue(updatedList);
        }


        List<Contragent> favourites = favouriteContragents.getValue();
        if (favourites != null) {
            List<Contragent> updatedFavourites = new ArrayList<>(favourites);
            boolean found = false;

            for (int i = 0; i < updatedFavourites.size(); i++) {
                if (updatedFavourites.get(i).getId().equals(updatedContragent.getId())) {
                    updatedFavourites.set(i, updatedContragent);
                    found = true;
                    break;
                }
            }


            if (found) {
                favouriteContragents.postValue(updatedFavourites);
            }
        }
    }

    private void rollbackChanges(List<Contragent> backupList, List<Contragent> backupFavourites) {
        if (backupList != null) {
            contragents.postValue(backupList);
        }
        if (backupFavourites != null) {
            favouriteContragents.postValue(backupFavourites);
        }
    }
}