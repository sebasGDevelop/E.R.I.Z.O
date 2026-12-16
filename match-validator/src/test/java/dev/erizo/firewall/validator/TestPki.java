package dev.erizo.firewall.validator;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.util.UUID;
import javax.net.ssl.SSLContext;
import okhttp3.tls.HandshakeCertificates;
import okhttp3.tls.HeldCertificate;

/** A throwaway certificate authority with a localhost server certificate and an API client certificate. */
final class TestPki {

    private final HeldCertificate authority = new HeldCertificate.Builder()
            .certificateAuthority(0).commonName("test-ca").build();
    private final HeldCertificate server = new HeldCertificate.Builder()
            .commonName("localhost").addSubjectAlternativeName("localhost").signedBy(authority).build();
    private final HeldCertificate client = new HeldCertificate.Builder()
            .commonName("api").signedBy(authority).build();
    private final HeldCertificate stranger = new HeldCertificate.Builder().commonName("stranger").build();
    private final String password = UUID.randomUUID().toString();
    private final Path folder;

    TestPki() {
        try {
            folder = Files.createTempDirectory("erizo-pki");
        } catch (IOException failed) {
            throw new IllegalStateException(failed);
        }
    }

    String password() {
        return password;
    }

    /** The server's key store: its certificate chain up to the test authority. */
    Path serverKeyStore() throws IOException, GeneralSecurityException {
        KeyStore store = KeyStore.getInstance("PKCS12");
        store.load(null, password.toCharArray());
        store.setKeyEntry("server", server.keyPair().getPrivate(), password.toCharArray(),
                new Certificate[] {server.certificate(), authority.certificate()});
        return write(store, "server.p12");
    }

    /** A truststore holding only the test authority. */
    Path trustStore() throws IOException, GeneralSecurityException {
        KeyStore store = KeyStore.getInstance("PKCS12");
        store.load(null, password.toCharArray());
        store.setCertificateEntry("test-ca", authority.certificate());
        return write(store, "truststore.p12");
    }

    /** A client that trusts the server and presents the API's certificate. */
    SSLContext clientWithCertificate() {
        return clientHolding(client);
    }

    /** A client that trusts the server and presents a certificate from another authority. */
    SSLContext clientWithStrangerCertificate() {
        return clientHolding(stranger);
    }

    /** A client that trusts the server and presents no certificate. */
    SSLContext clientWithoutCertificate() {
        return new HandshakeCertificates.Builder().addTrustedCertificate(authority.certificate()).build().sslContext();
    }

    private SSLContext clientHolding(HeldCertificate certificate) {
        return new HandshakeCertificates.Builder()
                .addTrustedCertificate(authority.certificate())
                .heldCertificate(certificate)
                .build()
                .sslContext();
    }

    private Path write(KeyStore store, String name) throws IOException, GeneralSecurityException {
        Path file = folder.resolve(name);
        try (OutputStream out = Files.newOutputStream(file)) {
            store.store(out, password.toCharArray());
        }
        return file;
    }
}
