package com.fiskmods.heroes.util.connection;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.KeyManagementException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;

/** Port fiel de TlsCertificateInstaller (1.7.10) — original integral (java puro, sem APIs Minecraft). */
public final class TlsCertificateInstaller implements AutoCloseable {
   private static final char[] DEFAULT_PASSWORD = "changeit".toCharArray();
   private static final Path KEY_STORE_PATH = Paths.get(System.getProperty("java.home"), "lib/security/cacerts");
   private final KeyStore keyStore;

   private TlsCertificateInstaller(KeyStore keyStore) {
      this.keyStore = keyStore;
   }

   public static TlsCertificateInstaller open() throws KeyStoreException, IOException, CertificateException, NoSuchAlgorithmException {
      KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());

      try (InputStream input = Files.newInputStream(KEY_STORE_PATH)) {
         keyStore.load(input, DEFAULT_PASSWORD);
      }

      return new TlsCertificateInstaller(keyStore);
   }

   public void install(String alias, InputStream input) throws CertificateException, KeyStoreException {
      CertificateFactory certificateFactory = CertificateFactory.getInstance("X.509");
      Certificate certificate = certificateFactory.generateCertificate(input);
      this.keyStore.setCertificateEntry(alias, certificate);
   }

   @Override
   public void close() throws NoSuchAlgorithmException, KeyStoreException, KeyManagementException {
      TrustManagerFactory trustManagerFactory = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
      trustManagerFactory.init(this.keyStore);
      SSLContext sslContext = SSLContext.getInstance("TLS");
      sslContext.init(null, trustManagerFactory.getTrustManagers(), null);
      SSLContext.setDefault(sslContext);
   }
}
