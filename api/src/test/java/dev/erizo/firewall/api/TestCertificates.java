package dev.erizo.firewall.api;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;

/** Throwaway localhost certificates made with the JDK's keytool in a temporary folder for one test run. */
public final class TestCertificates {

    private final Path folder;
    private final String password = UUID.randomUUID().toString();

    private TestCertificates(Path folder) {
        this.folder = folder;
    }

    /** A server keystore for localhost and a truststore holding its certificate. */
    public static TestCertificates create() {
        try {
            TestCertificates certificates = new TestCertificates(Files.createTempDirectory("erizo-certs"));
            certificates.keytool("-genkeypair", "-alias", "server", "-keyalg", "RSA", "-keysize", "2048",
                    "-validity", "1", "-dname", "CN=localhost", "-ext", "SAN=dns:localhost,ip:127.0.0.1",
                    "-storetype", "PKCS12", "-keystore", certificates.keyStore().toString(),
                    "-storepass", certificates.password, "-keypass", certificates.password);
            certificates.keytool("-exportcert", "-alias", "server", "-keystore", certificates.keyStore().toString(),
                    "-storepass", certificates.password, "-file", certificates.folder.resolve("server.cer").toString());
            certificates.keytool("-importcert", "-noprompt", "-alias", "server",
                    "-file", certificates.folder.resolve("server.cer").toString(), "-storetype", "PKCS12",
                    "-keystore", certificates.trustStore().toString(), "-storepass", certificates.password);
            return certificates;
        } catch (IOException failed) {
            throw new IllegalStateException("Test certificates could not be created", failed);
        }
    }

    public Path keyStore() {
        return folder.resolve("server.p12");
    }

    public Path trustStore() {
        return folder.resolve("truststore.p12");
    }

    public String password() {
        return password;
    }

    /** A TLS context that trusts only the test certificate. */
    public SSLContext trustingContext() throws IOException, GeneralSecurityException {
        KeyStore trusted = KeyStore.getInstance("PKCS12");
        try (InputStream in = Files.newInputStream(trustStore())) {
            trusted.load(in, password.toCharArray());
        }
        TrustManagerFactory trust = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        trust.init(trusted);
        SSLContext context = SSLContext.getInstance("TLS");
        context.init(null, trust.getTrustManagers(), null);
        return context;
    }

    private void keytool(String... arguments) throws IOException {
        List<String> command = new ArrayList<>();
        command.add(Path.of(System.getProperty("java.home"), "bin", "keytool").toString());
        command.addAll(List.of(arguments));
        try {
            Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            String output = new String(process.getInputStream().readAllBytes());
            if (process.waitFor() != 0) {
                throw new IOException("keytool failed: " + output);
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IOException("keytool was interrupted", interrupted);
        }
    }
}
