package com.dhruvtej.payoff;

import android.app.Application;
import android.view.View;

public class ValuePassHelper extends Application {
    public View onTopView;
    public static volatile boolean accessibilityEnabled = false;

    void setOnTopView(View onTopView){
        this.onTopView = onTopView;
    }

    View getOnTopView(){
        return onTopView;
    }
}
