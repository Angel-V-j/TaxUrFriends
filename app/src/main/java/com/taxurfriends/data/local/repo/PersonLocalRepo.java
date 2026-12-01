package com.taxurfriends.data.local.repo;

import static com.taxurfriends.data.local.mapper.PersonMapper.toDomain;
import static com.taxurfriends.data.local.mapper.PersonMapper.toEntity;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Transformations;

import com.taxurfriends.data.local.dao.PersonDao;
import com.taxurfriends.data.local.mapper.PersonMapper;
import com.taxurfriends.domain.model.Person;
import com.taxurfriends.domain.repo.PersonRepo;
import com.taxurfriends.common.Callback;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

public class PersonLocalRepo implements PersonRepo {
    private final PersonDao personDao;
    private final Executor executor;

    public PersonLocalRepo(PersonDao personDao, Executor executor) {
        this.personDao = personDao;
        this.executor = executor;
    }

    @Override
    public LiveData<List<Person>> observeByOwner(String userId) {
        return Transformations.map(
                personDao.observeByOwner(userId),
                e -> e.stream()
                        .map(PersonMapper::toDomain)
                        .collect(Collectors.toList())
                );
    }

    @Override
    public LiveData<Person> observeById(String personId) {
        return Transformations.map(personDao.observeById(personId), PersonMapper::toDomain);
    }

    @Override
    public void save(Person person, Callback callback) {
        executor.execute(() -> {
            try {
                personDao.save(toEntity(person));
                callback.onSuccess("Person was saved successfully!");
            } catch (Exception e) {
                callback.onError(e);
            }
        });
    }


    @Override
    public void del(String personId, Callback callback) {
        executor.execute(() -> {
            try {
                personDao.delById(personId);
                callback.onSuccess("Person was deleted successfully!");
            } catch (Exception e) {
                callback.onError(e);
            }
        });
    }
}
