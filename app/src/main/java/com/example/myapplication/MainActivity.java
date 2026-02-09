package com.example.myapplication;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.myapplication.databinding.ActivityMainBinding;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupBottomNavigation();
        // Показываем расписание по умолчанию (стартовый экран)
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new BasicScheduleFragmentFinal())
                    .commit();
            // Устанавливаем активным пункт "Расписание" в навигации
            binding.bottomNavigation.setSelectedItemId(R.id.navigation_schedule);
        }
    }

    private void setupBottomNavigation() {
        BottomNavigationView navView = binding.bottomNavigation;
        navView.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            
            if (item.getItemId() == R.id.navigation_profile) {
                selectedFragment = new ProfileFragment();
            } else if (item.getItemId() == R.id.navigation_schedule) {
                selectedFragment = new BasicScheduleFragmentFinal();
            } else if (item.getItemId() == R.id.navigation_university) {
                selectedFragment = new BasicUniversityFragment();
            }
            
            if (selectedFragment != null) {
                getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
            
            return true;
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}