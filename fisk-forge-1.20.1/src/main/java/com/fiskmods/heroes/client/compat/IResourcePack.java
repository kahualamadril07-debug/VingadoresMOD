package com.fiskmods.heroes.client.compat;

/** Stub fiel de net.minecraft.client.resources.IResourcePack (1.7.10). */
public interface IResourcePack {
   Object getInputStream(Object location) throws java.io.IOException;
   boolean resourceExists(Object location);
   Object[] getResourceDomains();
   Object getPackMetadata(Object serializer, String section) throws java.io.IOException;
   Object getPackImage() throws java.io.IOException;
   String getPackName();
}
