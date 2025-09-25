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
import android.widget.SearchView;
import android.widget.Toast;

import com.vgoychev.tradepartners.R;
import com.vgoychev.tradepartners.ui.details.ContragentDetailsActivity;
import com.vgoychev.tradepartners.ui.adapter.ContragentsAdapter;
import com.vgoychev.tradepartners.viewmodel.ContragentsViewModel;


public class ContragentsListFragment extends Fragment {

    private ContragentsAdapter adapter;
    private ContragentsViewModel viewModel;
    private SearchView searchView;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_contragents_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        searchView = view.findViewById(R.id.searchView);

        viewModel = new ViewModelProvider(requireActivity()).get(ContragentsViewModel.class);

        setupRecyclerView(view);
        setupObservers();
        setupListeners();

        viewModel.fetchContragents();
    }

    private void setupRecyclerView(View view) {
        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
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

    private void setupSearchView() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.filter(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.filter(newText);
                return false;
            }
        });
    }

    private void setupObservers() {
        viewModel.getContragents().observe(getViewLifecycleOwner(), contragents -> {
            adapter.setContragents(contragents);
        });

        viewModel.getError().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupListeners() {
        setupSearchView();
    }

    @Override
    public void onResume() {
        super.onResume();
        viewModel.fetchContragents();
    }
}
