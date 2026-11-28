package com.taxurfriends.feature.transaction.create;

import com.taxurfriends.domain.repo.TranRepo;
import com.taxurfriends.feature.BaseVMFactory;

public class AddTranVMFactory extends BaseVMFactory<AddTranVM> {
    private final TranRepo tranRepo;
    private final String ownerId;
    private final String personId;
    private final String subId;

    protected AddTranVMFactory(TranRepo tranRepo, String ownerId,
                               String personId, String subId) {
        super(AddTranVM.class);
        this.tranRepo = tranRepo;
        this.ownerId = ownerId;
        this.personId = personId;
        this.subId = subId;
    }

    @Override
    protected AddTranVM createViewModel() {
        return new AddTranVM(tranRepo, ownerId, personId, subId);
    }
}
