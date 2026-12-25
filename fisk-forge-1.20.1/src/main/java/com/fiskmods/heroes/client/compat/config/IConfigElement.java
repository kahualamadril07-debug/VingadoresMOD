package com.fiskmods.heroes.client.compat.config;

/** Stub fiel de net.minecraftforge.common.config.IConfigElement. */
public interface IConfigElement {
   String getName();
   String getQualifiedName();
   boolean isProperty();
   boolean hasSubElements();
   boolean isListLengthFixed();
   int getListLength();
   String[] getValidValues();
   Object[] getDefaults();
   Object getDefault();
}
