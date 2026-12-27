package com.example.hw6;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

public class StartFragment extends Fragment {
    public StartFragment() { super(R.layout.frag_start); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle saved) {
        super.onViewCreated(view, saved);
        WorkViewModel vm = new ViewModelProvider(requireActivity()).get(WorkViewModel.class);
        Button start = view.findViewById(R.id.btnStart);
        Button cancel = view.findViewById(R.id.btnCancel);
        Button music = view.findViewById(R.id.btnMusic);
        TextView label = view.findViewById(R.id.musicLabel);
        start.setOnClickListener(v -> { if (vm.start()) ((MainActivity)requireActivity()).showProgress(); });
        cancel.setOnClickListener(v -> { vm.cancel(); ((MainActivity)requireActivity()).showProgress(); });
        music.setOnClickListener(v -> ((MainActivity)requireActivity()).chooseMusic());
        vm.state().observe(getViewLifecycleOwner(), s -> {
            start.setEnabled(!s.active());
            cancel.setEnabled(s.active());
            music.setEnabled(!s.active());
        });
        vm.musicLabel().observe(getViewLifecycleOwner(), label::setText);
    }
}
