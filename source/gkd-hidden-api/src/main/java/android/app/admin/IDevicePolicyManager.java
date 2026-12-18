package android.app.admin;

import android.os.IInterface;

public interface IDevicePolicyManager extends IInterface {
    abstract class Stub extends android.os.Binder implements IDevicePolicyManager {
        public static IDevicePolicyManager asInterface(android.os.IBinder obj) {
            throw new RuntimeException();
        }
    }
}