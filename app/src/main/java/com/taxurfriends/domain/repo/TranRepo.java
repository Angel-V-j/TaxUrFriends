package com.taxurfriends.domain.repo;

import androidx.lifecycle.LiveData;

import com.taxurfriends.domain.model.Transaction;
import com.taxurfriends.common.Callback;

import java.util.List;

public interface TranRepo {
    LiveData<List<Transaction>> observeByOwner(String userId);
    LiveData<List<Transaction>> observeByPerson(String personId);
    LiveData<List<Transaction>> observeBySub(String subId);
    void save(Transaction tran, Callback callback);
    void del(String tranId, Callback callback);
}
