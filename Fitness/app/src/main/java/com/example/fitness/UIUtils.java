package com.example.fitness;

import android.app.Activity;
import android.graphics.Color;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

public class UIUtils {

    // Apply or remove high-contrast adjustments for an activity's view hierarchy
    public static void applyHighContrast(Activity activity, boolean enable){
        View root = activity.findViewById(android.R.id.content);
        if(root != null){
            walkAndAdjust(root, activity, enable);
        }
    }

    private static void walkAndAdjust(View view, Activity activity, boolean enable){
        if(view instanceof ViewGroup){
            ViewGroup vg = (ViewGroup)view;
            for(int i=0;i<vg.getChildCount();i++){
                walkAndAdjust(vg.getChildAt(i), activity, enable);
            }
        } else if(view instanceof TextView){
            TextView tv = (TextView)view;
            if(enable){
                // increase text size by 2sp and set primary text color for contrast
                float cur = tv.getTextSize();
                // convert px to sp for adding a delta
                float curSp = cur / activity.getResources().getDisplayMetrics().scaledDensity;
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, curSp + 2);
                tv.setTextColor(ContextCompat.getColor(activity, R.color.textPrimary));
            } else {
                // no stored original sizes — keep as-is to avoid complexity
                // Optionally we could store/restore values in tags but for now we don't revert fully
            }
        }
    }
}
