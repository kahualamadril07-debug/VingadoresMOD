package com.fiskmods.heroes.client.texture;

import com.mojang.blaze3d.platform.GlStateManager;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Port fiel de ThreadCachedImage (1.7.10): imagem baixada em thread (capas/texturas web)
 * com upload preguiçoso. SimpleTexture/TextureUtil 1.7.10 viram AbstractTexture +
 * NativeImage no 1.21.1.
 */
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
      AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(location);
      if (texture == null) {
         AbstractTexture var4 = image.new ThreadDownloadCachedImage(null, url, location);
         Minecraft.getInstance().getTextureManager().register(location, var4);
      }

      cache.put(url, image);
      return image;
   }

   private class ThreadDownloadCachedImage extends AbstractTexture {
      private final File fileOutput;
      private final String imageUrl;
      private final ResourceLocation location;
      private BufferedImage bufferedImage;
      private Thread imageThread;
      private boolean textureUploaded;

      public ThreadDownloadCachedImage(File output, String url, ResourceLocation location) {
         this.fileOutput = output;
         this.imageUrl = url;
         this.location = location;
      }

      private void checkTextureUploaded() {
         if (!this.textureUploaded && this.bufferedImage != null) {
            GlStateManager._bindTexture(super.getId());
            TextureHelper.toNativeImage(this.bufferedImage).upload(0, 0, 0, false);
            this.textureUploaded = true;
         }
      }

      @Override
      public int getId() {
         this.checkTextureUploaded();
         return super.getId();
      }

      public void setBufferedImage(BufferedImage image) {
         this.bufferedImage = image;
         ThreadCachedImage.this.width = image.getWidth();
         ThreadCachedImage.this.height = image.getHeight();
         ThreadCachedImage.this.loaded = true;
      }

      @Override
      public void loadTexture(ResourceManager manager) throws IOException {
         if (this.bufferedImage == null && this.location != null) {
            this.setBufferedImage(TextureHelper.readImage(manager, this.location));
         }

         if (this.imageThread == null) {
            if (this.fileOutput != null && this.fileOutput.isFile()) {
               ThreadCachedImage.LOGGER.debug("Loading http texture from local cache ({})", this.fileOutput);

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
         ThreadCachedImage.LOGGER.debug("Downloading http texture from {} to {}", this.imageUrl, this.fileOutput);

         try {
            connection = (HttpURLConnection) new URL(this.imageUrl).openConnection(Minecraft.getInstance().getProxy());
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
         } finally {
            if (connection != null) {
               connection.disconnect();
            }
         }
      }
   }
}
