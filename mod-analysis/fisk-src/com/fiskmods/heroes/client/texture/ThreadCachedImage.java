package com.fiskmods.heroes.client.texture;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ThreadCachedImage extends CachedImage {
   private static final Logger LOGGER = LogManager.getLogger();
   private static final AtomicInteger threadDownloadCounter = new AtomicInteger(0);
   private boolean loaded;

   public ThreadCachedImage(ResourceLocation location) {
      this.location = location;
   }

   @Override
   public boolean isLoading() {
      return !this.loaded;
   }

   public static CachedImage getOrLoad(ResourceLocation location, String url) {
      if (cache.containsKey(url)) {
         return cache.get(url);
      }

      ThreadCachedImage image = new ThreadCachedImage(location);
      ITextureObject texture = mc.func_110434_K().func_110581_b(location);
      if (texture == null) {
         ITextureObject var4 = image.new ThreadDownloadCachedImage(null, url, null);
         mc.func_110434_K().func_110579_a(location, var4);
      }

      cache.put(url, image);
      return image;
   }

   private class ThreadDownloadCachedImage extends SimpleTexture {
      private final File fileOutput;
      private final String imageUrl;
      private BufferedImage bufferedImage;
      private Thread imageThread;
      private boolean textureUploaded;

      public ThreadDownloadCachedImage(File output, String url, ResourceLocation location) {
         super(location);
         this.fileOutput = output;
         this.imageUrl = url;
      }

      private void checkTextureUploaded() {
         if (!this.textureUploaded && this.bufferedImage != null) {
            if (this.field_110568_b != null) {
               this.func_147631_c();
            }

            TextureUtil.func_110987_a(super.func_110552_b(), this.bufferedImage);
            this.textureUploaded = true;
         }
      }

      public int func_110552_b() {
         this.checkTextureUploaded();
         return super.func_110552_b();
      }

      public void setBufferedImage(BufferedImage image) {
         this.bufferedImage = image;
         ThreadCachedImage.this.width = image.getWidth();
         ThreadCachedImage.this.height = image.getHeight();
         ThreadCachedImage.this.loaded = true;
      }

      public void func_110551_a(IResourceManager manager) throws IOException {
         if (this.bufferedImage == null && this.field_110568_b != null) {
            super.func_110551_a(manager);
         }

         if (this.imageThread == null) {
            if (this.fileOutput != null && this.fileOutput.isFile()) {
               ThreadCachedImage.LOGGER.debug("Loading http texture from local cache ({})", new Object[]{this.fileOutput});

               try {
                  this.setBufferedImage(ImageIO.read(this.fileOutput));
               } catch (IOException e) {
                  ThreadCachedImage.LOGGER.error("Couldn't load skin " + this.fileOutput, e);
                  this.startDownload();
               }
            } else {
               this.startDownload();
            }
         }
      }

      protected void startDownload() {
         this.imageThread = new Thread(this::download, "Texture Downloader #" + ThreadCachedImage.threadDownloadCounter.incrementAndGet());
         this.imageThread.setDaemon(true);
         this.imageThread.start();
      }

      private void download() {
         HttpURLConnection connection = null;
         ThreadCachedImage.LOGGER.debug("Downloading http texture from {} to {}", new Object[]{this.imageUrl, this.fileOutput});

         try {
            connection = (HttpURLConnection)new URL(this.imageUrl).openConnection(Minecraft.func_71410_x().func_110437_J());
            connection.setDoInput(true);
            connection.setDoOutput(false);
            connection.connect();
            if (connection.getResponseCode() / 100 == 2) {
               BufferedImage image;
               if (this.fileOutput != null) {
                  FileUtils.copyInputStreamToFile(connection.getInputStream(), this.fileOutput);
                  image = ImageIO.read(this.fileOutput);
               } else {
                  image = ImageIO.read(connection.getInputStream());
               }

               this.setBufferedImage(image);
               return;
            }
         } catch (Exception exception) {
            ThreadCachedImage.LOGGER.error("Couldn't download http texture", exception);
            return;
         } finally {
            if (connection != null) {
               connection.disconnect();
            }
         }
      }
   }
}
