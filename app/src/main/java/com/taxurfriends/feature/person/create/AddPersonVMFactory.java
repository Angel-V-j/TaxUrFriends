package com.taxurfriends.feature.person.create;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;

import com.taxurfriends.domain.repo.PersonRepo;
public final class AddPersonVMFactory implements ViewModelProvider.Factory {
    private final PersonRepo personRepo;
    private final String ownerId;

    public AddPersonVMFactory(PersonRepo personRepo, String ownerId) {
        this.personRepo = personRepo;
        this.ownerId = ownerId;
    }

    @NonNull
    @Override
    @SuppressWarnings("unchecked")
    public <T extends androidx.lifecycle.ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(AddPersonVM.class)) {
            return (T) new AddPersonVM(personRepo, ownerId);
        }
        throw new IllegalArgumentException("Unknown ViewModel class: " + modelClass.getName());
    }
}
