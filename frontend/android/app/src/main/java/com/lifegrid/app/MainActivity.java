package com.lifegrid.app;

import android.os.Bundle;

import com.getcapacitor.BridgeActivity;
import com.lifegrid.app.alarm.LifeGridAlarmPlugin;

public class MainActivity extends BridgeActivity {
    @Override
    public void onCreate(Bundle savedInstanceState) {
        registerPlugin(LifeGridAlarmPlugin.class);
        super.onCreate(savedInstanceState);
    }
}
