package es.studium.pasitosapp;

import android.location.Location;
import android.location.LocationListener;
import android.os.Bundle;

public class Localizacion implements LocationListener {

    private MainActivity mainActivity;

    public void setMainActivity(MainActivity mainActivity) {
        this.mainActivity = mainActivity;
    }

    @Override
    public void onLocationChanged(Location location) {
        if (mainActivity != null) {
            mainActivity.setLocation(location);
        }
    }

    @Override public void onStatusChanged(String provider, int status, Bundle extras) {}
    @Override public void onProviderEnabled(String provider) {}
    @Override public void onProviderDisabled(String provider) {}
}