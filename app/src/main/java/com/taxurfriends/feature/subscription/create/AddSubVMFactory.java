package com.taxurfriends.feature.subscription.create;

import com.taxurfriends.domain.repo.SubRepo;
import com.taxurfriends.feature.BaseVMFactory;

public class AddSubVMFactory extends BaseVMFactory<AddSubVM> {
    private final SubRepo subRepo;
    private final String ownerId, personId;
    protected AddSubVMFactory(SubRepo subRepo, String ownerId, String personId) {
        super(AddSubVM.class);
        this.subRepo = subRepo;
        this.ownerId = ownerId;
        this.personId = personId;
    }

    @Override
    protected AddSubVM createViewModel() {
        return new AddSubVM(subRepo, ownerId, personId);
    }
}
