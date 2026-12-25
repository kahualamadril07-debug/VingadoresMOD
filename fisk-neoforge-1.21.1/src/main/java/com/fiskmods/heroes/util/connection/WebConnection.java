package com.fiskmods.heroes.util.connection;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.URL;
import java.security.cert.CertPathBuilderException;
import java.util.HashMap;
import java.util.Map;

/** Port fiel de WebConnection (1.7.10): conexão HTTP do marketplace — lógica original integral. */
public class WebConnection<E extends Exception> {
   private final URL url;
   private final WebConnection.ExceptionHandler<E> handler;
   private Map<String, String> properties;
   private int connectTimeout = 10000;
   private int readTimeout = 30000;

   private WebConnection(URL url, WebConnection.ExceptionHandler<E> handler) {
      this.url = url;
      this.handler = handler;
   }

   private WebConnection(URL url, WebConnection.ExceptionHandler<E> handler, Map<String, String> properties, int connectTimeout, int readTimeout) {
      this(url, handler);
      this.properties = properties;
      this.connectTimeout = connectTimeout;
      this.readTimeout = readTimeout;
   }

   public static WebConnection<?> start(URL url) {
      return new WebConnection(url, null);
   }

   public static WebConnection<?> start(String url) throws MalformedURLException {
      return start(new URL(url));
   }

   public WebConnection<E> timeout(int connectTimeout, int readTimeout) {
      this.connectTimeout = connectTimeout;
      this.readTimeout = readTimeout;
      return this;
   }

   public WebConnection<E> property(String key, String value) {
      if (this.properties == null) {
         this.properties = new HashMap<>();
      }

      this.properties.put(key, value);
      return this;
   }

   public <F extends Exception> WebConnection<F> orThrow(WebConnection.ExceptionHandler<F> handler) {
      return new WebConnection<>(this.url, handler, this.properties, this.connectTimeout, this.readTimeout);
   }

   public InputStream stream() throws E, IOException, NoCertificateException {
      try {
         WebHelper.validateCertification();
         HttpURLConnection conn = (HttpURLConnection)this.url.openConnection();
         conn.setRequestProperty("User-Agent", "fiskheroes/2.4.0");
         conn.setConnectTimeout(this.connectTimeout);
         conn.setReadTimeout(this.readTimeout);
         if (this.properties != null) {
            this.properties.forEach(conn::setRequestProperty);
         }

         if (this.handler != null) {
            int code = conn.getResponseCode();
            if (code / 100 != 2) {
               throw this.handler.handle(conn.getResponseMessage(), code);
            }
         }

         return conn.getInputStream();
      } catch (Exception e) {
         if (isCertificateException(e)) {
            throw WebHelper.failCertificateCheck();
         } else {
            throw e;
         }
      }
   }

   private static boolean isCertificateException(Throwable t) {
      return t.getCause() != null ? isCertificateException(t.getCause()) : t instanceof CertPathBuilderException;
   }

   public Reader read() throws E, IOException, NoCertificateException {
      return new InputStreamReader(this.stream());
   }

   public <T> T readJson(Gson gson, Class<T> type) throws E, IOException, NoCertificateException {
      try (Reader reader = this.read()) {
         return (T)gson.fromJson(reader, type);
      }
   }

   @FunctionalInterface
   public interface ExceptionHandler<E> {
      E handle(String message, int code);
   }
}
