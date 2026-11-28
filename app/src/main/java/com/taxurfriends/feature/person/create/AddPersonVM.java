package com.taxurfriends.feature.person.create;

import static com.taxurfriends.common.IdGen.genId;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.taxurfriends.domain.model.Person;
import com.taxurfriends.domain.repo.PersonRepo;
import com.taxurfriends.common.Callback;
import com.taxurfriends.common.OperationStatus;

public class AddPersonVM extends ViewModel {
    private final MutableLiveData<AddPerState> state;
    private final PersonRepo personRepo;
    private final String ownerId;

    public AddPersonVM(PersonRepo personRepo, String ownerId) {
        this.personRepo = personRepo;
        this.ownerId = ownerId;
        state = new MutableLiveData<>();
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
        return new Person(genId(), ownerId, name, info);
    }

    private void savePerson(Person tempPerson, String name, String info) {
        personRepo.save(tempPerson, new Callback() {
            @Override
            public void onSuccess(String s) {
                state.postValue(AddPerState.success(tempPerson, s));
            }

            @Override
            public void onError(Exception e) {
                state.postValue(AddPerState.error(tempPerson, name, info, e.getMessage()));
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
        private final String resultMessage;

        private AddPerState(OperationStatus status) {
            this.status = status;
            this.person = null;
            this.name = "";
            this.info = "";
            this.resultMessage = "";
        }

        private AddPerState(OperationStatus status, String name, String info) {
            this.status = status;
            this.name = name;
            this.info = info;
            this.person = null;
            this.resultMessage = "";
        }

        private AddPerState(OperationStatus status, Person person, String name, String info, String resultMessage) {
            this.status = status;
            this.person = person;
            this.name = name;
            this.info = info;
            this.resultMessage = resultMessage;
        }

        public static AddPerState idle() {
            return new AddPerState(OperationStatus.IDLE);
        }

        public static AddPerState idle(String name, String info) {
            return new AddPerState(OperationStatus.IDLE, name, info);
        }

        public static AddPerState loading(String name, String info) {
            return new AddPerState(OperationStatus.LOADING, name, info);
        }

        public static AddPerState success(Person person, String resultMessage) {
            return new AddPerState(OperationStatus.SUCCESS, person, person.getName(), person.getInfo(), resultMessage);
        }

        public static AddPerState error(Person person, String name, String info, String resultMessage) {
            return new AddPerState(OperationStatus.ERROR, person, name, info, resultMessage);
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
        public String getResultMessage() {
            return resultMessage;
        }
    }
}
