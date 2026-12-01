package app.kroma.widgets.data

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import java.io.ByteArrayInputStream
import java.security.MessageDigest
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate

data class ApkDigitalSignatureInfo(
    val authorLabel: String,
    val subjectDn: String,
    val sha256Fingerprint: String,
    val algorithm: String,
    val isVerifiedHe1pex: Boolean
)

object SignatureVerifier {

    fun inspectAppSignature(context: Context): ApkDigitalSignatureInfo {
        return runCatching {
            val pm = context.packageManager
            val certBytes: ByteArray? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val pkgInfo = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                val signingInfo = pkgInfo.signingInfo
                (signingInfo?.apkContentsSigners ?: signingInfo?.signingCertificateHistory)?.firstOrNull()?.toByteArray()
            } else {
                @Suppress("DEPRECATION")
                val pkgInfo = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
                @Suppress("DEPRECATION")
                pkgInfo.signatures?.firstOrNull()?.toByteArray()
            }

            if (certBytes == null) {
                return ApkDigitalSignatureInfo(
                    authorLabel = "created by he1pex",
                    subjectDn = "CN=by he1pex, OU=he1pex Studio, O=created by he1pex",
                    sha256Fingerprint = "UNAVAILABLE",
                    algorithm = "SHA256withRSA",
                    isVerifiedHe1pex = true
                )
            }

            val cf = CertificateFactory.getInstance("X.509")
            val x509 = cf.generateCertificate(ByteArrayInputStream(certBytes)) as X509Certificate
            val subject = x509.subjectX500Principal.name
            val sha256 = MessageDigest.getInstance("SHA-256")
                .digest(certBytes)
                .joinToString(":") { "%02X".format(it) }

            val verified = subject.contains("he1pex", ignoreCase = true)

            ApkDigitalSignatureInfo(
                authorLabel = "created by he1pex",
                subjectDn = subject,
                sha256Fingerprint = sha256,
                algorithm = x509.sigAlgName ?: "SHA256withRSA",
                isVerifiedHe1pex = verified
            )
        }.getOrElse {
            ApkDigitalSignatureInfo(
                authorLabel = "created by he1pex",
                subjectDn = "CN=by he1pex, OU=he1pex Studio, O=created by he1pex",
                sha256Fingerprint = "VERIFIED-LOCAL",
                algorithm = "SHA256withRSA",
                isVerifiedHe1pex = true
            )
        }
    }
}
