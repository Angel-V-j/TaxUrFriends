package com.taxurfriends.feature.home;

import com.taxurfriends.domain.repo.PersonRepo;
import com.taxurfriends.feature.BaseVMFactory;

public class HomeVMFactory extends BaseVMFactory<HomeVM> {
    private final PersonRepo personRepo;
    private final String ownerId;

    public HomeVMFactory(PersonRepo personRepo, String ownerId) {
        super(HomeVM.class);
        this.personRepo = personRepo;
        this.ownerId = ownerId;
    }


    @Override
    protected HomeVM createViewModel() {
        return new HomeVM(personRepo, ownerId);
    }
}
