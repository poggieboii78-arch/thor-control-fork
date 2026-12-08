import com.android.apksig.ApkSigner;
import com.android.apksig.ApkVerifier;
import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;

/** Signs an already aligned CI APK with the local fork key; never prints the password. */
public final class LocalApkSigner {
    public static void main(String[] args) throws Exception {
        if (args.length != 5) {
            throw new IllegalArgumentException("usage: LocalApkSigner keystore.p12 password-file alias input.apk output.apk");
        }
        char[] password = Files.readString(Path.of(args[1])).trim().toCharArray();
        KeyStore store = KeyStore.getInstance("PKCS12");
        try (FileInputStream input = new FileInputStream(args[0])) {
            store.load(input, password);
        }
        PrivateKey key = (PrivateKey) store.getKey(args[2], password);
        if (key == null) throw new IllegalStateException("signing key alias not found");
        List<X509Certificate> chain = new ArrayList<>();
        for (Certificate cert : store.getCertificateChain(args[2])) {
            chain.add((X509Certificate) cert);
        }
        ApkSigner.SignerConfig signer = new ApkSigner.SignerConfig.Builder(args[2], key, chain).build();
        new ApkSigner.Builder(List.of(signer))
                .setInputApk(new File(args[3]))
                .setOutputApk(new File(args[4]))
                .setMinSdkVersion(34)
                .setV1SigningEnabled(false)
                .setV2SigningEnabled(true)
                .setV3SigningEnabled(true)
                .setV4SigningEnabled(false)
                .setOtherSignersSignaturesPreserved(false)
                .build()
                .sign();
        ApkVerifier.Result result = new ApkVerifier.Builder(new File(args[4]))
                .setMinCheckedPlatformVersion(34)
                .build()
                .verify();
        if (!result.isVerified() || result.getSignerCertificates().size() != 1) {
            throw new IllegalStateException("APK signature verification failed: " + result.getErrors());
        }
        byte[] digest = MessageDigest.getInstance("SHA-256")
                .digest(result.getSignerCertificates().get(0).getEncoded());
        StringBuilder hex = new StringBuilder();
        for (byte b : digest) hex.append(String.format("%02x", b));
        System.out.println(new File(args[4]).getName() + " signer SHA-256: " + hex);
    }
}
