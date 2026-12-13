package com.example.niggerjewwozniaktegonierobilnatanyahubingusmapa;

import static android.app.PendingIntent.getActivity;
import static android.content.ContentValues.TAG;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.VolumeShaper;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Debug;
import android.preference.PreferenceManager;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.Menu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import org.osmdroid.config.Configuration;
import org.osmdroid.events.MapListener;
import org.osmdroid.events.ScrollEvent;
import org.osmdroid.events.ZoomEvent;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.tileprovider.tilesource.XYTileSource;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapController;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.util.zip.Inflater;

public class MainActivity extends AppCompatActivity implements LocationListener{
    private static final int MY_PERMISSION_ACCESS_FINE_LOCATION = 1;
    private static final int MY_PERMISSION_ACCESS_COARSE_LOCATION = 2;
    SwipeRefreshLayout swipeRefreshLayout;

    private final String[] permissions = {
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.INTERNET
    };
    private TextView longitude;
    private TextView bestProvider;
    private TextView bestprovider;
    private TextView latitude;
    private Criteria criteria;
    private LocationManager LocationManager;
    private String bp;
    private TextView archivaldata;
    private TextView text_network;
    private TextView text_gps;
    private MapController mapController;
    private Location location;
    private double latitudeD;
    private double longitudeD;
    private MapView osm;
    private Marker locationMarker;
    private Inflater inflater;
    private SMSReceiver mSMSreceiver;
    private Activity mActivity;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        bestprovider = findViewById(R.id.bestprovider);
        longitude = findViewById(R.id.longitude);
        latitude = findViewById(R.id.latitude);
        archivaldata = findViewById(R.id.archival_data);
        criteria = new Criteria();
        LocationManager = (LocationManager) getSystemService (LOCATION_SERVICE);
        bp = LocationManager.getBestProvider(criteria,true);
        LocationManager locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, permissions, 1);
            return;
        }
        String bp = locationManager.getBestProvider(criteria, true);
        Log.i("AN", "onCreate: " + bp);

        bestprovider.setText(String.format("Best provider: %s", bp));

        if (bp != null) {
            locationManager.requestLocationUpdates(bp, 1000, 1, (LocationListener) this);
        }
        location = LocationManager.getLastKnownLocation(bp);
        swipeRefreshLayout = findViewById(R.id.refreshLayout);
        text_network = findViewById(R.id.text_network);
        text_gps = findViewById(R.id.text_gps);
        IntentFilter intentFilter = new IntentFilter("android.provider.Telephony.SMS_RECEIVED");
        mSMSreceiver = new SMSReceiver();
        //dodaj activity
        mActivity.registerReceiver(mSMSreceiver, intentFilter);

        swipeRefreshLayout.setOnRefreshListener(()->{
            swipeRefreshLayout.setRefreshing(false);
            boolean conncetion = isNetworkAvailable();
            boolean gpsOn = isLocationEnabled(getBaseContext());
            if (conncetion){
                text_network.setText("Internet ON");
                text_network.setTextColor(Color.GREEN);
            }else {
                text_network.setText("Internet OFF");
                text_network.setTextColor(Color.RED);
            }
            if (gpsOn){
                text_gps.setText("GPS ON");
                text_gps.setTextColor(Color.GREEN);
            }else {
                text_gps.setText("GPS OFF");
                text_gps.setTextColor(Color.RED);
            }
        });
        swipeRefreshLayout.setColorSchemeColors(Color.YELLOW);

        osm = findViewById(R.id.osm);
        Context context = getApplicationContext();
        Configuration.getInstance().load(context, PreferenceManager.getDefaultSharedPreferences(context));

        osm.setTileSource(TileSourceFactory.MAPNIK);
        osm.setBuiltInZoomControls(true);
        osm.setMultiTouchControls(true);

        mapController = (MapController) osm.getController();
        mapController.setZoom(12);

       GeoPoint geoPoint = new GeoPoint(
               //18.299944,-64.825306
               location.getLatitude(),
               location.getLongitude());

        mapController.setCenter(geoPoint);
        //osm.invalidate();
        mapController.animateTo(geoPoint);

        addMarkerToMap(geoPoint);

        osm.setMapListener(new MapListener() {
            @Override
            public boolean onScroll(ScrollEvent event) {
                Log.i("GPSA","onScroll()");
                return false;
            }

            @Override
            public boolean onZoom(ZoomEvent event) {
                Log.i("GPSA","onZoom()");
                return false;
            }
        });
        XYTileSource cyclOSM = new XYTileSource(
                "CyclOSM",
                0, 20, 256, ".png",
                new String[]{
                        "https://a.tile-cyclosm.openstreetmap.fr/cyclosm/",
                        "https://b.tile-cyclosm.openstreetmap.fr/cyclosm/",
                        "https://c.tile-cyclosm.openstreetmap.fr/cyclosm/"
                },
                "© OpenStreetMap contributors, CyclOSM"
        );
        osm.setTileSource(cyclOSM);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        onLocationChanged(location);
    }
    // Source - https://stackoverflow.com/a/4239019
    // Posted by Alex Jasmin, modified by community. See post 'Timeline' for change history
    // Retrieved 2026-12-10, License - CC BY-SA 4.0

    private boolean isNetworkAvailable() {
        ConnectivityManager connectivityManager
                = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetworkInfo = connectivityManager != null ? connectivityManager.getActiveNetworkInfo() : null;
        return activeNetworkInfo != null && activeNetworkInfo.isConnected();
    }

    // Source - https://stackoverflow.com/a/22980843
    // Posted by Slava  Fir, modified by community. See post 'Timeline' for change history
    // Retrieved 2026-12-10, License - CC BY-SA 3.0

    public static boolean isLocationEnabled(Context context) {
        int locationMode = 0;
        String locationProviders;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT){
            try {
                locationMode = Settings.Secure.getInt(context.getContentResolver(), Settings.Secure.LOCATION_MODE);

            } catch (Settings.SettingNotFoundException e) {
                e.printStackTrace();
                return false;
            }

            return locationMode != Settings.Secure.LOCATION_MODE_OFF;

        }else{
            locationProviders = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.LOCATION_PROVIDERS_ALLOWED);
            return !TextUtils.isEmpty(locationProviders);
        }
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu,menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case MY_PERMISSION_ACCESS_FINE_LOCATION: {
                if (permissions[0].equalsIgnoreCase(Manifest.permission.ACCESS_FINE_LOCATION)
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    Log.d("GPSA", "uprawnień" + requestCode + " " + permissions[0] + grantResults[0]);
                    // Permission was granted
                    Log.d(TAG, "Permissions ACCESS_FINE_LOCATION was granted");
                    Toast.makeText(this, "Permissions ACCESS_FINE_LOCATION was granted", Toast.LENGTH_SHORT).show();
                    this.recreate();
                } else {
                    // Permission denied
                    Log.d(TAG, "Permission ACCESS_FINE_LOCATION denied");
                    Toast.makeText(this, "Permission ACCESS_FINE_LOCATION denied", Toast.LENGTH_SHORT).show();
                }
                break;
            }
            case MY_PERMISSION_ACCESS_COARSE_LOCATION: {
                if (permissions[0].equalsIgnoreCase(Manifest.permission.ACCESS_COARSE_LOCATION)
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                    Log.d("GPSA", "uprawnienia" + requestCode + " " + permissions[0] + grantResults[0]);
                    // Permission was granted
                    Log.d(TAG, "Permissions ACCESS_COARSE_LOCATION was granted");
                    Toast.makeText(this, "Permissions ACCESS_COARSE_LOCATION was granted", Toast.LENGTH_SHORT).show();
                    this.recreate();
                } else {
                    // Permission denied
                    Log.d(TAG, "Permission ACCESS_COARSE_LOCATION denied");
                    Toast.makeText(this, "Permission ACCESS_COARSE_LOCATION denied", Toast.LENGTH_SHORT).show();
                }
                break;
            }
            default:
                Log.d(TAG, "Another permissions");
                break;
        }
        onLocationChanged(location);
    }
    private void updateMap(Location location) {
        // Pobranie współrzędnych
        latitudeD = location.getLatitude();
        longitudeD = location.getLongitude();

        // Aktualizacja tekstów w interfejsie
        latitude.setText(String.format("Latitude: %s", latitudeD));
        longitude.setText(String.format("Longitude: %s", longitudeD));
        archivaldata.setText(String.format("%s %s   :   %s\n", archivaldata.getText(), latitudeD, longitudeD));
    }

    public void addMarkerToMap(GeoPoint center) {
        if (locationMarker == null) {
            locationMarker = new Marker(osm);
            locationMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            Drawable drawable = getResources().getDrawable(R.drawable.marker, null);
            Bitmap bitmap = Bitmap.createScaledBitmap(
                    ((BitmapDrawable) drawable).getBitmap(),
                    35,
                    35,
                    true
            );
            drawable = new BitmapDrawable(getResources(), bitmap);
            locationMarker.setIcon(drawable);
            locationMarker.setTitle("My position");
            osm.getOverlays().add(locationMarker);
        }
        locationMarker.setPosition(center);
        osm.invalidate();
    }

    @Override
    public void onLocationChanged(@NonNull Location location) {
        Log.i("NIGGA","NIGGA");
        updateMap(location);
        GeoPoint geoPoint = new GeoPoint(
                //18.299944,-64.825306
               location.getLatitude(), location.getLongitude()
        );
        // Update marker position
        addMarkerToMap(geoPoint);
        // Move map to new location
        mapController.animateTo(geoPoint);
        Toast.makeText(this, "Location updated", Toast.LENGTH_SHORT).show();
    }
}