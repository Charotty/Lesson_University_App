package com.example.myapplication;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.myapplication.databinding.FragmentUniversityBinding;

public class UniversityFragment extends Fragment {

    private FragmentUniversityBinding binding;
    private static final String UNIVERSITY_URL = "https://kursksu.ru/";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentUniversityBinding.inflate(inflater, container, false);
        
        setupWebView();
        setupClickListeners();
        loadWebsite();
        
        return binding.getRoot();
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void setupWebView() {
        binding.webview.getSettings().setJavaScriptEnabled(true);
        binding.webview.getSettings().setDomStorageEnabled(true);
        binding.webview.getSettings().setLoadWithOverviewMode(true);
        binding.webview.getSettings().setUseWideViewPort(true);
        binding.webview.getSettings().setBuiltInZoomControls(true);
        binding.webview.getSettings().setDisplayZoomControls(false);
        
        binding.webview.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                showLoading();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                hideLoading();
            }

            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                super.onReceivedError(view, errorCode, description, failingUrl);
                showError();
            }
        });
    }

    private void setupClickListeners() {
        binding.btnRetry.setOnClickListener(v -> loadWebsite());
    }

    private void loadWebsite() {
        binding.webview.setVisibility(View.VISIBLE);
        binding.llErrorState.setVisibility(View.GONE);
        binding.progressBar.setVisibility(View.VISIBLE);
        
        binding.webview.loadUrl(UNIVERSITY_URL);
    }

    private void showLoading() {
        if (binding == null) return;
        
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.llErrorState.setVisibility(View.GONE);
    }

    private void hideLoading() {
        if (binding == null) return;
        
        binding.progressBar.setVisibility(View.GONE);
        binding.llErrorState.setVisibility(View.GONE);
        binding.webview.setVisibility(View.VISIBLE);
    }

    private void showError() {
        if (binding == null) return;
        
        binding.progressBar.setVisibility(View.GONE);
        binding.webview.setVisibility(View.GONE);
        binding.llErrorState.setVisibility(View.VISIBLE);
        
        Toast.makeText(getContext(), "Ошибка загрузки страницы", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
