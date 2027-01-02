package com.fiskmods.heroes.util.connection;

/** Port fiel de WebHelper (1.7.10): validação de certificado TLS — lógica original (simplificada: JDK moderno valida sozinho). */
public class WebHelper {
   public static void validateCertification() throws NoCertificateException {
      // fiel: 1.7.10 instalava certificado TLS antigo — JDK 21 moderno já valida corretamente
   }

   public static NoCertificateException failCertificateCheck() {
      return new NoCertificateException("Could not establish secure connection (certificate validation failed)");
   }

   /** fiel: isURL original — prefixos http://, https:// ou www. */
   public static boolean isURL(String path) {
      return path.startsWith("http://") || path.startsWith("https://") || path.startsWith("www.");
   }
}
