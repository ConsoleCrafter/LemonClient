package com.lemonclient.client.command.commands;

 import com.google.gson.JsonObject;
 import com.google.gson.JsonParser;
 import com.lemonclient.api.util.misc.MessageBus;
 import com.lemonclient.client.command.Command;
 import com.lemonclient.client.command.Command.Declaration;
 import java.io.BufferedWriter;
 import java.io.FileReader;
 import java.io.FileWriter;
 import java.io.IOException;
 import java.util.HashMap;
 import net.minecraft.item.ItemStack;

 @Declaration(name = "AutoGear", syntax = "gear set/save/del/list [name]", alias = {"gear", "gr", "kit"})
 public class AutoGearCommand
   extends Command
 {
   private static final String pathSave = "LemonClient/Misc/AutoGear.json";
   private static final HashMap<String, String> errorMessage = new HashMap<String, String>()
     {

     };

   public void onCommand(String command, String[] message, boolean none) {
     switch (message[0].toLowerCase()) {

       case "list":
         if (message.length == 1)
         { listMessage(); }
         else { errorMessage("NoPar"); }
          return;
       case "set":
         if (message.length == 2)
         { set(message[1]); }
         else { errorMessage("NoPar"); }
          return;
       case "save":
       case "add":
       case "create":
         if (message.length == 2)
         { save(message[1]); }
         else { errorMessage("NoPar"); }
          return;
       case "del":
         if (message.length == 2)
         { delete(message[1]); }
         else { errorMessage("NoPar"); }

         return;
     }

     MessageBus.sendCommandMessage("AutoGear message is: gear set/save/del/list [name]", true);
   }

   private void listMessage() {
     JsonObject completeJson = new JsonObject();
     String string = "";

     try {
       completeJson = (new JsonParser()).parse(new FileReader("LemonClient/Misc/AutoGear.json")).getAsJsonObject();
       int lenghtJson = completeJson.entrySet().size();
       for (int i = 0; i < lenghtJson; i++) {
         String item = (new JsonParser()).parse(new FileReader("LemonClient/Misc/AutoGear.json")).getAsJsonObject().entrySet().toArray()[i].toString().split("=")[0];
         if (!item.equals("pointer"))
           if (string.equals("")) { string = item; }
           else { string = string + ", " + item; }

       }
       MessageBus.sendCommandMessage("Kit avaible: " + string, true);
     }
     catch (IOException e) {

       errorMessage("NoEx");
     }
   }

   private void delete(String name) {
     JsonObject completeJson = new JsonObject();

     try {
       completeJson = (new JsonParser()).parse(new FileReader("LemonClient/Misc/AutoGear.json")).getAsJsonObject();
       if (completeJson.get(name) != null && !name.equals("pointer"))

       { completeJson.remove(name);

         if (completeJson.get("pointer").getAsString().equals(name)) {
           completeJson.addProperty("pointer", "none");
         }
         saveFile(completeJson, name, "deleted"); }
       else { errorMessage("NoEx"); }

     } catch (IOException e) {

       errorMessage("NoEx");
     }
   }

   private void set(String name) {
     JsonObject completeJson = new JsonObject();

     try {
       completeJson = (new JsonParser()).parse(new FileReader("LemonClient/Misc/AutoGear.json")).getAsJsonObject();
       if (completeJson.get(name) != null && !name.equals("pointer"))

       { completeJson.addProperty("pointer", name);

         saveFile(completeJson, name, "selected"); }
       else { errorMessage("NoEx"); }

     } catch (IOException e) {

       errorMessage("NoEx");
     }
   }

   private void save(String name) {
     JsonObject completeJson = new JsonObject();

     try {
       completeJson = (new JsonParser()).parse(new FileReader("LemonClient/Misc/AutoGear.json")).getAsJsonObject();
       if (completeJson.get(name) != null && !name.equals("pointer")) {
         errorMessage("Exist");

         return;
       }
     } catch (IOException e) {

       completeJson.addProperty("pointer", "none");
     }

     StringBuilder jsonInventory = new StringBuilder();
     for (ItemStack item : mc.field_71439_g.field_71071_by.field_70462_a)
     {
       jsonInventory.append(item.func_77973_b().getRegistryName().toString() + item.func_77960_j()).append(" ");
     }

     completeJson.addProperty(name, jsonInventory.toString());

     saveFile(completeJson, name, "saved");
   }

   private void saveFile(JsonObject completeJson, String name, String operation) {
     try {
       BufferedWriter bw = new BufferedWriter(new FileWriter("LemonClient/Misc/AutoGear.json"));

       bw.write(completeJson.toString());

       bw.close();

       MessageBus.printDebug("Kit " + name + " " + operation, Boolean.valueOf(false));
     } catch (IOException e) {
       errorMessage("Saving");
     }
   }

   private static void errorMessage(String e) {
     MessageBus.printDebug("Error: " + (String)errorMessage.get(e), Boolean.valueOf(true));
   }

   public static String getCurrentSet() {
     JsonObject completeJson = new JsonObject();

     try {
       completeJson = (new JsonParser()).parse(new FileReader("LemonClient/Misc/AutoGear.json")).getAsJsonObject();
       if (!completeJson.get("pointer").getAsString().equals("none")) {
         return completeJson.get("pointer").getAsString();
       }
     }
     catch (IOException iOException) {}

     errorMessage("NoEx");
     return "";
   }

   public static String getInventoryKit(String kit) {
     JsonObject completeJson = new JsonObject();

     try {
       completeJson = (new JsonParser()).parse(new FileReader("LemonClient/Misc/AutoGear.json")).getAsJsonObject();
       return completeJson.get(kit).getAsString();

     }
     catch (IOException iOException) {

       errorMessage("NoEx");
       return "";
     }
   }
 }
