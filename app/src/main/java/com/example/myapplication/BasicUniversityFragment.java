package com.example.myapplication;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myapplication.databinding.FragmentUniversitySimpleBinding;

public class BasicUniversityFragment extends Fragment {

    private FragmentUniversitySimpleBinding binding;
    private static final String UNIVERSITY_URL = "https://kursksu.ru/";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentUniversitySimpleBinding.inflate(inflater, container, false);
        
        // Проверяем интернет перед загрузкой
        if (isNetworkAvailable()) {
            setupWebView();
            loadWebsite();
        } else {
            showError("Нет подключения к интернету");
        }
        
        return binding.getRoot();
    }

    private boolean isNetworkAvailable() {
        if (getContext() == null) return false;
        
        ConnectivityManager connectivityManager = 
            (ConnectivityManager) getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        
        if (connectivityManager != null) {
            NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
            return activeNetworkInfo != null && activeNetworkInfo.isConnected();
        }
        return false;
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void setupWebView() {
        try {
            WebSettings webSettings = binding.webview.getSettings();
            webSettings.setJavaScriptEnabled(true);
            webSettings.setDomStorageEnabled(true);
            webSettings.setLoadWithOverviewMode(true);
            webSettings.setUseWideViewPort(true);
            webSettings.setSupportZoom(true);
            webSettings.setBuiltInZoomControls(true);
            webSettings.setDisplayZoomControls(false);
            webSettings.setCacheMode(WebSettings.LOAD_DEFAULT);
            
            // Включаем mixed content для https сайтов
            webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
            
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
                    showError("Ошибка загрузки: " + description);
                }
            });
        } catch (Exception e) {
            showError("Ошибка настройки WebView");
        }
    }

    private void loadWebsite() {
        try {
            binding.webview.setVisibility(View.VISIBLE);
            binding.llErrorState.setVisibility(View.GONE);
            binding.progressBar.setVisibility(View.VISIBLE);
            
            binding.webview.loadUrl(UNIVERSITY_URL);
        } catch (Exception e) {
            showError("Ошибка загрузки сайта");
        }
    }

    private void showLoading() {
        if (binding != null) {
            binding.progressBar.setVisibility(View.VISIBLE);
            binding.llErrorState.setVisibility(View.GONE);
        }
    }

    private void hideLoading() {
        if (binding != null) {
            binding.progressBar.setVisibility(View.GONE);
            binding.llErrorState.setVisibility(View.GONE);
            binding.webview.setVisibility(View.VISIBLE);
        }
    }

    private void showError(String message) {
        if (binding != null && getContext() != null) {
            binding.progressBar.setVisibility(View.GONE);
            binding.webview.setVisibility(View.GONE);
            binding.llErrorState.setVisibility(View.VISIBLE);
            
            // Показываем сообщение об ошибке
            Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (binding != null && binding.webview != null) {
            binding.webview.stopLoading();
            binding.webview.clearHistory();
            binding.webview.clearCache(true);
            binding.webview.destroy();
        }
        binding = null;
    }
}
