package com.vgoychev.tradepartners.ui.details;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.vgoychev.tradepartners.R;
import com.vgoychev.tradepartners.data.model.Contragent;
import com.vgoychev.tradepartners.viewmodel.ContragentsViewModel;

public class ContragentDetailsActivity extends AppCompatActivity implements EditContragentDialog.OnContragentUpdatedListener {
    public static final String EXTRA_ADDRESS = "extra_address";
    public static final String EXTRA_BULSTAT = "extra_bulstat";
    public static final String EXTRA_NAME = "extra_name";
    public static final String EXTRA_EMAIL = "extra_email";
    public static final String EXTRA_PHONE = "extra_phone";
    public static final String EXTRA_ID = "extra_id";

    private TextView nameText, emailText, phoneText, bulstatText, addressText;
    private MaterialButton btnEdit;
    private ContragentsViewModel viewModel;
    private long contragentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_contragent_details);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.details), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupViewModel();
        contragentId = getIntent().getLongExtra(EXTRA_ID, 0);
        loadContragentData();
        setupListeners();
    }

    private void initViews() {
        nameText = findViewById(R.id.textName);
        emailText = findViewById(R.id.textEmail);
        phoneText = findViewById(R.id.textPhone);
        bulstatText = findViewById(R.id.textBulstat);
        addressText = findViewById(R.id.textAddress);
        btnEdit = findViewById(R.id.btnEdit);
    }

    private void setupViewModel() {
        viewModel = new ViewModelProvider(this).get(ContragentsViewModel.class);
        viewModel.getContragents().observe(this, contragents -> {
            if (contragents != null) {
                for (Contragent c : contragents) {
                    if (c.getId() == contragentId) {
                        updateUIWithContragent(c);
                        break;
                    }
                }
            }
        });
    }

    private void updateUIWithContragent(Contragent contragent) {
        nameText.setText(contragent.getName());
        emailText.setText(contragent.getEmail());
        phoneText.setText(contragent.getPhone());
        bulstatText.setText(contragent.getBulstat());
        addressText.setText(contragent.getAddress());
    }

    private void loadContragentData() {

        String name = getIntent().getStringExtra(EXTRA_NAME);
        String email = getIntent().getStringExtra(EXTRA_EMAIL);
        String phone = getIntent().getStringExtra(EXTRA_PHONE);
        String bulstat = getIntent().getStringExtra(EXTRA_BULSTAT);
        String address = getIntent().getStringExtra(EXTRA_ADDRESS);

        if(email == null || email.trim().isEmpty()){
            email = "N/A";
        }
        if(phone == null || phone.trim().isEmpty()){
            phone = "N/A";
        }
        if(bulstat == null || bulstat.trim().isEmpty()){
            bulstat = "N/A";
        }
        if(address == null || address.trim().isEmpty()){
            address = "N/A";
        }


        nameText.setText(name);
        emailText.setText(email);
        phoneText.setText(phone);
        bulstatText.setText(bulstat);
        addressText.setText(address);
    }

    private Contragent getCurrentContragent() {
        Contragent contragent = new Contragent();
        contragent.setId(getIntent().getLongExtra(EXTRA_ID, 0));
        contragent.setName(getIntent().getStringExtra(EXTRA_NAME));
        contragent.setEmail(getIntent().getStringExtra(EXTRA_EMAIL));
        contragent.setPhone(getIntent().getStringExtra(EXTRA_PHONE));
        contragent.setBulstat(getIntent().getStringExtra(EXTRA_BULSTAT));
        contragent.setAddress(getIntent().getStringExtra(EXTRA_ADDRESS));
        return contragent;
    }

    private void setupListeners() {
        btnEdit.setOnClickListener(v -> {
            EditContragentDialog dialog = EditContragentDialog.newInstance(getCurrentContragent());
            dialog.show(getSupportFragmentManager(), "EditContragentDialog");
        });
    }

    @Override
    public void onContragentUpdated() {

        viewModel.fetchContragents();
    }
}