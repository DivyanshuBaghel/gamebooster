# 🔧 **Performance Overlay Troubleshooting Guide**

## 🚨 **Overlay Not Visible After Launch - Solutions**

If your performance overlay is not visible after launching a game, follow these troubleshooting steps:

## 🔍 **Step 1: Check Overlay Permission**

### **What to Look For:**
- **Button Text**: Should show "📊 Grant Overlay Permission" if permission is missing
- **Toast Messages**: App will show "Overlay permission required. Please grant permission."
- **Log Messages**: Check logcat for "Overlay permission not granted"

### **How to Fix:**
1. **Tap the overlay button** - it will automatically request permission
2. **Grant permission** in the system settings that appear
3. **Return to Game Booster** - permission status will update automatically

## 🔍 **Step 2: Verify Permission Status**

### **Check Button Text:**
- **"📊 Grant Overlay Permission"** = Permission needed
- **"📊 Show Performance Overlay"** = Permission granted, overlay off
- **"📊 Hide Performance Overlay"** = Permission granted, overlay on

### **Manual Permission Check:**
1. Go to **Settings > Apps > Game Booster > Permissions**
2. Look for **"Display over other apps"** permission
3. **Enable** this permission if it's off

## 🔍 **Step 3: System-Level Permission**

### **Android 6.0+ (API 23+):**
1. **Settings > Apps > Game Booster > Permissions**
2. **"Display over other apps"** - Enable this
3. **"Show on top of other apps"** - Enable this

### **Alternative Method:**
1. **Settings > Apps > Special app access > Display over other apps**
2. Find **Game Booster** in the list
3. **Toggle ON** the permission

## 🔍 **Step 4: Check Overlay Service Status**

### **What to Look For:**
- **Log Messages**: Check for "Performance overlay started" or errors
- **Toast Messages**: Should show "Performance overlay started!"
- **Button State**: Should change to "Hide Performance Overlay"

### **Debug Information:**
The app now logs detailed information:
```
D/MainActivity: Overlay permission: true/false
D/MainActivity: Overlay service running: true/false
D/MainActivity: Performance overlay started
```

## 🔍 **Step 5: Common Issues & Solutions**

### **Issue 1: Permission Denied**
**Symptoms:**
- Button shows "📊 Grant Overlay Permission"
- Toast: "Overlay permission required. Please grant permission."

**Solution:**
1. Tap the overlay button
2. Grant permission in system settings
3. Return to app

### **Issue 2: Service Not Starting**
**Symptoms:**
- Permission granted but overlay still not visible
- Log shows "Error starting overlay"

**Solution:**
1. Check if any other overlay apps are running
2. Restart the Game Booster app
3. Try manual overlay toggle

### **Issue 3: Overlay Hidden Behind Apps**
**Symptoms:**
- Overlay service running but not visible
- Button shows "Hide Performance Overlay"

**Solution:**
1. **Drag overlay** to visible area (it's draggable!)
2. **Check screen bounds** - overlay might be off-screen
3. **Toggle overlay off/on** to reset position

## 🔍 **Step 6: Advanced Troubleshooting**

### **Check Logcat Output:**
```bash
adb logcat | grep -E "(MainActivity|PerformanceOverlay)"
```

**Look for:**
- `Overlay permission: true/false`
- `Performance overlay started/stopped`
- `Error starting overlay: [error message]`

### **Verify Service Status:**
```bash
adb shell dumpsys activity services | grep PerformanceOverlay
```

### **Check Window Manager:**
```bash
adb shell dumpsys window | grep -A 5 -B 5 "Game Booster"
```

## 🔍 **Step 7: Device-Specific Issues**

### **Samsung Devices:**
- **Good Lock** app might interfere
- **One UI** has additional permission layers
- Check **Settings > Advanced features > Smart pop-up view**

### **MIUI (Xiaomi):**
- **Autostart permission** required
- **Battery optimization** might block overlay
- Check **Settings > Apps > Game Booster > Autostart**

### **EMUI (Huawei):**
- **Background app launch** permission needed
- **Battery optimization** settings
- Check **Settings > Apps > Game Booster > Battery**

## 🔍 **Step 8: Testing the Overlay**

### **Manual Test:**
1. **Grant overlay permission** first
2. **Tap "📊 Show Performance Overlay"** button
3. **Look for overlay** in top-left area (default position: 50, 100)
4. **Drag overlay** if it's not visible

### **Automatic Test:**
1. **Select a game** from the list
2. **Tap "🚀 BOOST & LAUNCH"**
3. **Overlay should appear automatically**
4. **Check status text** for confirmation

## 🔍 **Step 9: Reset & Reinstall**

### **If Nothing Works:**
1. **Clear app data** for Game Booster
2. **Uninstall and reinstall** the app
3. **Grant all permissions** again
4. **Test overlay** before launching games

## 🔍 **Step 10: Alternative Solutions**

### **Use Manual Overlay:**
- **Don't rely on auto-launch**
- **Use toggle button** to show/hide manually
- **Position overlay** where you can see it

### **Check Other Apps:**
- **Disable other overlay apps** temporarily
- **Check accessibility services** that might interfere
- **Restart device** to clear any conflicts

## 📱 **Expected Behavior**

### **When Working Correctly:**
1. **Permission granted** → Button shows "Show Performance Overlay"
2. **Tap button** → Overlay appears with FPS/CPU/GPU info
3. **Launch game** → Overlay appears automatically
4. **Drag overlay** → Can move it anywhere on screen
5. **App background** → Overlay stops automatically

### **Visual Indicators:**
- **Semi-transparent black background**
- **Green FPS counter**
- **Orange CPU usage**
- **Red GPU usage**
- **"↕ Drag to move" instruction**

## 🎯 **Quick Fix Checklist**

- [ ] **Grant overlay permission** in system settings
- [ ] **Check button text** shows correct status
- [ ] **Try manual toggle** before auto-launch
- [ ] **Look for overlay** in top-left area
- [ ] **Drag overlay** if it's off-screen
- [ ] **Check logcat** for error messages
- [ ] **Restart app** if service fails
- [ ] **Verify permissions** in app settings

## 🆘 **Still Not Working?**

If you've tried all the above steps and the overlay is still not visible:

1. **Check device compatibility** - some devices have restrictions
2. **Contact support** with your device model and Android version
3. **Provide logcat output** for detailed debugging
4. **Try on different device** to isolate the issue

## 🎉 **Success Indicators**

When the overlay is working correctly, you should see:
- ✅ **Overlay appears** when tapping show button
- ✅ **Real-time FPS/CPU/GPU** data updates
- ✅ **Draggable interface** works smoothly
- ✅ **Auto-launch** when boosting games
- ✅ **Auto-stop** when app goes to background

**The overlay system is now much more robust with proper permission handling and debugging!** 🔧📊 