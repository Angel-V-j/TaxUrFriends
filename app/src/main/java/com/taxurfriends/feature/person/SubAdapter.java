package com.taxurfriends.feature.person;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.taxurfriends.R;
import com.taxurfriends.domain.model.Subscription;

import java.util.ArrayList;
import java.util.List;

public class SubAdapter extends RecyclerView.Adapter<SubAdapter.SubViewHolder>{
    private final ArrayList<Subscription> subs = new ArrayList<>();
    public SubAdapter(List<Subscription> subs) {
        if (subs != null)
            this.subs.addAll(subs);
    }

    @NonNull
    @Override
    public SubAdapter.SubViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subscription, parent, false);
        return new SubViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull SubAdapter.SubViewHolder holder, int position) {
        holder.bind(subs.get(position));
    }

    @Override
    public int getItemCount() {
        return subs.size();
    }

    public void updateAdapter(List<Subscription> newSubs) {
        this.subs.clear();
        if (newSubs != null)
            this.subs.addAll(newSubs);

        notifyDataSetChanged();
    }

    public static class SubViewHolder extends RecyclerView.ViewHolder {
        private final TextView subName, price, period;

        public SubViewHolder(@NonNull View itemView) {
            super(itemView);
            subName = itemView.findViewById(R.id.subscription_name);
            price = itemView.findViewById(R.id.subscription_price);
            period = itemView.findViewById(R.id.subscription_period);
        }

        public void bind(Subscription sub) {
            subName.setText(sub.getName());
            price.setText(sub.getAmount()+ " €");
            period.setText(sub.getBillPeriod() + " " + sub.getPerType().name());
        }
    }
}
