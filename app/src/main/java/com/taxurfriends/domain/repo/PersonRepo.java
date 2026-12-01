package com.taxurfriends.domain.repo;

import androidx.lifecycle.LiveData;

import com.taxurfriends.domain.model.Person;
import com.taxurfriends.common.Callback;

import java.util.List;

public interface PersonRepo {
    LiveData<List<Person>> observeByOwner(String userId);
    LiveData<Person> observeById(String personId);
    void save(Person person, Callback callback);
    void del(String personId, Callback callback);
}
