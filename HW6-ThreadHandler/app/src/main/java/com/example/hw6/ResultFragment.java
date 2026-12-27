package com.example.hw6;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

public class ResultFragment extends Fragment {
    public ResultFragment() { super(R.layout.frag_result); }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle saved) {
        super.onViewCreated(view, saved);
        WorkViewModel vm = new ViewModelProvider(requireActivity()).get(WorkViewModel.class);
        TextView mark = view.findViewById(R.id.resultMark);
        TextView status = view.findViewById(R.id.resultStatus);
        TextView detail = view.findViewById(R.id.resultDetail);
        vm.state().observe(getViewLifecycleOwner(), s -> {
            status.setText(s.status());
            switch (s.phase) {
                case FINISHED: mark.setText("✓"); detail.setText("完成 100%"); break;
                case CANCELED: mark.setText("×"); detail.setText("已停止於 " + s.progress + "%"); break;
                case PREPARING: mark.setText("…"); detail.setText("等待背景工作開始"); break;
                case WORKING: mark.setText("↻"); detail.setText("背景工作執行中"); break;
                default: mark.setText("○"); detail.setText("尚未開始");
            }
        });
    }
}
