package com.taxurfriends.feature.transaction.create;

import com.taxurfriends.domain.repo.TranRepo;
import com.taxurfriends.domain.repo.SubRepo;
import com.taxurfriends.feature.BaseVMFactory;

public class AddTranVMFactory extends BaseVMFactory<AddTranVM> {
    private final TranRepo tranRepo;
    private final SubRepo subRepo;
    private final String ownerId;
    private final String personId;

    protected AddTranVMFactory(TranRepo tranRepo, SubRepo subRepo,
                               String ownerId, String personId) {
        super(AddTranVM.class);
        this.tranRepo = tranRepo;
        this.subRepo = subRepo;
        this.ownerId = ownerId;
        this.personId = personId;
    }

    @Override
    protected AddTranVM createViewModel() {
        return new AddTranVM(tranRepo, subRepo, ownerId, personId);
    }
}
