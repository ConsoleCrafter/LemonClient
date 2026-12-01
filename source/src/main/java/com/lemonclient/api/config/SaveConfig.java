package com.lemonclient.api.config;
 import com.google.gson.Gson;
 import com.google.gson.GsonBuilder;
 import com.google.gson.JsonArray;
 import com.google.gson.JsonElement;
 import com.google.gson.JsonObject;
 import com.google.gson.JsonParser;
 import com.google.gson.JsonPrimitive;
 import com.lemonclient.api.setting.Setting;
 import com.lemonclient.api.setting.values.ColorSetting;
 import com.lemonclient.api.util.player.social.Enemy;
 import com.lemonclient.api.util.player.social.Friend;
 import com.lemonclient.api.util.player.social.Ignore;
 import com.lemonclient.api.util.player.social.SocialManager;
 import com.lemonclient.client.LemonClient;
 import com.lemonclient.client.clickgui.GuiConfig;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.ModuleManager;
 import java.io.File;
 import java.io.IOException;
 import java.io.OutputStreamWriter;
 import java.nio.charset.StandardCharsets;
 import java.nio.file.Files;
 import java.nio.file.Path;
 import java.nio.file.Paths;
 import java.nio.file.attribute.FileAttribute;
 import com.lukflug.panelstudio.config.IConfigList;
 import com.lemonclient.client.command.CommandManager;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.SettingsManager;
 import com.lemonclient.api.setting.values.StringSetting;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.client.clickgui.LemonClientGUI;

 public class SaveConfig {
   public static final String fileName = "LemonClient/";
   private static final String moduleName = "Modules/";

   public static void init() {
     try {
       saveConfig();
       saveModules();
       saveEnabledModules();
       saveModuleKeyBinds();
       saveDrawnModules();
       saveToggleMessagesModules();
       saveCommandPrefix();
       saveCustomFont();
       saveFriendsList();
       saveEnemiesList();
       saveIgnoresList();
       saveClickGUIPositions();
     } catch (IOException e) {
       e.printStackTrace();
     }
   }
   private static final String mainName = "Main/"; private static final String miscName = "Misc/";
   private static void saveConfig() throws IOException {
     Path path = Paths.get("LemonClient/", new String[0]);
     if (!Files.exists(path, new java.nio.file.LinkOption[0])) {
       Files.createDirectories(path, (FileAttribute<?>[])new FileAttribute[0]);
     }
     Path path1 = Paths.get("LemonClient/Modules/", new String[0]);
     if (!Files.exists(path1, new java.nio.file.LinkOption[0])) {
       Files.createDirectories(path1, (FileAttribute<?>[])new FileAttribute[0]);
     }
     Path path2 = Paths.get("LemonClient/Main/", new String[0]);
     if (!Files.exists(path2, new java.nio.file.LinkOption[0])) {
       Files.createDirectories(path2, (FileAttribute<?>[])new FileAttribute[0]);
     }
     Path path3 = Paths.get("LemonClient/Misc/", new String[0]);
     if (!Files.exists(path3, new java.nio.file.LinkOption[0])) {
       Files.createDirectories(path3, (FileAttribute<?>[])new FileAttribute[0]);
     }
   }

   private static void registerFiles(String location, String name) throws IOException {
     Path path = Paths.get("LemonClient/" + location + name + ".json", new String[0]);
     if (Files.exists(path, new java.nio.file.LinkOption[0])) {
       File file = new File("LemonClient/" + location + name + ".json");
       file.delete();
     }
     Files.createFile(path, (FileAttribute<?>[])new FileAttribute[0]);
   }
   private static void saveModules() throws IOException {
     for (Module module : ModuleManager.getModules()) {
       try {
         saveModuleDirect(module);
       } catch (IOException e) {
         e.printStackTrace();
       }
     }
   }

   private static void saveModuleDirect(Module module) throws IOException {
     registerFiles("Modules/", module.getName());

     Gson gson = (new GsonBuilder()).setPrettyPrinting().create();
     OutputStreamWriter fileOutputStreamWriter = new OutputStreamWriter(Files.newOutputStream(Paths.get("LemonClient/Modules/" + module.getName() + ".json", new String[0]), new java.nio.file.OpenOption[0]), StandardCharsets.UTF_8);
     JsonObject moduleObject = new JsonObject();
     JsonObject settingObject = new JsonObject();
     moduleObject.add("Module", (JsonElement)new JsonPrimitive(module.getName()));

     for (Setting setting : SettingsManager.getSettingsForModule(module)) {
       if (setting instanceof BooleanSetting) {
         settingObject.add(setting.getConfigName(), (JsonElement)new JsonPrimitive((Boolean)((BooleanSetting)setting).getValue())); continue;
       }  if (setting instanceof IntegerSetting) {
         settingObject.add(setting.getConfigName(), (JsonElement)new JsonPrimitive((Number)((IntegerSetting)setting).getValue())); continue;
       }  if (setting instanceof DoubleSetting) {
         settingObject.add(setting.getConfigName(), (JsonElement)new JsonPrimitive((Number)((DoubleSetting)setting).getValue())); continue;
       }  if (setting instanceof ColorSetting) {
         settingObject.add(setting.getConfigName(), (JsonElement)new JsonPrimitive(Long.valueOf(((ColorSetting)setting).toLong()))); continue;
       }  if (setting instanceof ModeSetting) {
         settingObject.add(setting.getConfigName(), (JsonElement)new JsonPrimitive((String)((ModeSetting)setting).getValue())); continue;
       }  if (setting instanceof StringSetting) {
         settingObject.add(setting.getConfigName(), (JsonElement)new JsonPrimitive(((StringSetting)setting).getText()));
       }
     }
     moduleObject.add("Settings", (JsonElement)settingObject);
     String jsonString = gson.toJson((new JsonParser()).parse(moduleObject.toString()));
     fileOutputStreamWriter.write(jsonString);
     fileOutputStreamWriter.close();
   }

   private static void saveEnabledModules() throws IOException {
     registerFiles("Main/", "Toggle");

     Gson gson = (new GsonBuilder()).setPrettyPrinting().create();
     OutputStreamWriter fileOutputStreamWriter = new OutputStreamWriter(Files.newOutputStream(Paths.get("LemonClient/Main/Toggle.json", new String[0]), new java.nio.file.OpenOption[0]), StandardCharsets.UTF_8);
     JsonObject moduleObject = new JsonObject();
     JsonObject enabledObject = new JsonObject();

     for (Module module : ModuleManager.getModules())
     {
       enabledObject.add(module.getName(), (JsonElement)new JsonPrimitive(Boolean.valueOf(module.isEnabled())));
     }
     moduleObject.add("Modules", (JsonElement)enabledObject);
     String jsonString = gson.toJson((new JsonParser()).parse(moduleObject.toString()));
     fileOutputStreamWriter.write(jsonString);
     fileOutputStreamWriter.close();
   }

   private static void saveModuleKeyBinds() throws IOException {
     registerFiles("Main/", "Bind");

     Gson gson = (new GsonBuilder()).setPrettyPrinting().create();
     OutputStreamWriter fileOutputStreamWriter = new OutputStreamWriter(Files.newOutputStream(Paths.get("LemonClient/Main/Bind.json", new String[0]), new java.nio.file.OpenOption[0]), StandardCharsets.UTF_8);
     JsonObject moduleObject = new JsonObject();
     JsonObject bindObject = new JsonObject();

     for (Module module : ModuleManager.getModules())
     {
       bindObject.add(module.getName(), (JsonElement)new JsonPrimitive(Integer.valueOf(module.getBind())));
     }
     moduleObject.add("Modules", (JsonElement)bindObject);
     String jsonString = gson.toJson((new JsonParser()).parse(moduleObject.toString()));
     fileOutputStreamWriter.write(jsonString);
     fileOutputStreamWriter.close();
   }

   private static void saveDrawnModules() throws IOException {
     registerFiles("Main/", "Drawn");

     Gson gson = (new GsonBuilder()).setPrettyPrinting().create();
     OutputStreamWriter fileOutputStreamWriter = new OutputStreamWriter(Files.newOutputStream(Paths.get("LemonClient/Main/Drawn.json", new String[0]), new java.nio.file.OpenOption[0]), StandardCharsets.UTF_8);
     JsonObject moduleObject = new JsonObject();
     JsonObject drawnObject = new JsonObject();

     for (Module module : ModuleManager.getModules())
     {
       drawnObject.add(module.getName(), (JsonElement)new JsonPrimitive(Boolean.valueOf(module.isDrawn())));
     }
     moduleObject.add("Modules", (JsonElement)drawnObject);
     String jsonString = gson.toJson((new JsonParser()).parse(moduleObject.toString()));
     fileOutputStreamWriter.write(jsonString);
     fileOutputStreamWriter.close();
   }

   private static void saveToggleMessagesModules() throws IOException {
     registerFiles("Main/", "ToggleMessages");

     Gson gson = (new GsonBuilder()).setPrettyPrinting().create();
     OutputStreamWriter fileOutputStreamWriter = new OutputStreamWriter(Files.newOutputStream(Paths.get("LemonClient/Main/ToggleMessages.json", new String[0]), new java.nio.file.OpenOption[0]), StandardCharsets.UTF_8);
     JsonObject moduleObject = new JsonObject();
     JsonObject toggleMessagesObject = new JsonObject();

     for (Module module : ModuleManager.getModules())
     {
       toggleMessagesObject.add(module.getName(), (JsonElement)new JsonPrimitive(Boolean.valueOf(module.isToggleMsg())));
     }
     moduleObject.add("Modules", (JsonElement)toggleMessagesObject);
     String jsonString = gson.toJson((new JsonParser()).parse(moduleObject.toString()));
     fileOutputStreamWriter.write(jsonString);
     fileOutputStreamWriter.close();
   }

   private static void saveCommandPrefix() throws IOException {
     registerFiles("Main/", "CommandPrefix");

     Gson gson = (new GsonBuilder()).setPrettyPrinting().create();
     OutputStreamWriter fileOutputStreamWriter = new OutputStreamWriter(Files.newOutputStream(Paths.get("LemonClient/Main/CommandPrefix.json", new String[0]), new java.nio.file.OpenOption[0]), StandardCharsets.UTF_8);
     JsonObject prefixObject = new JsonObject();

     prefixObject.add("Prefix", (JsonElement)new JsonPrimitive(CommandManager.getCommandPrefix()));
     String jsonString = gson.toJson((new JsonParser()).parse(prefixObject.toString()));
     fileOutputStreamWriter.write(jsonString);
     fileOutputStreamWriter.close();
   }

   private static void saveCustomFont() throws IOException {
     registerFiles("Misc/", "CustomFont");

     Gson gson = (new GsonBuilder()).setPrettyPrinting().create();
     OutputStreamWriter fileOutputStreamWriter = new OutputStreamWriter(Files.newOutputStream(Paths.get("LemonClient/Misc/CustomFont.json", new String[0]), new java.nio.file.OpenOption[0]), StandardCharsets.UTF_8);
     JsonObject fontObject = new JsonObject();

     fontObject.add("Font Name", (JsonElement)new JsonPrimitive(LemonClient.INSTANCE.cFontRenderer.getFontName()));
     fontObject.add("Font Size", (JsonElement)new JsonPrimitive(Integer.valueOf(LemonClient.INSTANCE.cFontRenderer.getFontSize())));
     fontObject.add("Anti Alias", (JsonElement)new JsonPrimitive(Boolean.valueOf(LemonClient.INSTANCE.cFontRenderer.getAntiAlias())));
     fontObject.add("Fractional Metrics", (JsonElement)new JsonPrimitive(Boolean.valueOf(LemonClient.INSTANCE.cFontRenderer.getFractionalMetrics())));
     String jsonString = gson.toJson((new JsonParser()).parse(fontObject.toString()));
     fileOutputStreamWriter.write(jsonString);
     fileOutputStreamWriter.close();
   }

   private static void saveFriendsList() throws IOException {
     registerFiles("Misc/", "Friends");

     Gson gson = (new GsonBuilder()).setPrettyPrinting().create();
     OutputStreamWriter fileOutputStreamWriter = new OutputStreamWriter(Files.newOutputStream(Paths.get("LemonClient/Misc/Friends.json", new String[0]), new java.nio.file.OpenOption[0]), StandardCharsets.UTF_8);
     JsonObject mainObject = new JsonObject();
     JsonArray friendArray = new JsonArray();

     for (Friend friend : SocialManager.getFriends()) {
       friendArray.add(new JsonPrimitive(friend.getName()));
     }
     mainObject.add("Friends", (JsonElement)friendArray);
     String jsonString = gson.toJson((new JsonParser()).parse(mainObject.toString()));
     fileOutputStreamWriter.write(jsonString);
     fileOutputStreamWriter.close();
   }

   private static void saveEnemiesList() throws IOException {
     registerFiles("Misc/", "Enemies");

     Gson gson = (new GsonBuilder()).setPrettyPrinting().create();
     OutputStreamWriter fileOutputStreamWriter = new OutputStreamWriter(Files.newOutputStream(Paths.get("LemonClient/Misc/Enemies.json", new String[0]), new java.nio.file.OpenOption[0]), StandardCharsets.UTF_8);
     JsonObject mainObject = new JsonObject();
     JsonArray enemyArray = new JsonArray();

     for (Enemy enemy : SocialManager.getEnemies()) {
       enemyArray.add(new JsonPrimitive(enemy.getName()));
     }
     mainObject.add("Enemies", (JsonElement)enemyArray);
     String jsonString = gson.toJson((new JsonParser()).parse(mainObject.toString()));
     fileOutputStreamWriter.write(jsonString);
     fileOutputStreamWriter.close();
   }

   private static void saveIgnoresList() throws IOException {
     registerFiles("Misc/", "Ignores");

     Gson gson = (new GsonBuilder()).setPrettyPrinting().create();
     OutputStreamWriter fileOutputStreamWriter = new OutputStreamWriter(Files.newOutputStream(Paths.get("LemonClient/Misc/Ignores.json", new String[0]), new java.nio.file.OpenOption[0]), StandardCharsets.UTF_8);
     JsonObject mainObject = new JsonObject();
     JsonArray ignoreArray = new JsonArray();

     for (Ignore ignore : SocialManager.getIgnores()) {
       ignoreArray.add(new JsonPrimitive(ignore.getName()));
     }
     mainObject.add("Ignores", (JsonElement)ignoreArray);
     String jsonString = gson.toJson((new JsonParser()).parse(mainObject.toString()));
     fileOutputStreamWriter.write(jsonString);
     fileOutputStreamWriter.close();
   }

   private static void saveClickGUIPositions() throws IOException {
     registerFiles("Main/", "ClickGUI");
     LemonClientGUI.gui.saveConfig((IConfigList)new GuiConfig("LemonClient/Main/"));
   }
 }
