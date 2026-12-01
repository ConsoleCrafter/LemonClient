package com.lukflug.panelstudio.mc12;
import com.lukflug.panelstudio.container.GUI;
import com.lukflug.panelstudio.hud.HUDGUI;
public abstract class MinecraftHUDGUI
  extends MinecraftGUI
{
  private boolean guiOpened = false;
  public void enterGUI() {
    if (!getGUI().getGUIVisibility().isOn()) getGUI().getGUIVisibility().toggle(); 
    if (!getGUI().getHUDVisibility().isOn()) getGUI().getHUDVisibility().toggle(); 
    super.enterGUI();
  }
  public void exitGUI() {
    if (getGUI().getGUIVisibility().isOn()) getGUI().getGUIVisibility().toggle(); 
    if (getGUI().getHUDVisibility().isOn()) getGUI().getHUDVisibility().toggle(); 
    super.exitGUI();
  }
  public void enterHUDEditor() {
    if (getGUI().getGUIVisibility().isOn()) getGUI().getGUIVisibility().toggle(); 
    if (!getGUI().getHUDVisibility().isOn()) getGUI().getHUDVisibility().toggle(); 
    super.enterGUI();
  }
  public void func_73866_w_() {}
  public void func_146281_b() {}
  protected void renderGUI() {
    if (!this.guiOpened) getGUI().enter(); 
    this.guiOpened = true;
    super.renderGUI();
  }
  public void render() {
    if (!getGUI().getGUIVisibility().isOn() && !getGUI().getHUDVisibility().isOn()) renderGUI();
  }
  public void handleKeyEvent(int scancode) {
    if (scancode != 1 && !getGUI().getGUIVisibility().isOn() && !getGUI().getGUIVisibility().isOn()) getGUI().handleKey(scancode); 
  }
  protected abstract HUDGUI getGUI();
}
