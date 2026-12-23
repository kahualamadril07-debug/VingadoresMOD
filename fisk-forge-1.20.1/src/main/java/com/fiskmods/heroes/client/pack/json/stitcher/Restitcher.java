package com.fiskmods.heroes.client.pack.json.stitcher;

import com.fiskmods.heroes.client.texture.TextureHelper;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;
import net.minecraft.server.packs.resources.language.IResource;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.server.packs.resources.language.data.IMetadataSection;
import net.minecraft.resources.ResourceLocation;

public class Restitcher {
   public Restitcher() {
   }

   private static IResourceManager fromDir(final File dir) {
      return new IResourceManager() {
         public Set getResourceDomains() {
            return null;
         }

         public IResource getResource(final ResourceLocation location) throws IOException {
            return new IResource() {
               public boolean hasMetadata() {
                  return false;
               }

               public IMetadataSection getMetadata(String p_110526_1_) {
                  return null;
               }

               public InputStream getInputStream() {
                  try {
                     return new FileInputStream(new File(dir, location.getResourcePath()));
                  } catch (FileNotFoundException e) {
                     throw new RuntimeException(e);
                  }
               }
            };
         }

         public List getAllResources(ResourceLocation p_135056_1_) throws IOException {
            return null;
         }
      };
   }

   public static void main(String[] args) throws IOException {
      File dir = new File("C:\\Users\\fiskr\\Desktop\\stitcher test");
      IResourceManager manager = fromDir(dir);
      JsonTextureStitcher stitcher = JsonTextureStitcher.READER.read(manager, new ResourceLocation("stitcher"));
      BufferedImage in = TextureHelper.readImage(manager, new ResourceLocation("in.png"));
      BufferedImage out = stitcher.restitch(in);
      new File(dir, "out.png");
      File file = new File("C:\\Users\\fiskr\\IdeaProjects\\FiskHeroes\\eclipse\\mods\\tabula\\textures\\iron_man_helmet.png");
      ImageIO.write(out, "png", file);
   }
}
