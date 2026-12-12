/*
 *  Esquire frameworks (tm)
 *  blinky -- the blinkyPostern client
 *
 *  Copyright(c) 2001, 2026 mir0n&co www.mir0n.pro
 *  mailto:mir0n.the.programmer@gmail.com
 *
 *  History:
 * 12/11/2026 mir0n  v2.0.5 -- created: an SSLContext from a client certificate and its unencrypted PKCS#8 PEM key --
 *                   sslContextOf(), keyManagersOf()
 */

package pro.mir0n.esquire.blinky;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

/**
 * A client certificate for the certificate sign-in, from two PEM files: the certificate and its private key
 * (PKCS#8, unencrypted, as openssl writes it). The files are read as the postern reads its own; no password.
 * The server is trusted as the JDK trusts it: -Djavax.net.ssl.trustStore for a self-signed one.
 */
public final class BlinkyCertificate {

    private static final String KEY_BEGIN = "-----BEGIN PRIVATE KEY-----";
    private static final String KEY_END = "-----END PRIVATE KEY-----";
    private static final String ALIAS = "blinky";

    private BlinkyCertificate() {}

    public static SSLContext sslContextOf(Path certificate, Path key) {
        SSLContext ret;
        try {
            ret = SSLContext.getInstance("TLS");
            ret.init(keyManagersOf(certificate, key).getKeyManagers(), null, null);
        } catch (BlinkyException e) {
            throw e;
        } catch (Exception e) {
            throw new BlinkyException("no TLS context for the certificate " + certificate + ": " + e, e);
        }
        return ret;
    }

    //xxx: the in-memory key store needs some password; it never leaves this method
    public static KeyManagerFactory keyManagersOf(Path certificate, Path key) {
        KeyManagerFactory ret;
        try {
            X509Certificate cert = certificateOf(certificate);
            PrivateKey privateKey = privateKeyOf(key, cert.getPublicKey().getAlgorithm());
            char[] password = new char[0];
            KeyStore store = KeyStore.getInstance("PKCS12");
            store.load(null, null);
            store.setKeyEntry(ALIAS, privateKey, password, new Certificate[]{cert});
            ret = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            ret.init(store, password);
        } catch (BlinkyException e) {
            throw e;
        } catch (Exception e) {
            throw new BlinkyException("the certificate " + certificate + " or its key " + key
                    + " cannot be read: " + e, e);
        }
        return ret;
    }

    private static X509Certificate certificateOf(Path file) throws Exception {
        X509Certificate ret;
        try (InputStream in = Files.newInputStream(file)) {
            ret = (X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(in);
        }
        return ret;
    }

    private static PrivateKey privateKeyOf(Path file, String algorithm) throws Exception {
        String pem = Files.readString(file, StandardCharsets.US_ASCII);
        int begin = pem.indexOf(KEY_BEGIN);
        int end = pem.indexOf(KEY_END);
        if (begin < 0 || end < begin) {
            throw new BlinkyException("the key " + file + " is not an unencrypted PKCS#8 PEM (BEGIN PRIVATE KEY)");
        }
        String body = pem.substring(begin + KEY_BEGIN.length(), end).replaceAll("\\s", "");
        byte[] der = Base64.getDecoder().decode(body);
        return KeyFactory.getInstance(algorithm).generatePrivate(new PKCS8EncodedKeySpec(der));
    }
}
