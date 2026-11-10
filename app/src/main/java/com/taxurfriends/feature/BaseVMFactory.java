package com.taxurfriends.feature;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

public abstract class BaseVMFactory<T extends ViewModel>
        implements ViewModelProvider.Factory {

    private final Class<T> viewModelClass;

    protected BaseVMFactory(Class<T> viewModelClass) {
        this.viewModelClass = viewModelClass;
    }

    protected abstract T createViewModel();

    @Nullable
    @Override
    public <V extends ViewModel> V create(@NonNull Class<V> modelClass) {
        if (!viewModelClass.equals(modelClass)) {
            throw new IllegalArgumentException(
                    "Unknown ViewModel class: " + modelClass.getName()
            );
        }

        return modelClass.cast(createViewModel());
    }
}