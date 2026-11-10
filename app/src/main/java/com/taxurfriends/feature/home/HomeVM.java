package com.taxurfriends.feature.home;


import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;

import com.taxurfriends.domain.model.Person;
import com.taxurfriends.domain.repo.PersonRepo;
import com.taxurfriends.util.OperationStatus;

import java.util.Collections;
import java.util.List;

public class HomeVM extends ViewModel {
    private final MediatorLiveData<HomeState> state;
    private final PersonRepo personRepo;
    private final String ownerId;
    private LiveData<List<Person>> peopleSource;
    private boolean initialized;

    public HomeVM(PersonRepo personRepo, String ownerId) {
        this.personRepo = personRepo;
        this.ownerId = ownerId;
        state = new MediatorLiveData<>();
        state.setValue(HomeState.loading());
    }

    public void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        peopleSource = personRepo.observeByOwner(ownerId);
        state.addSource(peopleSource, values ->
                state.setValue(HomeState.success(values))
        );
    }

    public void retryLoading() {
        state.setValue(HomeState.loading());

        if (peopleSource != null) {
            state.removeSource(peopleSource);
        }

        initialized = false;
        init();
    }

    public void clearError() {
        HomeState currentState = state.getValue();

        if (currentState != null
                && currentState.getStatus() == OperationStatus.ERROR) {
            retryLoading();
        }
    }

    public LiveData<HomeState> getState() {
        return state;
    }
    public static final class HomeState {
        private final OperationStatus status;
        private final List<Person> people;

        private HomeState(OperationStatus status, List<Person> people) {
            this.status = status;
            this.people = people;
        }

        public static HomeState loading() {
            return new HomeState(OperationStatus.LOADING,Collections.emptyList());
        }

        public static HomeState success(List<Person> people) {
            return new HomeState(OperationStatus.SUCCESS, people);
        }

        public OperationStatus getStatus() {
            return status;
        }

        public List<Person> getPeople() {
            return people;
        }
    }
}
