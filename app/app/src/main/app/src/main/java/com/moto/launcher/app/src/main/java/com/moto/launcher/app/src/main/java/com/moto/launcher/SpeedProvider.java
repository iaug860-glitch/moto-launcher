package com.moto.launcher;

import android.content.Context;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;

public class SpeedProvider {

    private LocationManager lm;
    private float speedKmh = 0f;
    private LocationListener listener;

    public SpeedProvider(Context context) {
        this.lm = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
    }

    public void start() {
        listener = new LocationListener() {
            @Override public void onLocationChanged(Location location) {
                if (location.hasSpeed()) {
                    speedKmh = location.getSpeed() * 3.6f;
                }
            }
            @Override public void onStatusChanged(String provider, int status, Bundle extras) {}
            @Override public void onProviderEnabled(String provider) {}
            @Override public void onProviderDisabled(String provider) {}
        };
        try {
            lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 0, listener);
        } catch (SecurityException e) {
        }
    }

    public void stop() {
        if (lm != null && listener != null) {
            lm.removeUpdates(listener);
        }
    }

    public float getSpeedKmh() {
        return speedKmh;
    }
}
