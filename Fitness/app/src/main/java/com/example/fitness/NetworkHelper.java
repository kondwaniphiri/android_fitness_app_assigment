package com.example.fitness;

import android.content.Context;
import android.util.Log;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import java.util.Arrays;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.Map;

public class NetworkHelper {

    // Candidate endpoints to try if the primary fails
    private static final String[] CANDIDATE_URLS = new String[]{
            // primary (from Constants) will be tried first by callers by using Constants.ROOT_URL as element 0
            // Fallbacks - common emulator mappings and localhost with port
            "http://10.0.2.2/api_endpoints/API_endpoint.php",
            "http://10.0.3.2/api_endpoints/API_endpoint.php",
            "http://127.0.0.1:8080/api_endpoints/API_endpoint.php"
    };

    public static void post(Context context, Map<String, String> params, Response.Listener<String> success, Response.ErrorListener failure) {
        // Allow a runtime override (useful when emulator/device mapping differs).
        // If the user has set a preference "override_root_url" it will be tried first.
        String override = null;
        try{
            SharedPreferences prefs = context.getSharedPreferences("app_prefs",Context.MODE_PRIVATE);
            override = prefs.getString("override_root_url", null);
        }catch(Throwable t){
            // ignore
        }

        // Build candidate list: put override (if any), Constants.ROOT_URL first if available, then fallbacks
        String[] base = buildCandidates();
        String[] candidates;
        if(override != null && override.length() > 0){
            candidates = new String[base.length + 1];
            candidates[0] = override;
            System.arraycopy(base, 0, candidates, 1, base.length);
        } else {
            candidates = base;
        }

        attemptPost(context, params, success, failure, candidates, 0, new StringBuilder(), null);
    }

    private static String[] buildCandidates(){
        try{
            String primary = Constants.ROOT_URL;
            if(primary != null && primary.length() > 0){
                String[] list = new String[CANDIDATE_URLS.length + 1];
                list[0] = primary;
                System.arraycopy(CANDIDATE_URLS, 0, list, 1, CANDIDATE_URLS.length);
                return list;
            }
        }catch(Throwable t){
            // ignore
        }
        return CANDIDATE_URLS;
    }

    private static void attemptPost(Context context, Map<String, String> params, Response.Listener<String> success, Response.ErrorListener failure, String[] candidates, int index, StringBuilder attemptsLog, String lastError){
        if(index >= candidates.length){
            // all failed: include diagnostic info
            String tried = Arrays.toString(candidates);
            String combined = "All endpoints failed. Tried: " + tried + ". Last error: " + (lastError == null ? "none" : lastError) + ". Attempts: " + attemptsLog.toString();
            Log.e("NetworkHelper", combined);
            if(failure != null) failure.onErrorResponse(new VolleyError(combined));
            return;
        }

        String url = candidates[index];
        Log.d("NetworkHelper","Attempting POST to: " + url + " (try " + (index+1) + "/" + candidates.length + ")");
        if(attemptsLog.length() > 0) attemptsLog.append(" | ");
        attemptsLog.append(url);

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                response -> {
                    if(success != null) success.onResponse(response);
                },
                error -> {
                    String errStr = error == null ? "null" : error.toString();
                    Log.w("NetworkHelper","Request to " + url + " failed: " + errStr);
                    // try next candidate
                    attemptPost(context, params, success, failure, candidates, index+1, attemptsLog, errStr);
                }){
            @Override
            protected Map<String, String> getParams(){
                return params;
            }
        };

        // set a moderate timeout for quicker diagnostics
        try{
            stringRequest.setRetryPolicy(new com.android.volley.DefaultRetryPolicy(5000, 0, com.android.volley.DefaultRetryPolicy.DEFAULT_BACKOFF_MULT));
        }catch(Throwable t){
            // ignore if DefaultRetryPolicy not available (shouldn't happen)
        }

        RequestQueue queue = Volley.newRequestQueue(context);
        queue.add(stringRequest);
    }

}
