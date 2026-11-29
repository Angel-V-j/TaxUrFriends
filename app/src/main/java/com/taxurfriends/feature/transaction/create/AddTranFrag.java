package com.taxurfriends.feature.transaction.create;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.taxurfriends.R;
import com.taxurfriends.common.OperationStatus;
import com.taxurfriends.data.local.LocalDB;
import com.taxurfriends.data.local.repo.SubLocalRepo;
import com.taxurfriends.data.local.repo.TranLocalRepo;
import com.taxurfriends.domain.model.BillingType;
import com.taxurfriends.domain.model.Subscription;
import com.taxurfriends.domain.repo.SubRepo;
import com.taxurfriends.domain.repo.TranRepo;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddTranFrag extends Fragment {
    private static final String ARG_OWNER_ID = "owner_id";
    private static final String ARG_PERSON_ID = "person_id";

    private EditText amountInput;
    private Spinner subscriptionSpinner;
    private Spinner billingTypeSpinner;
    private Button dateButton;
    private EditText descriptionInput;
    private TextView statusText;
    private ProgressBar progressBar;
    private Button saveButton;
    private AddTranVM viewModel;
    private SubscriptionSpinnerAdapter subscriptionAdapter;
    private long date;
    private boolean restoringInputs;

    public static AddTranFrag newInstance(String ownerId, String personId) {
        AddTranFrag fragment = new AddTranFrag();
        Bundle arguments = new Bundle();
        arguments.putString(ARG_OWNER_ID, ownerId);
        arguments.putString(ARG_PERSON_ID, personId);
        fragment.setArguments(arguments);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_transaction, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews(view);

        Bundle arguments = getArguments();
        String ownerId = arguments == null ? null : arguments.getString(ARG_OWNER_ID);
        String personId = arguments == null ? null : arguments.getString(ARG_PERSON_ID);
        if (isBlank(ownerId) || isBlank(personId)) {
            renderMessage("Missing owner or person id.", true);
            saveButton.setEnabled(false);
            return;
        }

        subscriptionAdapter = new SubscriptionSpinnerAdapter(requireContext());
        subscriptionSpinner.setAdapter(subscriptionAdapter);

        ArrayAdapter<BillingType> billingTypeAdapter = new ArrayAdapter<>(
                requireContext(), android.R.layout.simple_spinner_item, BillingType.values());
        billingTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        billingTypeSpinner.setAdapter(billingTypeAdapter);

        LocalDB database = LocalDB.getInstance(requireContext());
        TranRepo tranRepo = new TranLocalRepo(database.tranDao(), database.getQueryExecutor());
        SubRepo subRepo = new SubLocalRepo(database.subDao(), database.getQueryExecutor());
        AddTranVMFactory factory = new AddTranVMFactory(tranRepo, subRepo, ownerId, personId);
        viewModel = new ViewModelProvider(this, factory).get(AddTranVM.class);

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                if (!restoringInputs) publishFormState();
            }
        };
        amountInput.addTextChangedListener(watcher);
        descriptionInput.addTextChangedListener(watcher);

        subscriptionSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view1, int position, long id) {
                if (!restoringInputs) publishFormState();
            }

            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });

        billingTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view1, int position, long id) {
                if (!restoringInputs) publishFormState();
            }

            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });

        dateButton.setOnClickListener(v -> openDatePicker());
        saveButton.setOnClickListener(v -> saveTransaction());
        viewModel.getState().observe(getViewLifecycleOwner(), this::renderState);
        viewModel.getSubscriptions().observe(getViewLifecycleOwner(), this::renderSubscriptions);
    }

    private void initViews(@NonNull View view) {
        amountInput = view.findViewById(R.id.add_transaction_amount);
        subscriptionSpinner = view.findViewById(R.id.add_transaction_subscription);
        billingTypeSpinner = view.findViewById(R.id.add_transaction_billing_type);
        dateButton = view.findViewById(R.id.add_transaction_date);
        descriptionInput = view.findViewById(R.id.add_transaction_description);
        statusText = view.findViewById(R.id.add_transaction_status);
        progressBar = view.findViewById(R.id.add_transaction_progress);
        saveButton = view.findViewById(R.id.save_transaction_button);
    }

    private void publishFormState() {
        if (viewModel == null) return;
        viewModel.onValueChanged(parseInt(amountInput.getText().toString()),
                selectedBillingType(), date, descriptionInput.getText().toString(), selectedSubId());
    }

    private void saveTransaction() {
        if (parseInt(amountInput.getText().toString()) <= 0) {
            amountInput.setError("Amount must be greater than zero");
            amountInput.requestFocus();
            return;
        }
        if (date == 0L) {
            dateButton.setError("Date is required");
            return;
        }
        if (selectedSubId() == null) {
            renderMessage("Select a subscription.", true);
            return;
        }
        amountInput.setError(null);
        dateButton.setError(null);
        publishFormState();
        viewModel.onSaveClicked();
    }

    private void openDatePicker() {
        Calendar calendar = Calendar.getInstance();
        if (date != 0L) calendar.setTimeInMillis(date);
        DatePickerDialog dialog = new DatePickerDialog(requireContext(),
                (datePicker, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth, 0, 0, 0);
                    selected.set(Calendar.MILLISECOND, 0);
                    date = selected.getTimeInMillis();
                    setDateButtonText();
                    publishFormState();
                }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void renderState(AddTranVM.AddTranState state) {
        if (state == null) return;
        boolean loading = state.getStatus() == OperationStatus.LOADING;
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        saveButton.setEnabled(!loading
                && subscriptionAdapter != null
                && subscriptionAdapter.getCount() > 0);
        restoreInputs(state);

        if (state.getStatus() == OperationStatus.SUCCESS) {
            Toast.makeText(requireContext(), state.getResultMessage(), Toast.LENGTH_SHORT).show();
            getParentFragmentManager().popBackStack();
        } else if (state.getStatus() == OperationStatus.ERROR) {
            renderMessage(state.getResultMessage(), true);
        } else {
            statusText.setVisibility(View.GONE);
        }
    }

    private void restoreInputs(AddTranVM.AddTranState state) {
        restoringInputs = true;
        amountInput.setText(String.valueOf(state.getAmount()));
        int subscriptionIndex = subscriptionAdapter == null
                ? -1
                : subscriptionAdapter.indexOfId(state.getSubId());
        if (subscriptionIndex >= 0) {
            subscriptionSpinner.setSelection(subscriptionIndex);
        }
        billingTypeSpinner.setSelection(state.getBillingType().ordinal());
        date = state.getDate();
        setDateButtonText();
        descriptionInput.setText(state.getDescription());
        restoringInputs = false;
    }

    private void renderSubscriptions(java.util.List<Subscription> subscriptions) {
        subscriptionAdapter.update(subscriptions);

        AddTranVM.AddTranState state = viewModel.getState().getValue();
        if (state != null) {
            int index = subscriptionAdapter.indexOfId(state.getSubId());
            if (index >= 0) {
                restoringInputs = true;
                subscriptionSpinner.setSelection(index);
                restoringInputs = false;
            }
        }
        saveButton.setEnabled(subscriptionAdapter.getCount() > 0);
    }

    private String selectedSubId() {
        Subscription selected = (Subscription) subscriptionSpinner.getSelectedItem();
        return selected == null ? null : selected.getId();
    }

    private BillingType selectedBillingType() {
        Object selected = billingTypeSpinner.getSelectedItem();
        return selected instanceof BillingType ? (BillingType) selected : BillingType.PAYMENT;
    }

    private void setDateButtonText() {
        dateButton.setText(date == 0L ? "Select date" :
                DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault())
                        .format(new Date(date)));
    }

    private int parseInt(String value) {
        try { return Integer.parseInt(value.trim()); }
        catch (NumberFormatException e) { return 0; }
    }

    private boolean isBlank(String value) { return value == null || value.trim().isEmpty(); }

    private void renderMessage(String message, boolean visible) {
        statusText.setText(message == null ? "" : message);
        statusText.setVisibility(visible ? View.VISIBLE : View.GONE);
    }
}
