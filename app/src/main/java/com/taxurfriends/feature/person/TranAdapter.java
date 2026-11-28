package com.taxurfriends.feature.person;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.taxurfriends.R;
import com.taxurfriends.domain.model.Subscription;
import com.taxurfriends.domain.model.Transaction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class TranAdapter extends RecyclerView.Adapter<TranAdapter.TranViewHolder>{
    private final ArrayList<Transaction> trans = new ArrayList<>();
    private final ArrayList<Subscription> subs = new ArrayList<>();
    public TranAdapter(List<Transaction> trans, List<Subscription> subs) {
        if (trans != null)
            this.trans.addAll(trans);
        if (subs != null)
            this.subs.addAll(subs);
    }

    @NonNull
    @Override
    public TranAdapter.TranViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_transaction, parent, false);
        return new TranViewHolder(itemView, subs);
    }

    @Override
    public void onBindViewHolder(@NonNull TranAdapter.TranViewHolder holder, int position) {
        holder.bind(trans.get(position));
    }

    @Override
    public int getItemCount() {
        return trans.size();
    }

    public void updateAdapter(List<Transaction> newTrans, List<Subscription> newSubs) {
        this.trans.clear();
        this.subs.clear();
        if (newTrans != null)
            this.trans.addAll(newTrans);
        if (newSubs != null)
            this.subs.addAll(newSubs);

        notifyDataSetChanged();
    }

    public static class TranViewHolder extends RecyclerView.ViewHolder {
        private final TextView subName, type, amount, date;
        private final List<Subscription> subs;

        public TranViewHolder(@NonNull View itemView, List<Subscription> subs) {
            super(itemView);
            subName = itemView.findViewById(R.id.transaction_subName);
            type = itemView.findViewById(R.id.transaction_type);
            amount = itemView.findViewById(R.id.transaction_amount);
            date = itemView.findViewById(R.id.transaction_date);
            this.subs = subs == null ? Collections.emptyList() : subs;
        }

        public void bind(Transaction tran) {
            Optional<Subscription> tempSub = subs.stream()
                    .filter(sub -> sub.getId()
                            .equals(tran.getSubId()))
                    .findFirst();
            if (tempSub.isPresent())
                subName.setText(tempSub.get().getName());
            else
                subName.setText("Subscription is not found!");

            type.setText(tran.getBillingType().name());
            amount.setText(tran.getAmount() + " €");
            date.setText(String.valueOf(Math.toIntExact(tran.getDate())));
        }
    }
}
