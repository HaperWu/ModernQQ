package io.github.haperwu.modernqq.zygisk

import java.lang.reflect.Executable
import java.lang.reflect.Method

/** JNI bridge for the Zygisk payload. Native methods are registered by libmodernqq_zygisk.so. */
object ZygiskNative {
    @JvmStatic
    external fun initLsPlant(artPath: String, libPath: String): Boolean

    @JvmStatic
    external fun hookExecutable(target: Executable, hooker: Any, callback: Method): Executable?

    @JvmStatic
    external fun unhookExecutable(target: Executable): Boolean

    /** Root companion reads the module app's fixed-path settings.xml for the given user. */
    @JvmStatic
    external fun readModuleSettingsXml(userId: Int): ByteArray?
}
