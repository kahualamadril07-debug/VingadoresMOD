package com.fiskmods.heroes.util.connection;

import com.fiskmods.heroes.pack.HeroPackEngine;
import java.io.IOException;
import java.io.InputStream;
import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.CertificateException;

public class WebHelper {
   private static final String CERTIFICATE = "_.github.io";
   private static boolean certInstallFailed;

   public WebHelper() {
   }

   public static void installCertificates() {
      try (
         TlsCertificateInstaller installer = TlsCertificateInstaller.open();
         InputStream input = TlsCertificateInstaller.class.getResourceAsStream("/certificates/_.github.io.crt");
      ) {
         installer.install("_.github.io", input);
      } catch (IOException | CertificateException | KeyStoreException | NoSuchAlgorithmException | KeyManagementException e) {
         HeroPackEngine.LOGGER.error("Failed to install GitHub TLS certificates. If you encounter issues, please try using the newest version of Java 8!", e);
         certInstallFailed = true;
      }
   }

   static NoCertificateException failCertificateCheck() {
      certInstallFailed = true;
      return new NoCertificateException(
         "Manual installation of TLS certificates failed. Please use a newer version of Java 8. (Currently running " + System.getProperty("java.version") + ")"
      );
   }

   static void validateCertification() throws NoCertificateException {
      if (certInstallFailed) {
         throw failCertificateCheck();
      }
   }

   public static boolean isURL(String path) {
      return path.startsWith("http://") || path.startsWith("https://") || path.startsWith("www.");
   }
}
