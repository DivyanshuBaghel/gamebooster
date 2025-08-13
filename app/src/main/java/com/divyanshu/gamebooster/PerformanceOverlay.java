package com.divyanshu.gamebooster;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class PerformanceOverlay extends Service {
    
    private static final String TAG = "PerformanceOverlay";
    
    private WindowManager windowManager;
    private View overlayView;
    private TextView fpsText, cpuText, gpuText;
    private Handler updateHandler;
    private boolean isRunning = false;
    
    // Performance tracking
    private long lastFrameTime = 0;
    private int frameCount = 0;
    private float currentFPS = 0;
    private float currentCPU = 0;
    private float currentGPU = 0;
    
    // Update intervals
    private static final int FPS_UPDATE_INTERVAL = 100; // 100ms for FPS
    private static final int CPU_UPDATE_INTERVAL = 1000; // 1s for CPU/GPU
    
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
    
    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "PerformanceOverlay service created");
        
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        updateHandler = new Handler(Looper.getMainLooper());
        
        createOverlay();
        startPerformanceMonitoring();
    }
    
    private void createOverlay() {
        try {
            // Create overlay view
            overlayView = LayoutInflater.from(this).inflate(R.layout.performance_overlay, null);
            
            // Get text views
            fpsText = overlayView.findViewById(R.id.fpsText);
            cpuText = overlayView.findViewById(R.id.cpuText);
            gpuText = overlayView.findViewById(R.id.gpuText);
            
            // Set initial values
            fpsText.setText("FPS: --");
            cpuText.setText("CPU: --%");
            gpuText.setText("GPU: --%");
            
            // Make overlay draggable
            setupDragging();
            
            // Set window parameters
            WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL |
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            );
            
            params.gravity = Gravity.TOP | Gravity.START;
            params.x = 50;
            params.y = 100;
            
            // Add overlay to window
            windowManager.addView(overlayView, params);
            
            Log.d(TAG, "Performance overlay created successfully");
            
        } catch (Exception e) {
            Log.e(TAG, "Error creating overlay", e);
        }
    }
    
    private void setupDragging() {
        overlayView.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float initialTouchX, initialTouchY;
            
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = ((WindowManager.LayoutParams) overlayView.getLayoutParams()).x;
                        initialY = ((WindowManager.LayoutParams) overlayView.getLayoutParams()).y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        return true;
                        
                    case MotionEvent.ACTION_MOVE:
                        WindowManager.LayoutParams params = (WindowManager.LayoutParams) overlayView.getLayoutParams();
                        params.x = initialX + (int) (event.getRawX() - initialTouchX);
                        params.y = initialY + (int) (event.getRawY() - initialTouchY);
                        
                        // Keep overlay within screen bounds
                        params.x = Math.max(0, Math.min(params.x, 
                            getResources().getDisplayMetrics().widthPixels - overlayView.getWidth()));
                        params.y = Math.max(0, Math.min(params.y, 
                            getResources().getDisplayMetrics().heightPixels - overlayView.getHeight()));
                        
                        windowManager.updateViewLayout(overlayView, params);
                        return true;
                        
                    case MotionEvent.ACTION_UP:
                        return true;
                }
                return false;
            }
        });
    }
    
    private void startPerformanceMonitoring() {
        isRunning = true;
        
        // Start FPS monitoring
        startFPSMonitoring();
        
        // Start CPU/GPU monitoring
        startCPUGPUMonitoring();
        
        Log.d(TAG, "Performance monitoring started");
    }
    
    private void startFPSMonitoring() {
        updateHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isRunning) {
                    updateFPS();
                    updateHandler.postDelayed(this, FPS_UPDATE_INTERVAL);
                }
            }
        }, FPS_UPDATE_INTERVAL);
    }
    
    private void startCPUGPUMonitoring() {
        updateHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (isRunning) {
                    updateCPU();
                    updateGPU();
                    updateHandler.postDelayed(this, CPU_UPDATE_INTERVAL);
                }
            }
        }, CPU_UPDATE_INTERVAL);
    }
    
    private void updateFPS() {
        long currentTime = System.currentTimeMillis();
        
        if (lastFrameTime > 0) {
            frameCount++;
            long timeDiff = currentTime - lastFrameTime;
            
            if (timeDiff >= 1000) { // Update FPS every second
                currentFPS = (float) frameCount * 1000 / timeDiff;
                frameCount = 0;
                lastFrameTime = currentTime;
                
                // Update UI on main thread
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (fpsText != null) {
                            fpsText.setText(String.format("FPS: %.1f", currentFPS));
                        }
                    }
                });
            }
        } else {
            lastFrameTime = currentTime;
        }
    }
    
    private void updateCPU() {
        try {
            float cpuUsage = getCPUUsage();
            currentCPU = cpuUsage;
            
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (cpuText != null) {
                        cpuText.setText(String.format("CPU: %.1f%%", currentCPU));
                    }
                }
            });
            
        } catch (Exception e) {
            Log.e(TAG, "Error updating CPU", e);
        }
    }
    
    private void updateGPU() {
        try {
            float gpuUsage = getGPUUsage();
            currentGPU = gpuUsage;
            
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (gpuText != null) {
                        gpuText.setText(String.format("GPU: %.1f%%", currentGPU));
                    }
                }
            });
            
        } catch (Exception e) {
            Log.e(TAG, "Error updating GPU", e);
        }
    }
    
    private float getCPUUsage() {
        try {
            // Read CPU usage from /proc/stat
            BufferedReader reader = new BufferedReader(new FileReader("/proc/stat"));
            String line = reader.readLine();
            reader.close();
            
            if (line != null && line.startsWith("cpu ")) {
                String[] parts = line.split("\\s+");
                if (parts.length >= 5) {
                    long idle = Long.parseLong(parts[4]);
                    long total = 0;
                    
                    for (int i = 1; i < parts.length; i++) {
                        total += Long.parseLong(parts[i]);
                    }
                    
                    long nonIdle = total - idle;
                    return (float) nonIdle * 100 / total;
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error reading CPU stats", e);
        }
        
        return 0.0f;
    }
    
    private float getGPUUsage() {
        try {
            // Try to read GPU usage from various sources
            float gpuUsage = 0.0f;
            
            // Method 1: Try Mali GPU stats
            gpuUsage = readMaliGPUUsage();
            
            // Method 2: Try Adreno GPU stats
            if (gpuUsage == 0) {
                gpuUsage = readAdrenoGPUUsage();
            }
            
            // Method 3: Try PowerVR GPU stats
            if (gpuUsage == 0) {
                gpuUsage = readPowerVRGPUUsage();
            }
            
            return gpuUsage;
            
        } catch (Exception e) {
            Log.e(TAG, "Error reading GPU stats", e);
        }
        
        return 0.0f;
    }
    
    private float readMaliGPUUsage() {
        try {
            // Try Mali GPU frequency scaling
            BufferedReader reader = new BufferedReader(new FileReader("/sys/class/devfreq/gpufreq/cur_freq"));
            String line = reader.readLine();
            reader.close();
            
            if (line != null) {
                long currentFreq = Long.parseLong(line.trim());
                // Estimate usage based on frequency (rough approximation)
                return Math.min(100.0f, (float) currentFreq / 1000000.0f * 10.0f);
            }
        } catch (Exception e) {
            // Ignore, try next method
        }
        return 0.0f;
    }
    
    private float readAdrenoGPUUsage() {
        try {
            // Try Adreno GPU frequency scaling
            BufferedReader reader = new BufferedReader(new FileReader("/sys/class/kgsl/kgsl-3d0/gpu_busy_percentage"));
            String line = reader.readLine();
            reader.close();
            
            if (line != null) {
                return Float.parseFloat(line.trim());
            }
        } catch (Exception e) {
            // Ignore, try next method
        }
        return 0.0f;
    }
    
    private float readPowerVRGPUUsage() {
        try {
            // Try PowerVR GPU frequency scaling
            BufferedReader reader = new BufferedReader(new FileReader("/sys/class/devfreq/gpufreq/cur_freq"));
            String line = reader.readLine();
            reader.close();
            
            if (line != null) {
                long currentFreq = Long.parseLong(line.trim());
                // Estimate usage based on frequency (rough approximation)
                return Math.min(100.0f, (float) currentFreq / 1000000.0f * 8.0f);
            }
        } catch (Exception e) {
            // Ignore
        }
        return 0.0f;
    }
    
    private void runOnUiThread(Runnable runnable) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            runnable.run();
        } else {
            updateHandler.post(runnable);
        }
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "PerformanceOverlay service destroyed");
        
        isRunning = false;
        
        if (updateHandler != null) {
            updateHandler.removeCallbacksAndMessages(null);
        }
        
        if (windowManager != null && overlayView != null) {
            try {
                windowManager.removeView(overlayView);
            } catch (Exception e) {
                Log.e(TAG, "Error removing overlay", e);
            }
        }
    }
    
    // Public methods for external control
    public void show() {
        if (overlayView != null) {
            overlayView.setVisibility(View.VISIBLE);
        }
    }
    
    public void hide() {
        if (overlayView != null) {
            overlayView.setVisibility(View.GONE);
        }
    }
    
    public void setPosition(int x, int y) {
        if (overlayView != null) {
            WindowManager.LayoutParams params = (WindowManager.LayoutParams) overlayView.getLayoutParams();
            params.x = x;
            params.y = y;
            windowManager.updateViewLayout(overlayView, params);
        }
    }
} 