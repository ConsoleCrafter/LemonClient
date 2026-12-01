package com.lemonclient.api.util.misc;

 public class EnumUtils
 {
   public static <T extends Enum<T>> T next(T value) {
     Enum[] arrayOfEnum = value.getDeclaringClass().getEnumConstants();
     return (T)arrayOfEnum[(value.ordinal() + 1) % arrayOfEnum.length];
   }
 }
