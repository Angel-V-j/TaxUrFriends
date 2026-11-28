package com.taxurfriends.feature.transaction.create;

import static com.taxurfriends.common.IdGen.genId;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.taxurfriends.common.Callback;
import com.taxurfriends.common.OperationStatus;
import com.taxurfriends.domain.model.BillingType;
import com.taxurfriends.domain.model.Transaction;
import com.taxurfriends.domain.repo.TranRepo;

public class AddTranVM extends ViewModel {
    private final MutableLiveData<AddTranState> state = new MutableLiveData<>();
    private final TranRepo tranRepo;
    private final String ownerId;
    private final String personId;
    private final String subId;

    public AddTranVM(TranRepo tranRepo, String ownerId, String personId, String subId) {
        this.tranRepo = tranRepo;
        this.ownerId = ownerId;
        this.personId = personId;
        this.subId = subId;
        state.setValue(AddTranState.idle());
    }

    public LiveData<AddTranState> getState() { return state; }

    public void onValueChanged(int amount, BillingType billingType, long date, String description) {
        state.setValue(AddTranState.idle(amount, billingType, date, description));
    }

    public void onSaveClicked() {
        AddTranState current = state.getValue();
        if (current == null) return;

        Transaction transaction = new Transaction(
                genId(), ownerId, personId, subId,
                current.getAmount(), current.getBillingType(),
                current.getDate(), current.getDescription()
        );
        state.setValue(AddTranState.loading(transaction));
        tranRepo.save(transaction, new Callback() {
            @Override public void onSuccess(String message) {
                state.postValue(AddTranState.success(transaction, message));
            }

            @Override public void onError(Exception exception) {
                state.postValue(AddTranState.error(transaction, exception.getMessage()));
            }
        });
    }

    public static final class AddTranState {
        private final OperationStatus status;
        private final Transaction transaction;
        private final int amount;
        private final BillingType billingType;
        private final long date;
        private final String description;
        private final String resultMessage;

        private AddTranState(OperationStatus status) {
            this(status, null, 0, BillingType.PAYMENT, 0L, "", "");
        }

        private AddTranState(OperationStatus status, int amount, BillingType billingType,
                             long date, String description) {
            this(status, null, amount, billingType, date, description, "");
        }

        private AddTranState(OperationStatus status, Transaction transaction, String message) {
            this(status, transaction,
                    transaction == null ? 0 : transaction.getAmount(),
                    transaction == null ? BillingType.PAYMENT : transaction.getBillingType(),
                    transaction == null ? 0L : transaction.getDate(),
                    transaction == null ? "" : transaction.getDescription(), message);
        }

        private AddTranState(OperationStatus status, Transaction transaction, int amount,
                             BillingType billingType, long date, String description,
                             String resultMessage) {
            this.status = status;
            this.transaction = transaction;
            this.amount = amount;
            this.billingType = billingType == null ? BillingType.PAYMENT : billingType;
            this.date = date;
            this.description = description == null ? "" : description;
            this.resultMessage = resultMessage == null ? "" : resultMessage;
        }

        public static AddTranState idle() { return new AddTranState(OperationStatus.IDLE); }

        public static AddTranState idle(int amount, BillingType billingType,
                                        long date, String description) {
            return new AddTranState(OperationStatus.IDLE, amount, billingType, date, description);
        }

        public static AddTranState loading(Transaction transaction) {
            return new AddTranState(OperationStatus.LOADING, transaction, "");
        }

        public static AddTranState success(Transaction transaction, String message) {
            return new AddTranState(OperationStatus.SUCCESS, transaction, message);
        }

        public static AddTranState error(Transaction transaction, String message) {
            return new AddTranState(OperationStatus.ERROR, transaction, message);
        }

        public OperationStatus getStatus() { return status; }
        public Transaction getTransaction() { return transaction; }
        public int getAmount() { return amount; }
        public BillingType getBillingType() { return billingType; }
        public long getDate() { return date; }
        public String getDescription() { return description; }
        public String getResultMessage() { return resultMessage; }
    }
}
