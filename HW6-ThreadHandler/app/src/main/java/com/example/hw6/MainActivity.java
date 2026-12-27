package com.example.hw6;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Paint;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

public class MainActivity extends FragmentActivity {
    private static final int PICK_MUSIC = 101;
    private WorkViewModel vm;
    private ViewPager2 pager;
    private TextView[] tabs;
    private ViewPager2.OnPageChangeCallback callback;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        vm = new ViewModelProvider(this).get(WorkViewModel.class);
        pager = findViewById(R.id.pager);
        tabs = new TextView[]{findViewById(R.id.tabStart),findViewById(R.id.tabProgress),findViewById(R.id.tabResult)};
        pager.setAdapter(new FragmentStateAdapter(this) {
            @Override public int getItemCount() { return 3; }
            @NonNull @Override public Fragment createFragment(int position) {
                if (position == 0) return new StartFragment();
                if (position == 1) return new ProgressFragment();
                return new ResultFragment();
            }
        });
        for (int i=0;i<tabs.length;i++) {
            final int position = i;
            tabs[i].setOnClickListener(v -> pager.setCurrentItem(position, true));
        }
        callback = new ViewPager2.OnPageChangeCallback() {
            @Override public void onPageSelected(int position) { styleTabs(position); }
        };
        pager.registerOnPageChangeCallback(callback);
        styleTabs(pager.getCurrentItem());
    }

    private void styleTabs(int selected) {
        for (int i=0;i<tabs.length;i++) {
            tabs[i].setSelected(i == selected);
            tabs[i].setTextColor(Color.parseColor(i == selected ? "#6750A4" : "#575260"));
            tabs[i].setPaintFlags(i == selected ? tabs[i].getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG
                    : tabs[i].getPaintFlags() & ~Paint.UNDERLINE_TEXT_FLAG);
        }
    }

    void showProgress() { pager.setCurrentItem(1, true); }

    void chooseMusic() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("audio/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        try { startActivityForResult(intent, PICK_MUSIC); }
        catch (android.content.ActivityNotFoundException ex) { vm.reportAudio("裝置沒有可用的音檔選擇器"); }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != PICK_MUSIC || result != Activity.RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try { getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION); }
        catch (SecurityException ignored) { /* session grant can still be used */ }
        vm.setMusic(uri);
    }

    @Override protected void onDestroy() {
        if (pager != null && callback != null) pager.unregisterOnPageChangeCallback(callback);
        super.onDestroy();
    }
}
