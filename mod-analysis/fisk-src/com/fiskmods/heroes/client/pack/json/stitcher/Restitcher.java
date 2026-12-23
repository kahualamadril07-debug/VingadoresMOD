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
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.data.IMetadataSection;
import net.minecraft.util.ResourceLocation;

public class Restitcher {
   public Restitcher() {
   }

   private static IResourceManager fromDir(final File dir) {
      return new IResourceManager() {
         public Set func_135055_a() {
            return null;
         }

         public IResource func_110536_a(final ResourceLocation location) throws IOException {
            return new IResource() {
               public boolean func_110528_c() {
                  return false;
               }

               public IMetadataSection func_110526_a(String p_110526_1_) {
                  return null;
               }

               public InputStream func_110527_b() {
                  try {
                     return new FileInputStream(new File(dir, location.func_110623_a()));
                  } catch (FileNotFoundException e) {
                     throw new RuntimeException(e);
                  }
               }
            };
         }

         public List func_135056_b(ResourceLocation p_135056_1_) throws IOException {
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
