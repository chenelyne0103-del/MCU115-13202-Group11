package com.example.hw6;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

public class ProgressFragment extends Fragment {
    public ProgressFragment() { super(R.layout.frag_progress); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle saved) {
        super.onViewCreated(view, saved);
        WorkViewModel vm = new ViewModelProvider(requireActivity()).get(WorkViewModel.class);
        CircleProgressView circle = view.findViewById(R.id.progressCircle);
        TextView status = view.findViewById(R.id.progressStatus);
        TextView audio = view.findViewById(R.id.audioStatus);
        vm.state().observe(getViewLifecycleOwner(), s -> {
            circle.setProgress(s.progress);
            status.setText(s.status());
        });
        vm.audioStatus().observe(getViewLifecycleOwner(), audio::setText);
    }
}
