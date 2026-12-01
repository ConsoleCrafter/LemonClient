package com.lemonclient.client.command.commands;

 import com.lemonclient.api.util.misc.MessageBus;
 import com.lemonclient.client.command.Command;
 import com.lemonclient.client.command.Command.Declaration;
 import java.awt.Desktop;
 import java.io.File;
 import java.io.IOException;

 @Declaration(name = "OpenFolder", syntax = "openfolder", alias = {"openfolder", "open", "folder"})
 public class OpenFolderCommand
   extends Command
 {
   public void onCommand(String command, String[] message, boolean none) {
     try {
       Desktop.getDesktop().open(new File("LemonClient/".replace("/", "")));
       MessageBus.sendCommandMessage("Opened config folder!", true);
     } catch (IOException e) {
       MessageBus.sendCommandMessage("Could not open config folder!", true);
       e.printStackTrace();
     }
   }
 }
