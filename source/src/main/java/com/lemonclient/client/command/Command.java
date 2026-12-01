package com.lemonclient.client.command;

 import java.lang.annotation.ElementType;
 import java.lang.annotation.Retention;
 import java.lang.annotation.RetentionPolicy;
 import java.lang.annotation.Target;
 import net.minecraft.client.Minecraft;

 public abstract class Command
 {
   protected static final Minecraft mc = Minecraft.func_71410_x();

   private Declaration getDeclaration() {
     return getClass().<Declaration>getAnnotation(Declaration.class);
   }

   private final String name = getDeclaration().name();
   private final String[] alias = getDeclaration().alias();
   private final String syntax = getDeclaration().syntax();

   public String getName() {
     return this.name;
   }

   public String getSyntax() {
     return CommandManager.getCommandPrefix() + this.syntax;
   }

   public String[] getAlias() {
     return this.alias;
   }

   public abstract void onCommand(String paramString, String[] paramArrayOfString, boolean paramBoolean);

   @Retention(RetentionPolicy.RUNTIME)
   @Target({ElementType.TYPE})
   public static @interface Declaration {
     String name();

     String syntax();

     String[] alias();
   }
 }
