package es.studium.pasitosapp;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationManager;
import android.os.BatteryManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mapa;
    private LocationManager mlocManager;

    private boolean rutaActiva = false;
    private LatLng ultimaPosicion = null;

    private int nivelBateria = -1;

    private static final int REQUEST_LOCATION_PERMISSION = 1;

    // BroadcastReceiver para batería
    private final BroadcastReceiver batteryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            nivelBateria = (int) ((level / (float) scale) * 100);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Registrar batería
        registerReceiver(batteryReceiver, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));

        // Cargar mapa
        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        // Iniciar GPS
        locationStart();
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mapa = googleMap;

        mapa.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        mapa.getUiSettings().setZoomControlsEnabled(true);
        mapa.getUiSettings().setCompassEnabled(true);

        rutaActiva = true;
    }

    private void locationStart() {
        mlocManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        Localizacion local = new Localizacion();
        local.setMainActivity(this);

        boolean gpsEnabled = mlocManager.isProviderEnabled(LocationManager.GPS_PROVIDER);

        if (!gpsEnabled) {
            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            startActivity(intent);
        }

        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_LOCATION_PERMISSION);
            return;
        }

        mlocManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                5000,
                0,
                local
        );
    }

    // MÉTODO LLAMADO DESDE Localizacion.java
    public void setLocation(Location loc) {

        double lat = loc.getLatitude();
        double lon = loc.getLongitude();
        LatLng posicionActual = new LatLng(lat, lon);

        // Ignorar primera ubicación (evita punto fantasma)
        if (ultimaPosicion == null) {
            ultimaPosicion = posicionActual;
            mapa.moveCamera(CameraUpdateFactory.newLatLngZoom(posicionActual, 18));
            return;
        }

        // Obtener hora actual
        String horaActual = java.time.LocalTime.now().withNano(0).toString();

        // GUARDAR EN LA BASE DE DATOS
        RutaBD db = new RutaBD(this);
        db.insertarPunto(lat, lon, horaActual, nivelBateria);

        Bitmap smallMarker = Bitmap.createScaledBitmap(
                BitmapFactory.decodeResource(getResources(), R.drawable.imagenpersona),
                82, 82, false);


        // Dibujar marcador
        mapa.addMarker(new MarkerOptions()
                .position(posicionActual)
                .title("Coordenadas: " + lat + ", " + lon)
                .snippet("Batería: " + nivelBateria + "%\nHora: " + horaActual)
                .icon(BitmapDescriptorFactory.fromBitmap(smallMarker)));



        // Actualizar última posición
        ultimaPosicion = posicionActual;

        mapa.animateCamera(CameraUpdateFactory.newLatLngZoom(posicionActual, 18));
    }

    public void iniciarRuta(View v) {
        rutaActiva = true;
        Toast.makeText(this, "Ruta iniciada", Toast.LENGTH_SHORT).show();
    }
}