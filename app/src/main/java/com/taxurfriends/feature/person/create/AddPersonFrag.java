package com.taxurfriends.feature.person.create;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.taxurfriends.R;
import com.taxurfriends.data.local.LocalDB;
import com.taxurfriends.data.local.repo.PersonLocalRepo;
import com.taxurfriends.common.OperationStatus;

public class AddPersonFrag extends Fragment {
    private static final String ARG_OWNER_ID = "owner_id";
    private EditText nameInput;
    private EditText infoInput;
    private TextView statusText;
    private ProgressBar progressBar;
    private Button saveButton;
    private AddPersonVM viewModel;
    private boolean restoringInputs;

    public static AddPersonFrag newInstance(String ownerId) {
        AddPersonFrag fragment = new AddPersonFrag();
        Bundle arguments = new Bundle();
        arguments.putString(ARG_OWNER_ID, ownerId);
        fragment.setArguments(arguments);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_person, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        nameInput = view.findViewById(R.id.add_person_name);
        infoInput = view.findViewById(R.id.add_person_info);
        statusText = view.findViewById(R.id.add_person_status);
        progressBar = view.findViewById(R.id.add_person_progress);
        saveButton = view.findViewById(R.id.save_person_button);

        String ownerId = getArguments() == null ? null : getArguments().getString(ARG_OWNER_ID);
        if (ownerId == null || ownerId.trim().isEmpty()) {
            renderMessage("Missing owner id.", true);
            saveButton.setEnabled(false);
            return;
        }

        LocalDB database = LocalDB.getInstance(requireContext());
        PersonLocalRepo personRepo = new PersonLocalRepo(database.personDao(), database.getQueryExecutor());
        AddPersonVMFactory factory = new AddPersonVMFactory(personRepo, ownerId);
        viewModel = new ViewModelProvider(this, factory).get(AddPersonVM.class);

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                if (!restoringInputs && viewModel != null)
                    viewModel.onValueChanged(nameInput.getText().toString(), infoInput.getText().toString());
            }
        };
        nameInput.addTextChangedListener(watcher);
        infoInput.addTextChangedListener(watcher);

        saveButton.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            if (name.isEmpty()) {
                nameInput.setError("Name is required");
                nameInput.requestFocus();
                return;
            }

            nameInput.setError(null);
            viewModel.onValueChanged(name, infoInput.getText().toString());
            viewModel.onSaveClicked();
        });
        viewModel.getState().observe(getViewLifecycleOwner(), this::renderState);
    }

    private void renderState(AddPersonVM.AddPerState state) {
        if (state == null) return;
        boolean loading = state.getStatus() == OperationStatus.LOADING;
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        saveButton.setEnabled(!loading);

        restoreInputs(state);

        if (state.getStatus() == OperationStatus.SUCCESS) {
            Toast.makeText(requireContext(), state.getResultMessage(), Toast.LENGTH_SHORT).show();
            requireActivity().getSupportFragmentManager().popBackStack();
        } else if (state.getStatus() == OperationStatus.ERROR) {
            renderMessage(state.getResultMessage(), true);
        } else {
            statusText.setVisibility(View.GONE);
        }
    }

    private void renderMessage(String message, boolean visible) {
        statusText.setText(message == null ? "" : message);
        statusText.setVisibility(visible ? View.VISIBLE : View.GONE);
    }

    private void restoreInputs(AddPersonVM.AddPerState state) {
        String name = state.getName() == null ? "" : state.getName();
        String info = state.getInfo() == null ? "" : state.getInfo();

        if (nameInput.getText().toString().equals(name)
                && infoInput.getText().toString().equals(info)) {
            return;
        }

        restoringInputs = true;
        nameInput.setText(name);
        infoInput.setText(info);
        restoringInputs = false;
    }
}
