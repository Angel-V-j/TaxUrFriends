package com.taxurfriends.domain.repo;

import androidx.lifecycle.LiveData;

import com.taxurfriends.domain.model.Subscription;
import com.taxurfriends.common.Callback;

import java.util.List;

public interface SubRepo {
    LiveData<List<Subscription>> observeByOwner(String userId);
    LiveData<List<Subscription>> observeByPerson(String personId);
    void save(Subscription sub, Callback callback);
    void del(String subsId, Callback callback);
}
