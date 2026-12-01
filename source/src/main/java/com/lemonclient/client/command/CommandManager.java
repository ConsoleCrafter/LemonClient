package com.lemonclient.client.command;
 import com.lemonclient.api.util.misc.MessageBus;
 import com.lemonclient.client.command.commands.DrawnCommand;
 import com.lemonclient.client.command.commands.EnemyCommand;
 import com.lemonclient.client.command.commands.PrefixCommand;
 import com.lemonclient.client.command.commands.ToggleCommand;
 import java.util.ArrayList;
 import com.lemonclient.client.command.commands.SetCommand;
 import com.lemonclient.client.command.commands.SaveConfigCommand;
 import com.lemonclient.client.command.commands.RefreshGUICommand;
 import com.lemonclient.client.command.commands.OpenFolderCommand;
 import com.lemonclient.client.command.commands.MsgsCommand;
 import com.lemonclient.client.command.commands.ModulesCommand;
 import com.lemonclient.client.command.commands.LoadConfigCommand;
 import com.lemonclient.client.command.commands.LoadCapeCommand;
 import com.lemonclient.client.command.commands.IgnoreCommand;
 import com.lemonclient.client.command.commands.FriendCommand;
 import com.lemonclient.client.command.commands.FontCommand;
 import com.lemonclient.client.command.commands.FixHUDCommand;
 import com.lemonclient.client.command.commands.FixGUICommand;
 import com.lemonclient.client.command.commands.DisableAllCommand;
 import com.lemonclient.client.command.commands.CmdListCommand;
 import com.lemonclient.client.command.commands.BindCommand;
 import com.lemonclient.client.command.commands.BackupConfigCommand;
 import com.lemonclient.client.command.commands.AutoGearCommand;

 public class CommandManager {
   private static String commandPrefix = "-";
   public static final ArrayList<Command> commands = new ArrayList<>();

   public static void init() {
     addCommand((Command)new AutoGearCommand());
     addCommand((Command)new BackupConfigCommand());
     addCommand((Command)new BindCommand());
     addCommand((Command)new CmdListCommand());
     addCommand((Command)new DisableAllCommand());
     addCommand((Command)new DrawnCommand());
     addCommand((Command)new EnemyCommand());
     addCommand((Command)new FixGUICommand());
     addCommand((Command)new FixHUDCommand());
     addCommand((Command)new FontCommand());
     addCommand((Command)new FriendCommand());
     addCommand((Command)new IgnoreCommand());
     addCommand((Command)new LoadCapeCommand());
     addCommand((Command)new LoadConfigCommand());
     addCommand((Command)new ModulesCommand());
     addCommand((Command)new MsgsCommand());
     addCommand((Command)new OpenFolderCommand());
     addCommand((Command)new PrefixCommand());
     addCommand((Command)new RefreshGUICommand());
     addCommand((Command)new SaveConfigCommand());
     addCommand((Command)new SetCommand());
     addCommand((Command)new ToggleCommand());
   }

   public static void addCommand(Command command) {
     commands.add(command);
   }

   public static ArrayList<Command> getCommands() {
     return commands;
   }

   public static String getCommandPrefix() {
     return commandPrefix;
   }

   public static void setCommandPrefix(String prefix) {
     commandPrefix = prefix;
   }
   public static boolean isValidCommand = false;

   public static void callCommand(String input, boolean none) {
     String[] split = input.split(" (?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
     String command1 = split[0];
     String args = input.substring(command1.length()).trim();

     isValidCommand = false;

     commands.forEach(command -> {
           for (String string : command.getAlias()) {
             if (string.equalsIgnoreCase(command1)) {
               isValidCommand = true;
               try {
                 command.onCommand(args, args.split(" (?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)"), none);
               } catch (Exception e) {
                 MessageBus.sendCommandMessage(command.getSyntax(), true);
               }
             }
           }
         });

     if (!isValidCommand)
       MessageBus.sendCommandMessage("Error! Invalid command!", true);
   }
 }
