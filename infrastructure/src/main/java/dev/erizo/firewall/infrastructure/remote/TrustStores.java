package dev.erizo.firewall.infrastructure.remote;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;

/** Builds TLS contexts that check server certificates against a PKCS12 truststore, never skipping the check. */
public final class TrustStores {

    private TrustStores() {
    }

    /** A TLS context that trusts exactly the certificates in the truststore file. */
    public static SSLContext trusting(Path trustStore, char[] password) {
        try (InputStream in = Files.newInputStream(trustStore)) {
            KeyStore trusted = KeyStore.getInstance("PKCS12");
            trusted.load(in, password);
            TrustManagerFactory trust = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            trust.init(trusted);
            SSLContext context = SSLContext.getInstance("TLS");
            context.init(null, trust.getTrustManagers(), null);
            return context;
        } catch (IOException | GeneralSecurityException unreadable) {
            throw new IllegalStateException("The truststore " + trustStore + " cannot be read", unreadable);
        }
    }

    /** The JVM's default TLS context, which trusts the certificates of the Java installation. */
    public static SSLContext systemDefault() {
        try {
            return SSLContext.getDefault();
        } catch (GeneralSecurityException missing) {
            throw new IllegalStateException("The JVM has no default TLS context", missing);
        }
    }
}
