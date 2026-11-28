package com.taxurfriends.feature.person.create;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;

import com.taxurfriends.domain.repo.PersonRepo;
import com.taxurfriends.feature.BaseVMFactory;

public final class AddPersonVMFactory extends BaseVMFactory<AddPersonVM> {
    private final PersonRepo personRepo;
    private final String ownerId;

    public AddPersonVMFactory(PersonRepo personRepo, String ownerId) {
        super(AddPersonVM.class);
        this.personRepo = personRepo;
        this.ownerId = ownerId;
    }

    @Override
    protected AddPersonVM createViewModel() {
        return new AddPersonVM(personRepo, ownerId);
    }
}
