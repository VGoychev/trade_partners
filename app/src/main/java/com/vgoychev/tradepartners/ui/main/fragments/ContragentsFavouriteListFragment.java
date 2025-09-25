package com.vgoychev.tradepartners.ui.main.fragments;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.vgoychev.tradepartners.R;
import com.vgoychev.tradepartners.ui.details.ContragentDetailsActivity;
import com.vgoychev.tradepartners.ui.details.EditContragentDialog;
import com.vgoychev.tradepartners.ui.adapter.ContragentsAdapter;
import com.vgoychev.tradepartners.viewmodel.ContragentsViewModel;


public class ContragentsFavouriteListFragment extends Fragment implements EditContragentDialog.OnContragentUpdatedListener {

    private ContragentsViewModel viewModel;
    private ContragentsAdapter adapter;
    private RecyclerView recyclerView;
    private TextView textViewEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_contragents_favourite_list, container, false);
        textViewEmpty = view.findViewById(R.id.textViewEmpty);
        setupRecyclerView(view);
        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(ContragentsViewModel.class);

        viewModel.getFavouriteContragentsLiveData().observe(getViewLifecycleOwner(), favourites -> {
            adapter.setContragents(favourites);

            if (favourites == null || favourites.isEmpty()) {
                textViewEmpty.setVisibility(View.VISIBLE);
                recyclerView.setVisibility(View.GONE);
            } else {
                textViewEmpty.setVisibility(View.GONE);
                recyclerView.setVisibility(View.VISIBLE);
            }
        });

        viewModel.fetchContragents();
    }

    private void setupRecyclerView(View view) {
        recyclerView = view.findViewById(R.id.recyclerView);
        adapter = new ContragentsAdapter();
        recyclerView.setAdapter(adapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        adapter.setOnContragentClickListener(contragent -> {
            Intent intent = new Intent(requireContext(), ContragentDetailsActivity.class);
            intent.putExtra(ContragentDetailsActivity.EXTRA_ID, contragent.getId());
            intent.putExtra(ContragentDetailsActivity.EXTRA_ADDRESS, contragent.getAddress());
            intent.putExtra(ContragentDetailsActivity.EXTRA_BULSTAT, contragent.getBulstat());
            intent.putExtra(ContragentDetailsActivity.EXTRA_NAME, contragent.getName());
            intent.putExtra(ContragentDetailsActivity.EXTRA_EMAIL, contragent.getEmail());
            intent.putExtra(ContragentDetailsActivity.EXTRA_PHONE, contragent.getPhone());
            startActivity(intent);
        });

        adapter.setFavouriteClickListener((contragent, position) -> {
            contragent.setFavourite(!contragent.isFavourite());
            adapter.notifyItemChanged(position);
            viewModel.toggleFavourite(contragent);
        });
    }

    @Override
    public void onContragentUpdated() {
        viewModel.fetchContragents();
    }

    @Override
    public void onResume() {
        super.onResume();
        if(viewModel != null){
            viewModel.fetchContragents();
        }
    }
}