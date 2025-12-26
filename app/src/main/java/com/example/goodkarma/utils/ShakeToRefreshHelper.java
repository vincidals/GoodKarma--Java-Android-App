package com.example.goodkarma.utils;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.util.Log;

public class ShakeToRefreshHelper implements SensorEventListener {
    private static final String TAG = "ShakeToRefreshHelper";
    private static final int SHAKE_THRESHOLD = 800; // Adjust sensitivity as needed
    private static final long MIN_TIME_DIFF = 100; // Minimum time difference between shakes (in milliseconds)

    private final SensorManager sensorManager;
    private final Sensor accelerometer;
    private Runnable onShakeCallback;
    private boolean isListening = false;

    private float lastX = 0, lastY = 0, lastZ = 0;
    private long lastTime = 0;

    public ShakeToRefreshHelper(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("Context cannot be null");
        }

        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager == null) {
            Log.e(TAG, "SensorManager is not available");
            accelerometer = null;
        } else {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            if (accelerometer == null) {
                Log.e(TAG, "Accelerometer sensor is not available");
            }
        }
    }

    public void enableShakeToRefresh(Runnable onShakeCallback) {
        if (onShakeCallback == null) {
            throw new IllegalArgumentException("onShakeCallback cannot be null");
        }

        this.onShakeCallback = onShakeCallback;

        if (accelerometer == null) {
            Log.e(TAG, "Accelerometer is not available. Shake detection will not work.");
            return;
        }

        if (!isListening) {
            try {
                sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI);
                isListening = true;
                Log.d(TAG, "Shake detection enabled");
            } catch (Exception e) {
                Log.e(TAG, "Failed to register sensor listener", e);
            }
        }
    }

    public void disableShakeToRefresh() {
        if (isListening) {
            try {
                sensorManager.unregisterListener(this);
                isListening = false;
                Log.d(TAG, "Shake detection disabled");
            } catch (Exception e) {
                Log.e(TAG, "Failed to unregister sensor listener", e);
            }
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event == null || event.sensor.getType() != Sensor.TYPE_ACCELEROMETER) {
            return;
        }

        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        long currentTime = System.currentTimeMillis();

        // Initialize on first call
        if (lastTime == 0) {
            lastTime = currentTime;
            lastX = x;
            lastY = y;
            lastZ = z;
            return;
        }

        // Calculate time difference
        long timeDiff = currentTime - lastTime;
        if (timeDiff < MIN_TIME_DIFF) {
            return; // Ignore rapid changes
        }

        // Calculate shake speed
        float deltaX = x - lastX;
        float deltaY = y - lastY;
        float deltaZ = z - lastZ;
        float speed = (Math.abs(deltaX) + Math.abs(deltaY) + Math.abs(deltaZ)) / timeDiff * 10000;

        // Check if the shake threshold is exceeded
        if (speed > SHAKE_THRESHOLD && onShakeCallback != null) {
            Log.d(TAG, "Shake detected with speed: " + speed);
            onShakeCallback.run();
        }

        // Update last values
        lastX = x;
        lastY = y;
        lastZ = z;
        lastTime = currentTime;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not needed for shake detection
    }

    public void release() {
        disableShakeToRefresh();
        onShakeCallback = null;
    }
}