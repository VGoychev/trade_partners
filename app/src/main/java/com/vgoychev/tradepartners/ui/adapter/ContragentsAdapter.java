package com.vgoychev.tradepartners.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.vgoychev.tradepartners.R;
import com.vgoychev.tradepartners.data.model.Contragent;
import com.vgoychev.tradepartners.utils.listeners.OnContragentClickListener;
import com.vgoychev.tradepartners.utils.listeners.OnFavouriteClickListener;

import java.util.ArrayList;
import java.util.List;

public class ContragentsAdapter extends RecyclerView.Adapter<ContragentsAdapter.ContragentViewHolder> {
    private List<Contragent> allContragents = new ArrayList<>();
    private List<Contragent> filteredContragents = new ArrayList<>();
    private  OnContragentClickListener contragentClickListener;
    private OnFavouriteClickListener favouriteClickListener;


    public ContragentsAdapter() {}

    public void setOnContragentClickListener(OnContragentClickListener contragentClickListener) {
        this.contragentClickListener = contragentClickListener;
    }

    public void setFavouriteClickListener(OnFavouriteClickListener favouriteClickListener) {
        this.favouriteClickListener = favouriteClickListener;
    }

    public void setContragents(List<Contragent> allContragents) {
        this.allContragents = allContragents;
        this.filteredContragents = new ArrayList<>(allContragents);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ContragentsAdapter.ContragentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.contragent_item, parent, false);
        return new ContragentViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull ContragentsAdapter.ContragentViewHolder holder, int position) {
            Contragent contragent = filteredContragents.get(position);
            holder.bind(contragent);

    }

    @Override
    public int getItemCount() {
        return filteredContragents.size();
    }

    public class ContragentViewHolder extends RecyclerView.ViewHolder{

        private final TextView textViewName;
        private final TextView textViewPhone;
        private final ImageButton buttonFavourite;

        public ContragentViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.textViewName);
            textViewPhone = itemView.findViewById(R.id.textViewPhone);
            buttonFavourite = itemView.findViewById(R.id.buttonFavourite);
        }

        public void bind(Contragent contragent) {
            textViewName.setText(contragent.getName());

            if (contragent.getPhone() != null && !contragent.getPhone().trim().isEmpty()) {
                textViewPhone.setVisibility(View.VISIBLE);
                textViewPhone.setText(contragent.getPhone());

                // Restoring bottom margin to 10dp for better readability
                ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) textViewName.getLayoutParams();
                int marginInPx = (int)
                        textViewName.getResources().getDisplayMetrics().density * 10;  // 10dp to px
                params.bottomMargin = marginInPx;
                textViewName.setLayoutParams(params);

            } else {
                textViewPhone.setVisibility(View.GONE);

                // Removing bottom margin for better readability and UX
                ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) textViewName.getLayoutParams();
                params.bottomMargin = 0;
                textViewName.setLayoutParams(params);
            }

            if (contragent.isFavourite()) {
                buttonFavourite.setImageResource(R.drawable.ic_favorite);
            } else {
                buttonFavourite.setImageResource(R.drawable.ic_favorite_border);
            }

            buttonFavourite.setOnClickListener(v -> {
                favouriteClickListener.onFavouriteClick(contragent, getAdapterPosition());
            });

            itemView.setOnClickListener(v -> contragentClickListener.onContragentClick(contragent));

        }
    }

    public void filter(String query) {
        if(query == null || query.trim().isEmpty()){
           filteredContragents = new ArrayList<>(allContragents);
        } else {
            String lowerQuery = query.toLowerCase();
            filteredContragents = new ArrayList<>();
            for (Contragent contragent : allContragents) {
                if (contragent.getName().toLowerCase().contains(lowerQuery)) {
                    filteredContragents.add(contragent);
                }
            }
        }
        notifyDataSetChanged();
    }
}
