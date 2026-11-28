package com.taxurfriends.feature.subscription.create;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.AdapterView;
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
import com.taxurfriends.domain.model.PeriodType;
import com.taxurfriends.domain.repo.SubRepo;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddSubFrag extends Fragment {
    private static final String ARG_OWNER_ID = "owner_id";
    private static final String ARG_PERSON_ID = "person_id";

    private EditText nameInput;
    private EditText amountInput;
    private EditText billPeriodInput;
    private Spinner periodTypeSpinner;
    private Button startDateButton;
    private Button nextDateButton;
    private CheckBox activeInput;
    private TextView statusText;
    private ProgressBar progressBar;
    private Button saveButton;
    private AddSubVM viewModel;

    private long startDate;
    private long nextDate;
    private boolean restoringInputs;

    public static AddSubFrag newInstance(String ownerId, String personId) {
        AddSubFrag fragment = new AddSubFrag();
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
        return inflater.inflate(R.layout.fragment_add_subscription, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initViews(view);

        String ownerId = getArguments() == null ? null : getArguments().getString(ARG_OWNER_ID);
        String personId = getArguments() == null ? null : getArguments().getString(ARG_PERSON_ID);
        if (isBlank(ownerId) || isBlank(personId)) {
            renderMessage("Missing owner or person id.", true);
            saveButton.setEnabled(false);
            return;
        }

        ArrayAdapter<PeriodType> periodAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                PeriodType.values()
        );
        periodAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        periodTypeSpinner.setAdapter(periodAdapter);

        LocalDB database = LocalDB.getInstance(requireContext());
        SubRepo subRepo = new SubLocalRepo(database.subDao(), database.getQueryExecutor());
        AddSubVMFactory factory = new AddSubVMFactory(subRepo, ownerId, personId);
        viewModel = new ViewModelProvider(this, factory).get(AddSubVM.class);

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                if (!restoringInputs) {
                    publishFormState();
                }
            }
        };
        nameInput.addTextChangedListener(watcher);
        amountInput.addTextChangedListener(watcher);
        billPeriodInput.addTextChangedListener(watcher);

        periodTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view1, int position, long id) {
                if (!restoringInputs) {
                    publishFormState();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
        activeInput.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!restoringInputs) {
                publishFormState();
            }
        });

        startDateButton.setOnClickListener(v -> openDatePicker(true));
        nextDateButton.setOnClickListener(v -> openDatePicker(false));
        saveButton.setOnClickListener(v -> saveSubscription());

        viewModel.getState().observe(getViewLifecycleOwner(), this::renderState);
    }

    private void initViews(@NonNull View view) {
        nameInput = view.findViewById(R.id.add_subscription_name);
        amountInput = view.findViewById(R.id.add_subscription_amount);
        billPeriodInput = view.findViewById(R.id.add_subscription_bill_period);
        periodTypeSpinner = view.findViewById(R.id.add_subscription_period_type);
        startDateButton = view.findViewById(R.id.add_subscription_start_date);
        nextDateButton = view.findViewById(R.id.add_subscription_next_date);
        activeInput = view.findViewById(R.id.add_subscription_active);
        statusText = view.findViewById(R.id.add_subscription_status);
        progressBar = view.findViewById(R.id.add_subscription_progress);
        saveButton = view.findViewById(R.id.save_subscription_button);
    }

    private void publishFormState() {
        if (viewModel == null) {
            return;
        }

        viewModel.onValueChanged(
                nameInput.getText().toString(),
                parseInt(amountInput.getText().toString()),
                parseInt(billPeriodInput.getText().toString()),
                selectedPeriodType(),
                nextDate,
                startDate,
                activeInput.isChecked()
        );
    }

    private void saveSubscription() {
        String name = nameInput.getText().toString().trim();
        if (name.isEmpty()) {
            nameInput.setError("Name is required");
            nameInput.requestFocus();
            return;
        }

        if (parseInt(amountInput.getText().toString()) <= 0) {
            amountInput.setError("Amount must be greater than zero");
            amountInput.requestFocus();
            return;
        }

        if (parseInt(billPeriodInput.getText().toString()) <= 0) {
            billPeriodInput.setError("Billing period must be greater than zero");
            billPeriodInput.requestFocus();
            return;
        }

        nameInput.setError(null);
        amountInput.setError(null);
        billPeriodInput.setError(null);
        publishFormState();
        viewModel.onSaveClicked();
    }

    private void openDatePicker(boolean startDatePicker) {
        Calendar calendar = Calendar.getInstance();
        long currentDate = startDatePicker ? startDate : nextDate;
        if (currentDate != 0L) {
            calendar.setTimeInMillis(currentDate);
        }

        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (datePicker, year, month, dayOfMonth) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth, 0, 0, 0);
                    selected.set(Calendar.MILLISECOND, 0);

                    if (startDatePicker) {
                        startDate = selected.getTimeInMillis();
                        setDateButtonText(startDateButton, startDate);
                    } else {
                        nextDate = selected.getTimeInMillis();
                        setDateButtonText(nextDateButton, nextDate);
                    }
                    publishFormState();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.show();
    }

    private void renderState(AddSubVM.AddSubState state) {
        if (state == null) {
            return;
        }

        boolean loading = state.getStatus() == OperationStatus.LOADING;
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        saveButton.setEnabled(!loading);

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

    private void restoreInputs(AddSubVM.AddSubState state) {
        restoringInputs = true;
        nameInput.setText(state.getName());
        amountInput.setText(String.valueOf(state.getAmount()));
        billPeriodInput.setText(String.valueOf(state.getBillPeriod()));
        periodTypeSpinner.setSelection(state.getPerType().ordinal());
        activeInput.setChecked(state.isActive());
        startDate = state.getStartDate();
        nextDate = state.getNextDate();
        setDateButtonText(startDateButton, startDate);
        setDateButtonText(nextDateButton, nextDate);
        restoringInputs = false;
    }

    private void setDateButtonText(Button button, long date) {
        button.setText(date == 0L
                ? "Select date"
                : DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault())
                .format(new Date(date)));
    }

    private PeriodType selectedPeriodType() {
        Object selected = periodTypeSpinner.getSelectedItem();
        return selected instanceof PeriodType ? (PeriodType) selected : PeriodType.MONTH;
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void renderMessage(String message, boolean visible) {
        statusText.setText(message == null ? "" : message);
        statusText.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

}
