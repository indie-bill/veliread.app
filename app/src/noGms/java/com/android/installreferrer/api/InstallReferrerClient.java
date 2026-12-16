package com.android.installreferrer.api;

import android.content.Context;
import android.os.RemoteException;

/**
 * Pure-FOSS stand-in for Google Play Install Referrer in F-Droid / noGms builds.
 * Returns SERVICE_UNAVAILABLE without linking any proprietary Google Play library.
 */
public class InstallReferrerClient {

    public static final class InstallReferrerResponse {
        public static final int OK = 0;
        public static final int SERVICE_UNAVAILABLE = 2;
    }

    public static final class Builder {
        private Builder(Context context) {
        }

        public InstallReferrerClient build() {
            return new InstallReferrerClient();
        }
    }

    public static Builder newBuilder(Context context) {
        return new Builder(context);
    }

    public void startConnection(InstallReferrerStateListener listener) {
        if (listener != null) {
            listener.onInstallReferrerSetupFinished(InstallReferrerResponse.SERVICE_UNAVAILABLE);
        }
    }

    public ReferrerDetails getInstallReferrer() throws RemoteException {
        return null;
    }

    public void endConnection() {
    }
}
