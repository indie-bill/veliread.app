package mobi.librera.libgooglepro;

import android.app.Activity;

public class RefiewForm {
    public static void show(Activity activity, Runnable closeActivityRunnable) {
        if (closeActivityRunnable != null) {
            closeActivityRunnable.run();
        }
    }
}
