package com.systemhalted.encri.images.vault

import android.content.pm.PackageInfo
import android.content.pm.Signature
import android.content.pm.SigningInfo
import android.os.Build
import com.systemhalted.encri.client.Encri
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadow.api.Shadow
import org.robolectric.shadows.ShadowSigningInfo

/**
 * An encri signed by this app's own key, which the client trusts by default, so encri's screens can be asked for
 * (encri-api L33). The app's own package keeps everything else Robolectric read from its manifest.
 */
fun installTrustedEncri() {
    val context = RuntimeEnvironment.getApplication()
    val packages = shadowOf(context.packageManager)
    packages.installPackage(PackageInfo().apply { packageName = Encri.PACKAGE })
    listOf(Encri.PACKAGE, context.packageName).forEach { packages.getInternalMutablePackageInfo(it).signWith(KEY) }
}

private val KEY = Signature(ByteArray(64) { 7 })

@Suppress("DEPRECATION") // `signatures` is what checkSignatures compares first, at every level.
private fun PackageInfo.signWith(key: Signature) {
    signatures = arrayOf(key)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        signingInfo = SigningInfo().also { Shadow.extract<ShadowSigningInfo>(it).setSignatures(arrayOf(key)) }
    }
}
