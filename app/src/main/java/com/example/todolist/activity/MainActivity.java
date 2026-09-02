package com.example.todolist.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;

import com.example.todolist.R;
import com.example.todolist.adapter.ViewPagerAdapter;
import com.example.todolist.util.PreferenceUtil;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private ViewPager2 viewPager;
    private BottomNavigationView bottomNav;
    private DrawerLayout drawerLayout;
    private NavigationView navView;
    private TextView tvNavUsername;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 检查登录状态
        PreferenceUtil prefs = PreferenceUtil.getInstance(this);
        if (!prefs.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        initViews();
        setupDrawer();
        setupViewPager();
        setupBottomNav();
        updateNavHeader();
    }

    private void initViews() {
        viewPager = findViewById(R.id.view_pager);
        bottomNav = findViewById(R.id.bottom_nav);
        drawerLayout = findViewById(R.id.drawer_layout);
        navView = findViewById(R.id.nav_view);
    }

    private void setupDrawer() {
        navView.setNavigationItemSelectedListener(this);
        View headerView = navView.getHeaderView(0);
        tvNavUsername = headerView.findViewById(R.id.nav_username);
        headerView.setOnClickListener(v -> {
            PreferenceUtil prefs = PreferenceUtil.getInstance(this);
            if (!prefs.isLoggedIn()) {
                startActivity(new Intent(this, LoginActivity.class));
            }
        });
    }

    private void updateNavHeader() {
        PreferenceUtil prefs = PreferenceUtil.getInstance(this);
        String username = prefs.getCurrentUser();
        if (tvNavUsername != null && username != null && !username.isEmpty()) {
            tvNavUsername.setText(username);
        }
    }

    private void setupViewPager() {
        ViewPagerAdapter adapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(adapter);
        viewPager.setUserInputEnabled(false);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                updateBottomNav(position);
            }
        });
    }

    private void updateBottomNav(int position) {
        int itemId;
        switch (position) {
            case 0: itemId = R.id.nav_habit; break;
            case 1: itemId = R.id.nav_todo; break;
            case 2: itemId = R.id.nav_focus; break;
            case 3: itemId = R.id.nav_profile; break;
            default: itemId = R.id.nav_habit;
        }
        bottomNav.setSelectedItemId(itemId);
    }

    private void setupBottomNav() {
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_habit) {
                viewPager.setCurrentItem(0);
                return true;
            } else if (id == R.id.nav_todo) {
                viewPager.setCurrentItem(1);
                return true;
            } else if (id == R.id.nav_focus) {
                viewPager.setCurrentItem(2);
                return true;
            } else if (id == R.id.nav_profile) {
                viewPager.setCurrentItem(3);
                return true;
            }
            return false;
        });
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_todo_list) {
            viewPager.setCurrentItem(1);
        } else if (id == R.id.nav_completed) {
            Toast.makeText(this, "已完成列表", Toast.LENGTH_SHORT).show();
        } else if (id == R.id.nav_stats) {
            startActivity(new Intent(this, TodoStatsActivity.class));
        } else if (id == R.id.nav_chat) {
            startActivity(new Intent(this, ChatActivity.class));
        } else if (id == R.id.nav_location) {
            startActivity(new Intent(this, MapActivity.class));
        } else if (id == R.id.nav_media) {
            startActivity(new Intent(this, MediaActivity.class));
        } else if (id == R.id.nav_network) {
            startActivity(new Intent(this, NetworkActivity.class));
        } else if (id == R.id.nav_settings) {
            startActivity(new Intent(this, SettingsActivity.class));
        } else if (id == R.id.nav_logout) {
            logout();
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void logout() {
        PreferenceUtil.getInstance(this).clearUser();
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    /**
     * 打开侧边栏
     */
    public void openDrawer() {
        if (drawerLayout != null) {
            drawerLayout.openDrawer(GravityCompat.START);
        }
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }


}