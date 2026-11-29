package com.taxurfriends.feature.transaction.create;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.taxurfriends.domain.model.Subscription;

import java.util.ArrayList;
import java.util.List;

public class SubscriptionSpinnerAdapter extends ArrayAdapter<Subscription> {
    public SubscriptionSpinnerAdapter(@NonNull Context context) {
        super(context, android.R.layout.simple_spinner_item, new ArrayList<>());
        setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
    }

    public void update(List<Subscription> subscriptions) {
        clear();
        if (subscriptions != null) {
            addAll(subscriptions);
        }
        notifyDataSetChanged();
    }

    public int indexOfId(String subscriptionId) {
        if (subscriptionId == null) return -1;
        for (int i = 0; i < getCount(); i++) {
            Subscription subscription = getItem(i);
            if (subscription != null && subscriptionId.equals(subscription.getId())) {
                return i;
            }
        }
        return -1;
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        return bindText(super.getView(position, convertView, parent), position);
    }

    @Override
    public View getDropDownView(int position, @Nullable View convertView,
                                @NonNull ViewGroup parent) {
        return bindText(super.getDropDownView(position, convertView, parent), position);
    }

    private View bindText(View view, int position) {
        if (view instanceof TextView) {
            Subscription subscription = getItem(position);
            ((TextView) view).setText(subscription == null ? "" : subscription.getName());
        }
        return view;
    }
}
