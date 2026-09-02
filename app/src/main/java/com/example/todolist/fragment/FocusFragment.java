package com.example.todolist.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.todolist.R;
import com.example.todolist.activity.AddFocusActivity;
import com.example.todolist.activity.FocusTimerActivity;
import com.example.todolist.activity.GestureFocusTimerActivity;

/**专注/番茄钟界面**/
public class FocusFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_focus, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 菜单按钮点击 - 打开侧边栏
        ImageButton btnMenu = view.findViewById(R.id.btn_menu);
        if (btnMenu != null) {
            btnMenu.setOnClickListener(v -> {
                if (getActivity() instanceof com.example.todolist.activity.MainActivity) {
                    ((com.example.todolist.activity.MainActivity) getActivity()).openDrawer();
                }
            });
        }

        // 原有：普通番茄钟入口
        view.findViewById(R.id.card_focus).setOnClickListener(v -> {
            startActivity(new Intent(getContext(), FocusTimerActivity.class));
        });
        // AI手势番茄钟入口
        view.findViewById(R.id.card_gesture_focus).setOnClickListener(v -> {
            startActivity(new Intent(getContext(), GestureFocusTimerActivity.class));
        });

        // 添加创建专注按钮
         view.findViewById(R.id.btn_add_focus).setOnClickListener(v -> {
             startActivity(new Intent(getContext(), AddFocusActivity.class));
         });
    }
}