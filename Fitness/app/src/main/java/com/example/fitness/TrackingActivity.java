package com.example.fitness;
import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.gms.location.*;
import com.google.android.material.button.MaterialButton;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Locale;

public class TrackingActivity extends AppCompatActivity {
 private FusedLocationProviderClient client;
 private LocationCallback callback;
 private TextView status;
 private MaterialButton start,stop;
 private boolean tracking,visible;
 private final ArrayList<Location> path=new ArrayList<>();
 private long startedAt,endedAt;
 private double meters;
 private ActivityResultLauncher<String[]> permissions;
 private final android.os.Handler timer=new android.os.Handler(android.os.Looper.getMainLooper());
 private final Runnable tick=new Runnable() {
  @Override public void run() { if(tracking) { render(); timer.postDelayed(this,1000); } }
 };
 @Override protected void onCreate(Bundle state) {
  super.onCreate(state);
  setContentView(R.layout.activity_tracking);
  androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),(v,insets)->{
   androidx.core.graphics.Insets bars=insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
   v.setPadding(bars.left,bars.top,bars.right,bars.bottom); return insets;
  });
  status=findViewById(R.id.tracking_status);
  start=findViewById(R.id.btn_start_tracking);
  stop=findViewById(R.id.btn_stop_tracking);
  stop.setEnabled(false);
  client=LocationServices.getFusedLocationProviderClient(this);
  permissions=registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),result -> {
   if(Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_FINE_LOCATION)) ||
      Boolean.TRUE.equals(result.get(Manifest.permission.ACCESS_COARSE_LOCATION))) {
     if(visible) startTracking();
   } else status.setText("Location permission denied. Tap Start to try again.");
  });
  callback=new LocationCallback() {
   @Override public void onLocationResult(LocationResult result) {
    if(!tracking || result==null) return;
    for(Location loc:result.getLocations()) {
     if(loc.getTime()<startedAt || !loc.hasAccuracy() || loc.getAccuracy()>50) continue;
     if(!path.isEmpty()) {
      Location previous=path.get(path.size()-1);
      if(loc.getTime()<=previous.getTime()) continue;
      meters+=previous.distanceTo(loc);
     }
     path.add(new Location(loc));
    }
    render();
    // Checkpoint each batch so process termination does not discard the entire route.
    if(!path.isEmpty() && !savePath()) status.append("\nCould not save recording");
   }
  };
  start.setOnClickListener(v -> {
   if(hasPermission()) startTracking();
   else permissions.launch(new String[]{Manifest.permission.ACCESS_FINE_LOCATION,Manifest.permission.ACCESS_COARSE_LOCATION});
  });
  stop.setOnClickListener(v -> stopTracking());
 }
 private boolean hasPermission() {
  return ContextCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED ||
    ContextCompat.checkSelfPermission(this,Manifest.permission.ACCESS_COARSE_LOCATION)==PackageManager.PERMISSION_GRANTED;
 }
 private void startTracking() {
  if(tracking || !visible || !hasPermission()) return;
  if(!path.isEmpty() && !savePath()) { status.setText("Save failed. Tap Stop to retry."); return; }
  path.clear(); meters=0; startedAt=System.currentTimeMillis(); endedAt=0;
  LocationRequest request=LocationRequest.create().setInterval(5000).setFastestInterval(2000)
    .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
  try {
   tracking=true;
   start.setEnabled(false); stop.setEnabled(true);
   client.requestLocationUpdates(request,callback,getMainLooper()).addOnFailureListener(e -> {
    if(!tracking) return;
    tracking=false; client.removeLocationUpdates(callback); timer.removeCallbacks(tick);
    start.setEnabled(true); stop.setEnabled(false); status.setText("Could not start GPS. Check device location settings.");
   });
   tick.run();
  } catch(SecurityException e) {
   tracking=false; start.setEnabled(true); stop.setEnabled(false); status.setText("Location permission required");
  }
 }
 private void render() {
  long seconds=Math.max(0,(System.currentTimeMillis()-startedAt)/1000);
  String signal=path.isEmpty() ? "Waiting for a GPS fix" : "GPS recording";
  status.setText(String.format(Locale.US,"%s\n\n%.2f km\n%02d:%02d elapsed\n%d location points",
    signal,meters/1000,seconds/60,seconds%60,path.size()));
 }
 private void stopTracking() {
  if(!tracking && path.isEmpty()) return;
  tracking=false; endedAt=System.currentTimeMillis();
  timer.removeCallbacks(tick); client.removeLocationUpdates(callback);
  start.setEnabled(true); stop.setEnabled(false);
  if(path.isEmpty()) { status.setText("Stopped. No GPS points received."); return; }
  if(savePath()) {
   status.setText(String.format(Locale.US,"Recording saved\n\n%.2f km · %d points\nSaved on this device",meters/1000,path.size()));
   path.clear();
  } else { status.setText("Could not save route. Tap Stop to retry."); stop.setEnabled(true); }
 }
 private boolean savePath() {
  if(path.isEmpty()) return true;
  try {
   File folder=new File(getFilesDir(),"routes");
   if(!folder.isDirectory() && !folder.mkdirs()) throw new IOException("Storage unavailable");
   JSONObject route=new JSONObject();
   route.put("user_id",getIntent().getStringExtra("userId"));
   route.put("started_at",startedAt); route.put("ended_at",endedAt); route.put("distance_meters",meters);
   JSONArray points=new JSONArray();
   for(Location loc:path) {
    JSONObject point=new JSONObject();
    point.put("latitude",loc.getLatitude()); point.put("longitude",loc.getLongitude());
    point.put("accuracy",loc.getAccuracy()); point.put("time",loc.getTime()); points.put(point);
   }
   route.put("points",points);
   android.util.AtomicFile file=new android.util.AtomicFile(new File(folder,"route-"+startedAt+".json"));
   FileOutputStream stream=file.startWrite();
   try { stream.write(route.toString().getBytes(StandardCharsets.UTF_8)); file.finishWrite(stream); }
   catch(Exception e) { file.failWrite(stream); throw e; }
   return true;
  } catch(Exception e) { return false; }
 }
 @Override protected void onStart() { super.onStart(); visible=true; }
 @Override protected void onStop() { visible=false; stopTracking(); super.onStop(); }
 @Override protected void onDestroy() { timer.removeCallbacks(tick); client.removeLocationUpdates(callback); super.onDestroy(); }
}