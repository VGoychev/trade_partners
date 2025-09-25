package com.vgoychev.tradepartners.ui.details;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import com.vgoychev.tradepartners.R;
import com.vgoychev.tradepartners.data.model.Contragent;
import com.vgoychev.tradepartners.utils.network.NetworkUtils;
import com.vgoychev.tradepartners.utils.validation.Validation;
import com.vgoychev.tradepartners.viewmodel.ContragentsViewModel;

import java.util.List;

public class EditContragentDialog extends DialogFragment {
    private EditText editTextName, editTextEmail, editTextPhone, editTextBulstat, editTextAddress;
    private Button buttonSave;
    private ContragentsViewModel viewModel;
    private Contragent contragent;
    private OnContragentUpdatedListener listener;

    public interface OnContragentUpdatedListener {
        void onContragentUpdated();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    public static EditContragentDialog newInstance(Contragent contragent) {
        EditContragentDialog dialog = new EditContragentDialog();
        Bundle args = new Bundle();
        args.putLong("contragent_id", contragent.getId());
        args.putString("contragent_name", contragent.getName());
        args.putString("contragent_email", contragent.getEmail());
        args.putString("contragent_phone", contragent.getPhone());
        args.putString("contragent_bulstat", contragent.getBulstat());
        args.putString("contragent_address", contragent.getAddress());
        dialog.setArguments(args);
        return dialog;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnContragentUpdatedListener) {
            listener = (OnContragentUpdatedListener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.edit_contragent_dialog, container, false);
        initViews(view);
        setupViewModel();
        loadContragentData();
        setupListeners();

        if (!NetworkUtils.isConnected(requireContext())) {
            disableEditing();
            Toast.makeText(requireContext(), "Нужна е интернет връзка за редакция.", Toast.LENGTH_LONG).show();
        }

        return view;
    }

    private void initViews(View view) {
        editTextName = view.findViewById(R.id.editTextName);
        editTextEmail = view.findViewById(R.id.editTextEmail);
        editTextPhone = view.findViewById(R.id.editTextPhone);
        editTextBulstat = view.findViewById(R.id.editTextBulstat);
        editTextAddress = view.findViewById(R.id.editTextAddress);
        buttonSave = view.findViewById(R.id.buttonSave);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(requireActivity()).get(ContragentsViewModel.class);
        viewModel.getUpdateSuccess().observe(this, success -> {
            if (success) {
                Toast.makeText(getContext(), "Контрагентът е успешно редактиран", Toast.LENGTH_SHORT).show();

                if (listener != null) listener.onContragentUpdated();
                dismiss();
            }
        });
        viewModel.getError().observe(this, error -> {
            if (error != null) {
                Toast.makeText(getContext(), error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadContragentData() {
        Bundle args = getArguments();
        if (args != null) {
            long contragentId = args.getLong("contragent_id", 0);


            List<Contragent> currentContragents = viewModel.getContragents().getValue();
            if (currentContragents != null) {
                for (Contragent c : currentContragents) {
                    if (c.getId().equals(contragentId)) {

                        contragent = c;
                        populateFields(contragent);
                        return;
                    }
                }
            }

            // Fallback to Bundle data if not found in ViewModel (shouldn't happen normally)
            contragent = new Contragent();
            contragent.setId(contragentId);
            contragent.setName(args.getString("contragent_name"));
            contragent.setEmail(args.getString("contragent_email"));
            contragent.setPhone(args.getString("contragent_phone"));
            contragent.setBulstat(args.getString("contragent_bulstat"));
            contragent.setAddress(args.getString("contragent_address"));

            populateFields(contragent);
        }
    }

    private void populateFields(Contragent contragent) {
        editTextName.setText(contragent.getName());
        editTextEmail.setText(contragent.getEmail());
        editTextPhone.setText(contragent.getPhone());
        editTextBulstat.setText(contragent.getBulstat());
        editTextAddress.setText(contragent.getAddress());
    }

    private void setupListeners() {
        buttonSave.setOnClickListener(v -> saveContragent());
    }

    private void saveContragent() {
        Validation.ValidationResult emailResult = Validation.validateEmail(editTextEmail);

        if(!emailResult.isValid()){
            return;
        }

        Validation.ValidationResult result = Validation.validateAndSetContragentData(
                contragent,
                editTextName,
                editTextEmail,
                editTextPhone,
                editTextBulstat,
                editTextAddress
        );

        if (!result.isValid()) {
            return;
        }




        viewModel.updateContragent(contragent);
    }

    private void disableEditing() {
        editTextName.setEnabled(false);
        editTextEmail.setEnabled(false);
        editTextPhone.setEnabled(false);
        editTextBulstat.setEnabled(false);
        editTextAddress.setEnabled(false);
        buttonSave.setEnabled(false);
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }

    @Override
    public void onStart() {
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
    }

}
