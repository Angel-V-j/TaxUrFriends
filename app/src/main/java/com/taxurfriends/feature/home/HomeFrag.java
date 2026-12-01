package com.taxurfriends.feature.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.taxurfriends.R;
import com.taxurfriends.data.local.LocalDB;
import com.taxurfriends.data.local.repo.PersonLocalRepo;
import com.taxurfriends.domain.model.Person;
import com.taxurfriends.domain.repo.PersonRepo;
import com.taxurfriends.feature.person.PersonFrag;
import com.taxurfriends.feature.person.create.AddPersonFrag;
import com.taxurfriends.common.OperationStatus;

import java.util.ArrayList;
import java.util.List;

public class HomeFrag extends Fragment {
    private static final String ARG_OWNER_ID = "owner_id";
    private TextView statusText;
    private ListView peopleList;
    private ArrayAdapter<String> peopleAdapter;
    private final List<Person> displayedPeople = new ArrayList<>();

    public static HomeFrag newInstance(String ownerId) {
        HomeFrag fragment = new HomeFrag();
        Bundle arguments = new Bundle();
        arguments.putString(ARG_OWNER_ID, ownerId);
        fragment.setArguments(arguments);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        statusText = view.findViewById(R.id.home_status);
        peopleList = view.findViewById(R.id.people_list);
        Button addPersonButton = view.findViewById(R.id.add_person_button);

        String ownerId = requireArguments().getString(ARG_OWNER_ID);
        if (ownerId == null || ownerId.trim().isEmpty()) {
            throw new IllegalStateException("HomeFrag requires an owner ID");
        }

        peopleAdapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_list_item_1,
                new ArrayList<>()
        );
        peopleList.setAdapter(peopleAdapter);

        peopleList.setOnItemClickListener((parent, itemView, position, id) -> {
            Person selectedPerson = displayedPeople.get(position);
            PersonFrag fragment = PersonFrag.newInstance(ownerId, selectedPerson.getId());
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack("home_to_person")
                    .commit();
        });

        addPersonButton.setOnClickListener(v -> {
            AddPersonFrag fragment = AddPersonFrag.newInstance(ownerId);
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment) //TODO Направи Activity с fragment_container
                    .addToBackStack("home_to_add_person")
                    .commit();
        });

        LocalDB database = LocalDB.getInstance(requireContext());
        PersonRepo personRepo = new PersonLocalRepo(database.personDao(), database.getQueryExecutor());

        HomeVMFactory factory = new HomeVMFactory(personRepo, ownerId);
        HomeVM viewModel = new ViewModelProvider(this, factory).get(HomeVM.class);

        viewModel.getState().observe(getViewLifecycleOwner(), this::renderState);
        viewModel.init();
    }

    private void renderState(HomeVM.HomeState state) {
        if (state.getStatus() == OperationStatus.LOADING) {
            statusText.setText("Loading...");
            return;
        }

        if (state.getStatus() == OperationStatus.SUCCESS) {
            statusText.setText(
                    state.getPeople().isEmpty()
                            ? "No people yet"
                            : "People"
            );
            renderPeople(state.getPeople());
            return;
        }

        statusText.setText("Could not load people");
    }

    private void renderPeople(List<Person> people) {
        displayedPeople.clear();
        displayedPeople.addAll(people);

        peopleAdapter.clear();
        for (Person person : people) {
            peopleAdapter.add(person.getName());
        }
        peopleAdapter.notifyDataSetChanged();
    }
}
