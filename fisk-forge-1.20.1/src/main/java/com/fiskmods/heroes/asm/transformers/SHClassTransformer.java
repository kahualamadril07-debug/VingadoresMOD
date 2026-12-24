package com.fiskmods.heroes.asm.transformers;

import com.fiskmods.heroes.common.network.Side;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import com.fiskmods.heroes.common.compat.IClassTransformer;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodNode;

public abstract class SHClassTransformer implements IClassTransformer, Opcodes {
   protected static final String ASMHOOKS = "com/fiskmods/heroes/asm/ASMHooks";
   protected static final String ASMHOOKSCLIENT = "com/fiskmods/heroes/asm/ASMHooksClient";
   protected static final String MODELHELPER = "com/fiskmods/heroes/client/model/ModelHelper";
   protected static final String RENDERHOOKS = "com/fiskmods/heroes/client/SHRenderHooks";
   public static boolean obfuscatedEnv;
   private static boolean initVars = false;
   protected static String varPlayer;
   protected static String varEntity;
   protected static String varLivingBase;
   protected static String varAABB;
   protected static String varIBlockAccess;
   protected static String varBlock;
   protected static String varWorld;
   protected static String varResourceLocation;
   protected static String varItemStack;
   protected static String varSkyBlock;
   private SHClassTransformer.Transformer visitors = (t, u, v) -> v;
   private SHClassVisitor currentVisitor;
   private boolean init;

   public SHClassTransformer() {
   }

   public abstract void setupMappings();

   public static String map(String name, String devName) {
      return obfuscatedEnv ? name : devName;
   }

   public void visit(String classPath) {
      SHClassTransformer.Transformer transformer = this.visitors;
      SHClassVisitor visitor = this.currentVisitor = new SHClassVisitor(classPath);
      this.visitors = (t, u, v) -> transformer.transform(t, u, visitor.transform(t, u, v));
   }

   public void sideOnly(Side side) {
      this.currentVisitor.sideOnly(side);
   }

   public void writeClassFile(boolean result) {
      this.currentVisitor.writeClassFile(result);
   }

   public void patchMethod(String name, String devName, String desc, String devDesc, BiPredicate<InsnList, InsnList> func) {
      this.currentVisitor.patchMethod(name, devName, desc, devDesc, (m, out) -> func.test(m.instructions, out));
   }

   public void patchMethod(String name, String devName, String desc, BiPredicate<InsnList, InsnList> func) {
      this.patchMethod(name, devName, desc, desc, func);
   }

   public void patchMethod2(String name, String devName, String desc, String devDesc, BiPredicate<MethodNode, InsnList> func) {
      this.currentVisitor.patchMethod(name, devName, desc, devDesc, func);
   }

   public void patchMethod2(String name, String devName, String desc, BiPredicate<MethodNode, InsnList> func) {
      this.patchMethod2(name, devName, desc, desc, func);
   }

   public void rerouteReturn(String name, String devName, String desc, String devDesc, int returnCode, Consumer<InsnList> func) {
      this.patchMethod(name, devName, desc, devDesc, (in, out) -> {
         for (AbstractInsnNode node : in.toArray()) {
            if (node.getOpcode() == returnCode) {
               func.accept(out);
            }

            out.add(node);
         }

         return true;
      });
   }

   public void rerouteReturn(String name, String devName, String desc, int returnCode, Consumer<InsnList> func) {
      this.rerouteReturn(name, devName, desc, desc, returnCode, func);
   }

   public void patchField(String name, String devName, String desc, String devDesc, Predicate<FieldNode> func) {
      this.currentVisitor.patchField(name, devName, desc, devDesc, func);
   }

   public void patchField(String name, String devName, String desc, Predicate<FieldNode> func) {
      this.patchField(name, devName, desc, desc, func);
   }

   public void addInterface(String classPath) {
      this.currentVisitor.addInterface(() -> classPath);
   }

   public void addInterface(Supplier<Class<?>> clazz) {
      this.currentVisitor.addInterface(() -> Type.getInternalName(clazz.get()));
   }

   public void addMethod(MethodNode method) {
      this.currentVisitor.addMethod(method);
   }

   public void addField(FieldNode field) {
      this.currentVisitor.addField(field);
   }

   public void addGetter(String methodName, String fieldName, String fieldType) {
      this.addMethod(generateGetter(this.currentVisitor.classPath.replace('.', '/'), methodName, fieldName, fieldType));
   }

   public void addSetter(String methodName, String fieldName, String fieldType) {
      this.addMethod(generateSetter(this.currentVisitor.classPath.replace('.', '/'), methodName, fieldName, fieldType));
   }

   public byte[] transform(String name, String transformedName, byte[] bytes) {
      try {
         if (!initVars) {
            initVars = true;
            varPlayer = map("yz", "net/minecraft/entity/player/EntityPlayer");
            varEntity = map("sa", "net/minecraft/entity/Entity");
            varLivingBase = map("sv", "net/minecraft/entity/EntityLivingBase");
            varAABB = map("azt", "net/minecraft/util/AxisAlignedBB");
            varIBlockAccess = map("ahl", "net/minecraft/world/IBlockAccess");
            varBlock = map("aji", "net/minecraft/block/Block");
            varWorld = map("ahb", "net/minecraft/world/World");
            varResourceLocation = map("bqx", "net/minecraft/util/ResourceLocation");
            varItemStack = map("add", "net/minecraft/item/ItemStack");
            varSkyBlock = map("ahn", "net/minecraft/world/EnumSkyBlock");
         }

         if (!this.init) {
            this.setupMappings();
            this.currentVisitor = null;
            this.init = true;
         }

         return this.visitors.transform(name, transformedName, bytes);
      } catch (Exception e) {
         e.printStackTrace();
         return bytes;
      }
   }

   public static MethodNode generateSetter(String className, String methodName, String fieldName, String fieldType) {
      MethodNode mn = new MethodNode(1, methodName, "(" + fieldType + ")V", null, null);
      mn.visitCode();
      mn.visitVarInsn(25, 0);
      int opCode;
      if (fieldType.equals("I") || fieldType.equals("Z")) {
         opCode = 21;
      } else if (fieldType.equals("L")) {
         opCode = 22;
      } else if (fieldType.equals("F")) {
         opCode = 23;
      } else if (fieldType.equals("D")) {
         opCode = 24;
      } else {
         opCode = 25;
      }

      mn.visitVarInsn(opCode, 1);
      mn.visitFieldInsn(181, className, fieldName, fieldType);
      mn.visitInsn(177);
      mn.visitMaxs(2, 2);
      mn.visitEnd();
      return mn;
   }

   public static MethodNode generateGetter(String className, String methodName, String fieldName, String fieldType) {
      MethodNode mn = new MethodNode(1, methodName, "()" + fieldType, null, null);
      mn.visitCode();
      mn.visitVarInsn(25, 0);
      mn.visitFieldInsn(180, className, fieldName, fieldType);
      int opCode;
      if (fieldType.equals("I") || fieldType.equals("Z")) {
         opCode = 172;
      } else if (fieldType.equals("L")) {
         opCode = 173;
      } else if (fieldType.equals("F")) {
         opCode = 174;
      } else if (fieldType.equals("D")) {
         opCode = 175;
      } else {
         opCode = 176;
      }

      mn.visitInsn(opCode);
      mn.visitMaxs(1, 1);
      mn.visitEnd();
      return mn;
   }

   private interface Transformer {
      byte[] transform(String var1, String var2, byte[] var3) throws Exception;
   }
}
