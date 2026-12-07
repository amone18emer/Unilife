package com.unilife.app.activity;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.unilife.app.R;

/**
 * MH-01: Màn hình Trang chủ tổng hợp (Dashboard) của ứng dụng UniLife.
 * Hiện tại đang ở trạng thái khung khởi tạo (scaffold) theo đặc tả SRS v1.0.
 */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }
}
