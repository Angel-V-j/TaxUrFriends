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

import java.util.Collections;
import java.util.List;

public class PersonVM extends ViewModel {
    private final MediatorLiveData<PersonState> state;
    private final String personId;
    private final PersonRepo personRepo;
    private final SubRepo subRepo;
    private final TranRepo tranRepo;
    private LiveData<Person> personSource;
    private LiveData<List<Subscription>> subsSource;
    private LiveData<List<Transaction>> transSource;
    private Person person;
    private List<Subscription> latestSubs = Collections.emptyList();
    private List<Transaction> latestTrans = Collections.emptyList();
    private boolean personLoaded, subsLoaded, transLoaded, initialized;

    public PersonVM(PersonRepo personRepo, SubRepo subRepo, TranRepo tranRepo, String personId) {
        this.state = new MediatorLiveData<>();
        this.personId = personId;
        this.personRepo = personRepo;
        this.subRepo = subRepo;
        this.tranRepo = tranRepo;
        state.setValue(PersonState.idle(personId));
    }

    public LiveData<PersonState> getState() {
        return state;
    }

    public void init() {
        if (initialized)
            return;
        initialized = true;

        observePerson();
        subsSource = subRepo.observeByPerson(personId);
        transSource = tranRepo.observeByPerson(personId);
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

    private void observePerson() {
        personSource = personRepo.observeById(personId);
        state.addSource(personSource, v -> {
            if (v != null) {
                person = v;
                personLoaded = true;
                publishState();
            }
        });
    }

    private void publishState() {
        if (!personLoaded || !subsLoaded || !transLoaded) {
            state.setValue(PersonState.loading(person, latestSubs, latestTrans));
            return;
        }

        state.setValue(PersonState.success(person, latestSubs, latestTrans));
    }

    public void retryLoading() {
        state.setValue(PersonState.idle(personId));

        if (person != null)
            state.removeSource(personSource);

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
        private final String personId;
        private final List<Subscription> subscriptions;
        private final List<Transaction> transactions;
        private final String message;

        private PersonState(OperationStatus status, String personId,
                            List<Subscription> subscriptions,
                            List<Transaction> transactions) {
            this.status = status;
            this.person = null;
            this.personId = personId;
            this.subscriptions = subscriptions;
            this.transactions = transactions;
            this.message = "";
        }
        private PersonState(OperationStatus status, Person person,
                            List<Subscription> subscriptions,
                            List<Transaction> transactions) {
            this.status = status;
            this.person = person;
            this.personId = person.getId();
            this.subscriptions = subscriptions;
            this.transactions = transactions;
            this.message = "";
        }

        private PersonState(OperationStatus status, Person person,
                            List<Subscription> subscriptions,
                            List<Transaction> transactions,
                            String message) {
            this.status = status;
            this.person = person;
            this.personId = person.getId();
            this.subscriptions = subscriptions;
            this.transactions = transactions;
            this.message = message;
        }


        public static PersonState idle(String personId) {
            return new PersonState(OperationStatus.LOADING, personId, Collections.emptyList(), Collections.emptyList());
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

        public String getMessage() {
            return message;
        }

        public String getPersonId() {
            return personId;
        }
    }
}
