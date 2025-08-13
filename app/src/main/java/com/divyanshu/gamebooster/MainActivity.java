package com.divyanshu.gamebooster;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    
    private static final String TAG = "MainActivity";
    private static final int OVERLAY_PERMISSION_REQUEST_CODE = 1234;
    
    private ListView appListView;
    private Button boostButton;
    private Button optimizeButton;
    private ProgressBar progressBar;
    private TextView statusText;
    private TextView performanceInfo;
    
    private List<ApplicationInfo> gameApps; // Changed to store filtered apps
    private ApplicationInfo selectedApp;
    private boolean isBoosted = false;
    
    // Performance overlay
    private Intent overlayIntent;
    private boolean overlayRunning = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        initializeViews();
        loadInstalledApps();
        setupClickListeners();
        
        // Initialize overlay intent
        overlayIntent = new Intent(this, PerformanceOverlay.class);
        
        // Check overlay permission on startup
        checkOverlayPermission();
    }
    
    private void initializeViews() {
        appListView = findViewById(R.id.appListView);
        boostButton = findViewById(R.id.boostButton);
        optimizeButton = findViewById(R.id.optimizeButton);
        progressBar = findViewById(R.id.progressBar);
        statusText = findViewById(R.id.statusText);
        performanceInfo = findViewById(R.id.performanceInfo);
        
        // Set initial button states
        boostButton.setEnabled(false);
        optimizeButton.setEnabled(false);
        
        // Setup overlay toggle button
        Button overlayToggleButton = findViewById(R.id.overlayToggleButton);
        overlayToggleButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (overlayRunning) {
                    stopPerformanceOverlay();
                    updateOverlayButtonText();
                } else {
                    startPerformanceOverlay();
                    updateOverlayButtonText();
                }
            }
        });
        
        // Setup test optimizations button
        Button testOptimizationsButton = findViewById(R.id.testOptimizationsButton);
        testOptimizationsButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                testAllOptimizations();
            }
        });
        
        // Update button text based on permission status
        updateOverlayButtonText();
        
        // Add debug info for overlay troubleshooting
        Log.d(TAG, "Overlay permission: " + checkOverlayPermission());
        Log.d(TAG, "Overlay service running: " + isOverlayServiceRunning());
    }
    
    private void loadInstalledApps() {
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> allApps = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        
        // Filter for games and performance-intensive apps
        gameApps = new ArrayList<>();
        for (ApplicationInfo app : allApps) {
            if (isGameOrPerformanceApp(app, pm)) {
                gameApps.add(app);
                Log.d(TAG, "Found game/app: " + pm.getApplicationLabel(app) + " (" + app.packageName + ")");
            }
        }
        
        Log.d(TAG, "Total games/apps found: " + gameApps.size());
        
        // Create adapter for the list
        List<String> appNames = new ArrayList<>();
        for (ApplicationInfo app : gameApps) {
            appNames.add(pm.getApplicationLabel(app).toString());
        }
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_list_item_1, appNames);
        appListView.setAdapter(adapter);
    }
    
    @SuppressLint("NewApi")
    private boolean isGameOrPerformanceApp(ApplicationInfo app, PackageManager pm) {
        try {
            // Check if it's a game by looking at category first
            if (app.category == ApplicationInfo.CATEGORY_GAME) {
                return true;
            }
            
            // Check package name for common game patterns
            String packageName = app.packageName.toLowerCase();
            if (packageName.contains("game") || 
                packageName.contains("play") ||
                packageName.contains("battlegrounds") || 
                packageName.contains("pubg") ||
                packageName.contains("fortnite") ||
                packageName.contains("minecraft") ||
                packageName.contains("roblox") ||
                packageName.contains("candy") ||
                packageName.contains("clash") ||
                packageName.contains("subway") ||
                packageName.contains("temple") ||
                packageName.contains("angry") ||
                packageName.contains("cut") ||
                packageName.contains("fruit") ||
                packageName.contains("racing") ||
                packageName.contains("puzzle") ||
                packageName.contains("arcade")) {
                return true;
            }
            
            // Check permissions for performance-intensive apps
            try {
                String[] permissions = pm.getPackageInfo(app.packageName, PackageManager.GET_PERMISSIONS).requestedPermissions;
                if (permissions != null) {
                    for (String permission : permissions) {
                        if (permission.contains("CAMERA") || 
                            permission.contains("RECORD_AUDIO") || 
                            permission.contains("ACCESS_FINE_LOCATION") ||
                            permission.contains("WRITE_EXTERNAL_STORAGE")) {
                            return true;
                        }
                    }
                }
            } catch (Exception e) {
                // Skip permission check if it fails
            }
            
            return false;
        } catch (Exception e) {
            Log.e(TAG, "Error checking app: " + app.packageName, e);
            return false;
        }
    }
    
    private void setupClickListeners() {
        appListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                selectedApp = gameApps.get(position); // Use gameApps instead of installedApps
                boostButton.setEnabled(true);
                optimizeButton.setEnabled(true);
                String appName = getPackageManager().getApplicationLabel(selectedApp).toString();
                statusText.setText("Selected: " + appName);
                Log.d(TAG, "Selected app: " + appName + " (" + selectedApp.packageName + ")");
                updatePerformanceInfo();
            }
        });
        
        boostButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedApp != null) {
                    launchGameWithBoost();
                } else {
                    Toast.makeText(MainActivity.this, "Please select an app first", Toast.LENGTH_SHORT).show();
                }
            }
        });
        
        optimizeButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                optimizeSystem();
            }
        });
    }
    
    private void launchGameWithBoost() {
        if (selectedApp == null) return;
        
        // Show progress
        progressBar.setVisibility(View.VISIBLE);
        String appName = getPackageManager().getApplicationLabel(selectedApp).toString();
        statusText.setText("Boosting performance for " + appName);
        Log.d(TAG, "Starting boost process for: " + appName);
        
        // Simulate performance boost operations
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    // Clear background processes
                    clearBackgroundProcesses();
                    
                    // Optimize memory
                    optimizeMemory();
                    
                    // Launch the app
                    boolean launched = launchApp(selectedApp.packageName);
                    
                    // Start performance overlay if app launched successfully
                    if (launched) {
                        startPerformanceOverlay();
                    }
                    
                    // Update UI
                    progressBar.setVisibility(View.GONE);
                    if (launched) {
                        isBoosted = true;
                        statusText.setText("Performance boosted! Launched " + appName + " with overlay");
                        Log.d(TAG, "Successfully launched: " + appName + " with overlay");
                    } else {
                        statusText.setText("Failed to launch " + appName);
                        Log.e(TAG, "Failed to launch: " + appName);
                    }
                    
                    // Reset after delay
                    new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            isBoosted = false;
                            statusText.setText("Ready to boost");
                        }
                    }, 5000);
                } catch (Exception e) {
                    Log.e(TAG, "Error during boost process", e);
                    progressBar.setVisibility(View.GONE);
                    statusText.setText("Error during boost process");
                    Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        }, 2000);
    }
    
    private void clearBackgroundProcesses() {
        PerformanceOptimizer.clearAllBackgroundProcesses(this);
    }
    
    private void optimizeMemory() {
        // Use PerformanceOptimizer for advanced optimization
        PerformanceOptimizer.clearSystemCache(this);
        PerformanceOptimizer.optimizeCPUGovernor();
    }
    
    private boolean launchApp(String packageName) {
        try {
            Log.d(TAG, "Attempting to launch: " + packageName);
            
            Intent intent = getPackageManager().getLaunchIntentForPackage(packageName);
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                Log.d(TAG, "Launch intent sent successfully");
                return true;
            } else {
                Log.e(TAG, "No launch intent found for: " + packageName);
                Toast.makeText(this, "No launch intent found for this app", Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to launch app: " + packageName, e);
            Toast.makeText(this, "Failed to launch app: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            return false;
        }
    }
    
    private void optimizeSystem() {
        progressBar.setVisibility(View.VISIBLE);
        statusText.setText("Optimizing system...");
        
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                try {
                    // Clear background processes
                    clearBackgroundProcesses();
                    
                    // Optimize memory
                    optimizeMemory();
                    
                    // Update performance info
                    updatePerformanceInfo();
                    
                    progressBar.setVisibility(View.GONE);
                    statusText.setText("System optimized!");
                    
                    Toast.makeText(MainActivity.this, "System optimization completed!", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Log.e(TAG, "Error during system optimization", e);
                    progressBar.setVisibility(View.GONE);
                    statusText.setText("Error during optimization");
                    Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            }
        }, 3000);
    }
    
    private void updatePerformanceInfo() {
        try {
            PerformanceOptimizer.MemoryInfo memoryInfo = PerformanceOptimizer.getMemoryInfo(this);
            
            String info = String.format("Memory: %d%% used (%d MB free)\n", 
                memoryInfo.getMemoryUsagePercentage(), memoryInfo.getFreeMemoryMB());
            info += String.format("Total: %d MB | Cached: %d KB\n", 
                memoryInfo.getTotalMemoryMB(), memoryInfo.cachedMemoryKB);
            info += "Status: " + (isBoosted ? "🚀 BOOSTED" : "⚡ Normal");
            
            performanceInfo.setText(info);
        } catch (Exception e) {
            Log.e(TAG, "Error updating performance info", e);
            performanceInfo.setText("Error updating performance info");
        }
    }
    
    /**
     * Start performance overlay
     */
    private void startPerformanceOverlay() {
        if (!overlayRunning) {
            // Check overlay permission first
            if (!checkOverlayPermission()) {
                Log.w(TAG, "Overlay permission not granted, requesting...");
                Toast.makeText(this, "Overlay permission required. Please grant permission.", Toast.LENGTH_LONG).show();
                requestOverlayPermission();
                return;
            }
            
            try {
                startService(overlayIntent);
                overlayRunning = true;
                Log.d(TAG, "Performance overlay started");
                Toast.makeText(this, "Performance overlay started!", Toast.LENGTH_SHORT).show();
                updateOverlayButtonText();
            } catch (Exception e) {
                Log.e(TAG, "Error starting overlay", e);
                Toast.makeText(this, "Error starting overlay: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }
    
    /**
     * Stop performance overlay
     */
    private void stopPerformanceOverlay() {
        if (overlayRunning) {
            try {
                stopService(overlayIntent);
                overlayRunning = false;
                Log.d(TAG, "Performance overlay stopped");
                updateOverlayButtonText();
            } catch (Exception e) {
                Log.e(TAG, "Error stopping overlay", e);
            }
        }
    }
    
    /**
     * Test all optimizations and show real results
     */
    private void testAllOptimizations() {
        progressBar.setVisibility(View.VISIBLE);
        statusText.setText("Testing optimizations...");
        
        // Run tests in background to avoid blocking UI
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // Run all optimization tests
                    final PerformanceOptimizer.OptimizationTestResult result = 
                        PerformanceOptimizer.testOptimizations(MainActivity.this);
                    
                    // Update UI on main thread
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setVisibility(View.GONE);
                            displayOptimizationResults(result);
                        }
                    });
                    
                } catch (Exception e) {
                    Log.e(TAG, "Error testing optimizations", e);
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            progressBar.setVisibility(View.GONE);
                            statusText.setText("Error testing optimizations");
                            Toast.makeText(MainActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        }).start();
    }
    
    /**
     * Display detailed optimization test results
     */
    private void displayOptimizationResults(PerformanceOptimizer.OptimizationTestResult result) {
        StringBuilder sb = new StringBuilder();
        sb.append("🧪 OPTIMIZATION TEST RESULTS\n");
        sb.append("========================\n\n");
        
        // Summary
        sb.append("📊 ").append(result.getSummary()).append("\n\n");
        
        // Background Process Test
        if (result.backgroundProcessTest != null) {
            sb.append("🔄 ").append(result.backgroundProcessTest.name).append("\n");
            sb.append("Status: ").append(result.backgroundProcessTest.success ? "✅ WORKING" : "❌ NOT WORKING").append("\n");
            sb.append("Impact: ").append(result.backgroundProcessTest.impact).append("\n");
            sb.append("Details: ").append(result.backgroundProcessTest.details).append("\n\n");
        }
        
        // Memory Test
        if (result.memoryTest != null) {
            sb.append("💾 ").append(result.memoryTest.name).append("\n");
            sb.append("Status: ").append(result.memoryTest.success ? "✅ WORKING" : "❌ NOT WORKING").append("\n");
            sb.append("Impact: ").append(result.memoryTest.impact).append("\n");
            sb.append("Details: ").append(result.memoryTest.details).append("\n\n");
        }
        
        // CPU Governor Test
        if (result.cpuGovernorTest != null) {
            sb.append("⚡ ").append(result.cpuGovernorTest.name).append("\n");
            sb.append("Status: ").append(result.cpuGovernorTest.success ? "✅ WORKING" : "❌ NOT WORKING").append("\n");
            sb.append("Impact: ").append(result.cpuGovernorTest.impact).append("\n");
            sb.append("Details: ").append(result.cpuGovernorTest.details).append("\n\n");
        }
        
        // Cache Access Test
        if (result.cacheAccessTest != null) {
            sb.append("🗂️ ").append(result.cacheAccessTest.name).append("\n");
            sb.append("Status: ").append(result.cacheAccessTest.success ? "✅ WORKING" : "❌ NOT WORKING").append("\n");
            sb.append("Impact: ").append(result.cacheAccessTest.impact).append("\n");
            sb.append("Details: ").append(result.cacheAccessTest.details).append("\n\n");
        }
        
        // System Performance Test
        if (result.systemPerformanceTest != null) {
            sb.append("🖥️ ").append(result.systemPerformanceTest.name).append("\n");
            sb.append("Status: ").append(result.systemPerformanceTest.success ? "✅ WORKING" : "❌ NOT WORKING").append("\n");
            sb.append("Impact: ").append(result.systemPerformanceTest.impact).append("\n");
            sb.append("Details: ").append(result.systemPerformanceTest.details).append("\n\n");
        }
        
        // Recommendations
        sb.append("💡 RECOMMENDATIONS:\n");
        int workingCount = result.getWorkingOptimizations();
        if (workingCount >= 4) {
            sb.append("Excellent! Most optimizations are working.\n");
        } else if (workingCount >= 2) {
            sb.append("Good! Some optimizations are working.\n");
        } else {
            sb.append("Limited optimization capability.\n");
        }
        
        if (workingCount < 3) {
            sb.append("Consider rooting device for full optimization.\n");
        }
        
        // Update the performance info with test results
        performanceInfo.setText(sb.toString());
        statusText.setText("Optimization test completed! Check results below.");
        
        // Show summary toast
        Toast.makeText(this, result.getSummary(), Toast.LENGTH_LONG).show();
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Check actual overlay service status and update UI
        overlayRunning = isOverlayServiceRunning();
        updateOverlayButtonText();
    }
    
    @Override
    protected void onPause() {
        super.onPause();
        // Stop overlay when app goes to background
        stopPerformanceOverlay();
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Stop overlay when app is destroyed
        stopPerformanceOverlay();
    }

    /**
     * Check if overlay permission is granted
     */
    private boolean checkOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                Log.w(TAG, "Overlay permission not granted");
                return false;
            }
        }
        Log.d(TAG, "Overlay permission granted");
        return true;
    }
    
    /**
     * Request overlay permission
     */
    private void requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, OVERLAY_PERMISSION_REQUEST_CODE);
        }
    }
    
    /**
     * Update overlay button text based on permission and status
     */
    private void updateOverlayButtonText() {
        Button overlayToggleButton = findViewById(R.id.overlayToggleButton);
        if (overlayToggleButton != null) {
            if (!checkOverlayPermission()) {
                overlayToggleButton.setText("📊 Grant Overlay Permission");
            } else if (overlayRunning) {
                overlayToggleButton.setText("📊 Hide Performance Overlay");
            } else {
                overlayToggleButton.setText("📊 Show Performance Overlay");
            }
        }
    }
    
    /**
     * Check if overlay service is actually running
     */
    private boolean isOverlayServiceRunning() {
        ActivityManager manager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (PerformanceOverlay.class.getName().equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
    }
    
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == OVERLAY_PERMISSION_REQUEST_CODE) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (Settings.canDrawOverlays(this)) {
                    Log.d(TAG, "Overlay permission granted by user");
                    Toast.makeText(this, "Overlay permission granted!", Toast.LENGTH_SHORT).show();
                    updateOverlayButtonText();
                } else {
                    Log.w(TAG, "Overlay permission denied by user");
                    Toast.makeText(this, "Overlay permission denied. Performance overlay won't work.", Toast.LENGTH_LONG).show();
                    updateOverlayButtonText();
                }
            }
        }
    }
}