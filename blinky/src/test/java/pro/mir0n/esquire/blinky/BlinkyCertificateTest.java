package pro.mir0n.esquire.blinky;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.X509KeyManager;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.Key;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class BlinkyCertificateTest {

    @TempDir
    static Path dir;
    static Path cert;
    static Path key;

    //xxx: a real key pair from the JDK's keytool, written out as the two PEM files openssl would write
    @BeforeAll
    static void pair() throws Exception {
        Path store = dir.resolve("pair.p12");
        String keytool = Path.of(System.getProperty("java.home"), "bin", "keytool").toString();
        Process process = new ProcessBuilder(keytool, "-genkeypair", "-alias", "c", "-keyalg", "RSA",
                "-keysize", "2048", "-dname", "CN=mainadmin", "-validity", "1", "-storetype", "PKCS12",
                "-keystore", store.toString(), "-storepass", "test-only").redirectErrorStream(true).start();
        assertEquals(0, process.waitFor());
        KeyStore keyStore = KeyStore.getInstance("PKCS12");
        try (InputStream in = Files.newInputStream(store)) {
            keyStore.load(in, "test-only".toCharArray());
        }
        Certificate certificate = keyStore.getCertificate("c");
        Key privateKey = keyStore.getKey("c", "test-only".toCharArray());
        cert = dir.resolve("c.crt");
        key = dir.resolve("c.key");
        Files.writeString(cert, pem("CERTIFICATE", certificate.getEncoded()), StandardCharsets.US_ASCII);
        Files.writeString(key, pem("PRIVATE KEY", privateKey.getEncoded()), StandardCharsets.US_ASCII);
    }

    private static String pem(String type, byte[] der) {
        return "-----BEGIN " + type + "-----\n" + Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(der)
                + "\n-----END " + type + "-----\n";
    }

    @Test
    @DisplayName("a PEM certificate and its PKCS#8 key: a key manager that offers the certificate")
    void keyManagers() {
        KeyManagerFactory factory = BlinkyCertificate.keyManagersOf(cert, key);
        X509KeyManager manager = (X509KeyManager) factory.getKeyManagers()[0];
        String alias = manager.chooseClientAlias(new String[]{"RSA"}, null, null);
        assertNotNull(alias);
        assertEquals("CN=mainadmin", manager.getCertificateChain(alias)[0].getSubjectX500Principal().getName());
        assertNotNull(BlinkyCertificate.sslContextOf(cert, key));
    }

    @Test
    @DisplayName("a key file that is not PKCS#8 PEM: a BlinkyException that names it")
    void notPkcs8() throws Exception {
        Path rsaKey = dir.resolve("rsa.key");
        Files.writeString(rsaKey, "-----BEGIN RSA PRIVATE KEY-----\nAAAA\n-----END RSA PRIVATE KEY-----\n");
        BlinkyException e = assertThrows(BlinkyException.class, () -> BlinkyCertificate.keyManagersOf(cert, rsaKey));
        assertTrue(e.getMessage().contains("PKCS#8"), e.getMessage());
    }
}
