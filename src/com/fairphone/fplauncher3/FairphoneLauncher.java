package com.fairphone.fplauncher3;

import com.android.launcher3.Launcher;

public class FairphoneLauncher extends Launcher {

    public FairphoneLauncher() {
        setLauncherCallbacks(new FairphoneLauncherCallbacks(this));
    }
}
