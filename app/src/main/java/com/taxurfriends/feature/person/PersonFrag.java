package com.taxurfriends.feature.person;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.taxurfriends.R;
import com.taxurfriends.common.OperationStatus;
import com.taxurfriends.data.local.LocalDB;
import com.taxurfriends.data.local.repo.PersonLocalRepo;
import com.taxurfriends.data.local.repo.SubLocalRepo;
import com.taxurfriends.data.local.repo.TranLocalRepo;
import com.taxurfriends.domain.model.Person;
import com.taxurfriends.domain.model.Subscription;
import com.taxurfriends.domain.model.Transaction;
import com.taxurfriends.domain.repo.PersonRepo;
import com.taxurfriends.domain.repo.SubRepo;
import com.taxurfriends.domain.repo.TranRepo;
import com.taxurfriends.feature.subscription.create.AddSubFrag;
import com.taxurfriends.feature.transaction.create.AddTranFrag;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class PersonFrag extends Fragment {
    private static final String ARG_OWNER_ID = "owner_id";
    private static final String ARG_PERSON_ID = "person_id";
    private String ownerId;
    private String personId;
    private TextView personName, personWallet, personInfo, statusTextSub, statusTextTran;
    private SubAdapter subAdapter;
    private TranAdapter tranAdapter;
    private RecyclerView subRecycler;
    private RecyclerView tranRecycler;
    private Button addSub, addTran, editPerson, delPerson;
    private Person person;
    private final List<Subscription> subs = new ArrayList<>();
    private final List<Transaction> trans = new ArrayList<>();
    private PersonVM vm;

    public static PersonFrag newInstance(String ownerId, String personId) {
        PersonFrag fragment = new PersonFrag();
        Bundle arguments = new Bundle();
        arguments.putString(ARG_OWNER_ID, ownerId);
        arguments.putString(ARG_PERSON_ID, personId);
        fragment.setArguments(arguments);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_person, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        init(view);
        initDataAndVM();
    }

    private void init(@NonNull View view) {
        statusTextSub = view.findViewById(R.id.subscriptions_title);
        statusTextTran = view.findViewById(R.id.transactions_history_title);
        personName = view.findViewById(R.id.person_name);
        personWallet = view.findViewById(R.id.person_balance);
        personInfo = view.findViewById(R.id.person_info);
        subRecycler = view.findViewById(R.id.subscriptions_recycler);
        tranRecycler = view.findViewById(R.id.transactions_recycler);
        addSub = view.findViewById(R.id.add_subscription_button);
        addTran = view.findViewById(R.id.add_transaction_button);
        editPerson = view.findViewById(R.id.edit_person_button);
        delPerson = view.findViewById(R.id.delete_person_button);
        subAdapter = new SubAdapter(subs);
        tranAdapter = new TranAdapter(trans, subs);

        ownerId = requireArguments().getString(ARG_OWNER_ID);
        if (ownerId == null || ownerId.trim().isEmpty())
            throw new IllegalStateException("PersonFrag requires an owner ID");

        personId = requireArguments().getString(ARG_PERSON_ID);
        if (personId == null || personId.trim().isEmpty())
            throw new IllegalStateException("PersonFrag requires an person ID");

        subRecycler.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        tranRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        subRecycler.setAdapter(subAdapter);
        tranRecycler.setAdapter(tranAdapter);

        addSub.setOnClickListener(v -> openAddSubFrag());
        addTran.setOnClickListener(v -> openAddTranFrag());
        editPerson.setOnClickListener(v -> setEditPerson());
        delPerson.setOnClickListener(v -> setDelPerson());
    }

    private void initDataAndVM() {
        LocalDB db = LocalDB.getInstance(requireContext());
        PersonRepo personRepo = new PersonLocalRepo(db.personDao(), db.getQueryExecutor());
        SubRepo subRepo = new SubLocalRepo(db.subDao(), db.getQueryExecutor());
        TranRepo tranRepo = new TranLocalRepo(db.tranDao(), db.getQueryExecutor());
        PersonVMFactory factory = new PersonVMFactory(personRepo, subRepo, tranRepo, personId);
        vm = new ViewModelProvider(this, factory).get(PersonVM.class);
        vm.getState().observe(getViewLifecycleOwner(), this::renderState);
        vm.init();
    }

    private void renderState(PersonVM.PersonState state) {
        if (state.getStatus() == OperationStatus.LOADING) {
            statusTextSub.setText("Loading...");
            statusTextTran.setText("Loading...");
            this.person = Objects.requireNonNull(vm.getState().getValue()).getPerson();
            return;
        }

        if (state.getStatus() == OperationStatus.SUCCESS) {
            personName.setText(state.getPerson().getName());
            personInfo.setText(state.getPerson().getInfo());
            statusTextSub.setText(
                    state.getSubscriptions().isEmpty()
                            ? "No subscriptions yet"
                            : "Subscriptions"
            );
            renderSubs(state.getSubscriptions());
            statusTextTran.setText(
                    state.getTransactions().isEmpty()
                            ? "No transactions yet"
                            : "Transactions"
            );
            renderTrans(state.getTransactions());
            return;
        }

        statusTextSub.setText("Could not load subscriptions");
        statusTextTran.setText("Could not load transactions");
    }

    private void renderSubs(List<Subscription> subs) {
        this.subs.clear();
        if (subs != null)
            this.subs.addAll(subs);

        subAdapter.updateAdapter(this.subs);
        tranAdapter.updateAdapter(this.trans, this.subs);
    }

    private void renderTrans(List<Transaction> trans) {
        this.trans.clear();
        if (trans != null)
            this.trans.addAll(trans);

        tranAdapter.updateAdapter(this.trans, this.subs);
    }

    private void openAddSubFrag() {
        AddSubFrag fragment = AddSubFrag.newInstance(ownerId, person.getId());
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack("person_to_add_sub")
                .commit();
        //TODO В момента отваря AddSubFrag, което е добре за тестване, но накрая трябва да отваря SubFrag, който ще показва всички сегашни Subscription-и на Потребителя, от които ще може той да избира
    }

    private void openAddTranFrag() {
        AddTranFrag fragment = AddTranFrag.newInstance(ownerId, person.getId());
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack("person_to_add_tran")
                .commit();
    }

    private void setEditPerson() {
        //TODO Отвори AddPersonFrag и го провери дали става за edit, ако не рефакторирай
    }

    private void setDelPerson() {
        //TODO Рефакторирай VM така че да може да триеш и след това връщай се към HomeFrag
    }
}