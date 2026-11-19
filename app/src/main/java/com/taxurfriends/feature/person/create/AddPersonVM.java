package com.taxurfriends.feature.person.create;

import static com.taxurfriends.util.IdGen.genId;

import android.health.connect.datatypes.StepsCadenceRecord;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.ViewModel;

import com.taxurfriends.domain.model.Person;
import com.taxurfriends.domain.model.Subscription;
import com.taxurfriends.domain.repo.PersonRepo;
import com.taxurfriends.feature.home.HomeVM;
import com.taxurfriends.util.Callback;
import com.taxurfriends.util.OperationStatus;

import java.util.Objects;

public class AddPersonVM extends ViewModel {
    private final MediatorLiveData<AddPerState> state;
    private final PersonRepo personRepo;
    private final String ownerId;

    public AddPersonVM(PersonRepo personRepo, String ownerId) {
        this.personRepo = personRepo;
        this.ownerId = ownerId;
        state = new MediatorLiveData<>();
        state.setValue(AddPerState.idle());
    }

    public void onValueChanged(String name, String info) {
        state.setValue(AddPerState.idle(name, info));
    }
    public void onSaveClicked() {
        AddPerState tempState = state.getValue();
        String name = tempState.getName();
        String info = tempState.getInfo();
        Person tempPerson = createPerson(name, info);
        state.setValue(AddPerState.loading(name, info));
        savePerson(tempPerson, name, info);
    }
    public LiveData<AddPerState> getState() {
        return state;
    }

    private Person createPerson(String name, String info) {
        return new Person(genId(),ownerId, name, info);
    }

    private void savePerson(Person tempPerson, String name, String info) {
        personRepo.save(tempPerson, new Callback() {
            @Override
            public void onSuccess(String s) {
                state.setValue(AddPerState.success(tempPerson));
            }

            @Override
            public void onError(Exception e) {
                state.setValue(AddPerState.error(tempPerson, name, info));
            }
        });
    }

//    public void clearError() {
//        AddPerState currentState = state.getValue();
//
//        if (currentState != null
//                && currentState.getStatus() == OperationStatus.ERROR) {
//
//        }
//    }
    public static final class AddPerState {
        private final OperationStatus status;
        private final Person person;
        private final String name;
        private final String info;

        private AddPerState(OperationStatus status, Person person, String name, String info) {
            this.status = status;
            this.person = person;
            this.name = name;
            this.info = info;
        }

        public static AddPerState idle() {
            return new AddPerState(OperationStatus.IDLE, null, "", "");
        }

        public static AddPerState idle(String name, String info) {
            return new AddPerState(OperationStatus.IDLE, null, name, info);
        }

        public static AddPerState loading(String name, String info) {
            return new AddPerState(OperationStatus.LOADING, null, name, info);
        }

        public static AddPerState success(Person person) {
            return new AddPerState(OperationStatus.SUCCESS, person, person.getName(), person.getInfo());
        }

        public static AddPerState error(Person person, String name, String info) {
            return new AddPerState(OperationStatus.ERROR, person, name, info);
        }

        public OperationStatus getStatus() {
            return status;
        }

        public Person getPerson() {
            return person;
        }

        public String getName() {
            return name;
        }

        public String getInfo() {
            return info;
        }
    }
}
