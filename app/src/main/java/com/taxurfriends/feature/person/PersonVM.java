package com.taxurfriends.feature.person;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;

import com.taxurfriends.common.OperationStatus;
import com.taxurfriends.domain.model.Person;
import com.taxurfriends.domain.model.Subscription;
import com.taxurfriends.domain.model.Transaction;
import com.taxurfriends.domain.repo.PersonRepo;
import com.taxurfriends.domain.repo.SubRepo;
import com.taxurfriends.domain.repo.TranRepo;
import com.taxurfriends.feature.home.HomeVM;

import java.util.Collections;
import java.util.List;

public class PersonVM extends ViewModel {
    private final MediatorLiveData<PersonState> state;
    private final PersonRepo personRepo;
    private final SubRepo subRepo;
    private final TranRepo tranRepo;
    private final Person person;
    private LiveData<List<Subscription>> subsSource;
    private LiveData<List<Transaction>> transSource;
    private List<Subscription> latestSubs = Collections.emptyList();
    private List<Transaction> latestTrans = Collections.emptyList();

    private boolean subsLoaded;
    private boolean transLoaded;
    private boolean initialized;

    public PersonVM(PersonRepo personRepo, SubRepo subRepo, TranRepo tranRepo, Person person) {
        this.state = new MediatorLiveData<>();
        this.person = person;
        this.personRepo = personRepo;
        this.subRepo = subRepo;
        this.tranRepo = tranRepo;
        state.setValue(PersonState.loading(person));
    }

    public LiveData<PersonState> getState() {
        return state;
    }

    public void init() {
        if (initialized)
            return;
        initialized = true;

        subsSource = subRepo.observeByPerson(person.getId());
        transSource = tranRepo.observeByPerson(person.getId());
        state.addSource(subsSource, values -> {
            latestSubs = values == null
                    ? Collections.emptyList()
                    : values;

            subsLoaded = true;
            publishState();
        });
        state.addSource(transSource, values -> {
            latestTrans = values == null
                    ? Collections.emptyList()
                    : values;

            transLoaded = true;
            publishState();
        });
    }

    private void publishState() {
        if (!subsLoaded || !transLoaded) {
            state.setValue(PersonState.loading(person, latestSubs, latestTrans));
            return;
        }

        state.setValue(PersonState.success(person, latestSubs, latestTrans));
    }

    public void retryLoading() {
        state.setValue(PersonState.loading(person));

        if (subsSource != null)
            state.removeSource(subsSource);

        if (transSource != null)
            state.removeSource(transSource);

        initialized = false;
        init();
    }

    public void clearError() {
        PersonState currentState = state.getValue();

        if (currentState != null
                && currentState.getStatus() == OperationStatus.ERROR) {
            retryLoading();
        }
    }

    public static class PersonState {
        private final OperationStatus status;
        private final Person person;
        private final List<Subscription> subscriptions;
        private final List<Transaction> transactions;
        private final String errorMessage;

        private PersonState(OperationStatus status, Person person,
                            List<Subscription> subscriptions,
                            List<Transaction> transactions) {
            this.status = status;
            this.person = person;
            this.subscriptions = subscriptions;
            this.transactions = transactions;
            this.errorMessage = "";
        }

        private PersonState(OperationStatus status, Person person,
                            List<Subscription> subscriptions,
                            List<Transaction> transactions,
                            String errorMessage) {
            this.status = status;
            this.person = person;
            this.subscriptions = subscriptions;
            this.transactions = transactions;
            this.errorMessage = errorMessage;
        }


        public static PersonState loading(Person person) {
            return new PersonState(OperationStatus.LOADING, person, Collections.emptyList(), Collections.emptyList());
        }

        public static PersonState loading(Person person, List<Subscription> subs, List<Transaction> trans) {
            return new PersonState(OperationStatus.LOADING, person, subs, trans);
        }

        public static PersonState success(Person person, List<Subscription> subs, List<Transaction> trans) {
            return new PersonState(OperationStatus.SUCCESS, person, subs, trans);
        }

        public static PersonState error(Person person, List<Subscription> subs, List<Transaction> trans, String errorMsg) {
            return new PersonState(OperationStatus.ERROR, person, subs, trans, errorMsg);
        }

        public OperationStatus getStatus() {
            return status;
        }

        public Person getPerson() {
            return person;
        }

        public List<Subscription> getSubscriptions() {
            return subscriptions;
        }

        public List<Transaction> getTransactions() {
            return transactions;
        }

        public String getErrorMessage() {
            return errorMessage;
        }
    }
}
