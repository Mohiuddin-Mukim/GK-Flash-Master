package com.example.gkflashmaster.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class SplashViewModel extends ViewModel {

    private final MutableLiveData<Boolean> isDataReady = new MutableLiveData<>(false);

    public LiveData<Boolean> getIsDataReady() {
        return isDataReady;
    }

    // Simulate loading, but here just set true (you can make async if needed)
    public void loadData() {
        isDataReady.setValue(true);  // Data loading done
    }
}
