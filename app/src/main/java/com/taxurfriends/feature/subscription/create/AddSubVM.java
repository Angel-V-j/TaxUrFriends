package com.taxurfriends.feature.subscription.create;

import static com.taxurfriends.common.IdGen.genId;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.taxurfriends.common.Callback;
import com.taxurfriends.common.OperationStatus;
import com.taxurfriends.domain.model.PeriodType;
import com.taxurfriends.domain.model.Subscription;
import com.taxurfriends.domain.repo.SubRepo;

public class AddSubVM extends ViewModel {
    private final MutableLiveData<AddSubState> state;
    private final SubRepo subRepo;
    private final String ownerId, personId;

    public AddSubVM(SubRepo subRepo, String ownerId, String personId) {
        this.state = new MutableLiveData<>();
        this.state.setValue(AddSubState.idle());
        this.subRepo = subRepo;
        this.ownerId = ownerId;
        this.personId = personId;
    }

    public void onValueChanged(String name, int amount, int billPeriod, PeriodType perType,
                               long nextDate, long startDate, boolean isActive) {
        state.setValue(AddSubState.idle(name, amount, billPeriod, perType, nextDate, startDate, isActive));
    }

    private void saveSub(Subscription subTemp) {
        subRepo.save(subTemp, new Callback() {
            @Override
            public void onSuccess(String s) {
                state.postValue(AddSubState.success(subTemp, s));
            }

            @Override
            public void onError(Exception e) {
                state.postValue(AddSubState.error(subTemp, e.getMessage()));
            }
        });
    }

    private Subscription createSub(String name, int amount, int billPeriod, PeriodType perType,
                                   long nextDate, long startDate, boolean isActive) {
        return new Subscription(genId(), ownerId, personId, name, amount, billPeriod, perType, nextDate, startDate, isActive);
    }

    public void onSaveClicked() {
        AddSubState tempState = state.getValue();
        Subscription sub = null;
        try {
            sub = createSub(tempState.name, tempState.amount, tempState.billPeriod,
                    tempState.perType, tempState.nextDate, tempState.startDate, tempState.isActive);
            state.setValue(AddSubState.loading(sub));
            saveSub(sub);
        } catch (NullPointerException e) {
            state.setValue(AddSubState.error(sub, e.getMessage()));
        }
    }

    public LiveData<AddSubState> getState() {
        return state;
    }

    public static final class AddSubState {
        private final OperationStatus status;
        private final Subscription sub;
        private final String name;
        private final int amount;
        private final int billPeriod;
        private final PeriodType perType;
        private final long nextDate;
        private final long startDate;
        private final boolean isActive;
        private final String resultMessage;

        private AddSubState(OperationStatus status) {
            this.status = status;
            this.sub = null;
            this.name = "";
            this.amount = 0;
            this.billPeriod = 0;
            this.perType = PeriodType.MONTH;
            this.nextDate = 0;
            this.startDate = 0;
            this.isActive = false;
            this.resultMessage = "";
        }

        private AddSubState(OperationStatus status, String name, int amount, int billPeriod, PeriodType perType, long nextDate, long startDate, boolean isActive) {
            this.status = status;
            this.sub = null;
            this.name = name;
            this.amount = amount;
            this.billPeriod = billPeriod;
            this.perType = perType;
            this.nextDate = nextDate;
            this.startDate = startDate;
            this.isActive = isActive;
            this.resultMessage = "";
        }

        private AddSubState(OperationStatus status, Subscription sub) {
            this.status = status;
            this.sub = sub;
            this.name = sub.getName();
            this.amount = sub.getAmount();
            this.billPeriod = sub.getBillPeriod();
            this.perType = sub.getPerType();
            this.nextDate = sub.getNextDate();
            this.startDate = sub.getStartDate();
            this.isActive = sub.isActive();
            this.resultMessage = "";
        }

        private AddSubState(OperationStatus status, Subscription sub, String resultMessage) {
            this.status = status;
            this.sub = sub;
            this.name = sub.getName();
            this.amount = sub.getAmount();
            this.billPeriod = sub.getBillPeriod();
            this.perType = sub.getPerType();
            this.nextDate = sub.getNextDate();
            this.startDate = sub.getStartDate();
            this.isActive = sub.isActive();
            this.resultMessage = resultMessage;
        }

        public static AddSubState idle() {
            return new AddSubState(OperationStatus.IDLE);
        }

        public static AddSubState idle(String name, int amount,
                           int billPeriod, PeriodType perType, long nextDate,
                           long startDate, boolean isActive) {
            return new AddSubState(OperationStatus.IDLE, name, amount, billPeriod,
                    perType, nextDate, startDate, isActive);
        }

        public static AddSubState loading(Subscription sub) {
            return new AddSubState(OperationStatus.LOADING, sub);
        }

        public static AddSubState success(Subscription sub, String resultMessage) {
            return new AddSubState(OperationStatus.SUCCESS, sub, resultMessage);
        }

        public static AddSubState error(Subscription sub, String resultMessage) {
            return new AddSubState(OperationStatus.ERROR, sub, resultMessage);
        }

        public OperationStatus getStatus() {
            return status;
        }

        public Subscription getSub() {
            return sub;
        }

        public String getName() {
            return name;
        }

        public int getAmount() {
            return amount;
        }

        public int getBillPeriod() {
            return billPeriod;
        }

        public PeriodType getPerType() {
            return perType;
        }

        public long getNextDate() {
            return nextDate;
        }

        public long getStartDate() {
            return startDate;
        }

        public boolean isActive() {
            return isActive;
        }

        public String getResultMessage() {
            return resultMessage;
        }
    }
}
