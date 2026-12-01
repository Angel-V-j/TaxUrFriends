package com.taxurfriends.feature.person;

import com.taxurfriends.domain.model.Person;
import com.taxurfriends.domain.repo.PersonRepo;
import com.taxurfriends.domain.repo.SubRepo;
import com.taxurfriends.domain.repo.TranRepo;
import com.taxurfriends.feature.BaseVMFactory;

public class PersonVMFactory extends BaseVMFactory<PersonVM> {
    private final PersonRepo personRepo;
    private final SubRepo subRepo;
    private final TranRepo tranRepo;
    private final String personId;
    protected PersonVMFactory(PersonRepo personRepo, SubRepo subRepo, TranRepo tranRepo, String personId) {
        super(PersonVM.class);
        this.personRepo = personRepo;
        this.subRepo = subRepo;
        this.tranRepo = tranRepo;
        this.personId = personId;
    }

    @Override
    protected PersonVM createViewModel() {
        return new PersonVM(personRepo, subRepo, tranRepo, personId);
    }
}
