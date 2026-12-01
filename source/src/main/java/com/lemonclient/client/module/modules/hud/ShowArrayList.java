package com.lemonclient.client.module.modules.hud;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.ColorSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.util.chat.AnimationUtil;
 import com.lemonclient.api.util.font.FontUtil;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.ModuleManager;
 import com.lemonclient.client.module.modules.gui.ColorMain;
 import com.mojang.realmsclient.gui.ChatFormatting;
 import java.util.Comparator;
 import com.lemonclient.api.util.render.GSColor;

 @Declaration(name = "ShowArrayList", category = Category.HUD, drawn = false)
 public final class ShowArrayList extends Module {
   IntegerSetting width = registerInteger("X", 0, 0, 1920); private int count;
   IntegerSetting height = registerInteger("Y", 0, 0, 1080);
   BooleanSetting sortUp = registerBoolean("Sort Up", false);
   BooleanSetting sortRight = registerBoolean("Sort Right", false);
   DoubleSetting animationSpeed = registerDouble("Animation Speed", 3.5D, 0.0D, 5.0D);

   ColorSetting color = registerColor("Color", new GSColor(210, 100, 165)); public static ShowArrayList INSTANCE;

   public ShowArrayList() {
     INSTANCE = this;
   }
   private static String getArrayList(Module module) {
     return module.getName() + ChatFormatting.GRAY + module.getHudInfo();
   }

   public void onRender() {
     if (!isEnabled() || mc.field_71441_e == null || mc.field_71439_g == null)
       return;  this.count = 0;
     ModuleManager.getModules().stream().filter(ShowArrayList::render).sorted(Comparator.comparing(ShowArrayList::getWidth)).forEach(ShowArrayList::drawRect);
   }

   private static boolean render(Module it) {
     return it.isDrawn();
   }

   private static Integer getWidth(Module it) {
     return Integer.valueOf(FontUtil.getStringWidth(((Boolean)((ColorMain)ModuleManager.getModule(ColorMain.class)).customFont.getValue()).booleanValue(), getArrayList(it)) * -1);
   }

   private static void drawRect(Module module) {
     boolean customFont = ((Boolean)((ColorMain)ModuleManager.getModule(ColorMain.class)).customFont.getValue()).booleanValue();
     if (module.isDrawn()) {
       String modText = getArrayList(module);
       float modWidth = FontUtil.getStringWidth(customFont, modText);
       float remainingAnimation = module.remainingAnimation;
       float smoothSpeed = (float)(0.009999999776482582D + ((Double)INSTANCE.animationSpeed.getValue()).doubleValue() / 30.0D);
       float minSpeed = 0.1F;
       if (module.isEnabled()) {
         if (module.remainingAnimation < modWidth) {
           float end = modWidth + 1.0F;
           module.remainingAnimation = AnimationUtil.moveTowards(remainingAnimation, end, smoothSpeed, minSpeed, false);
         } else if (module.remainingAnimation > modWidth) {
           float end2 = modWidth - 1.0F;
           module.remainingAnimation = AnimationUtil.moveTowards(remainingAnimation, end2, smoothSpeed, minSpeed, false);
         }

       }
       else if (module.remainingAnimation > 0.0F) {
         float end3 = -modWidth;
         module.remainingAnimation = AnimationUtil.moveTowards(remainingAnimation, end3, smoothSpeed, minSpeed, false);
       } else {
         return;
       }  if (((Boolean)INSTANCE.sortRight.getValue()).booleanValue()) { FontUtil.drawStringWithShadow(customFont, modText, (int)(((Integer)INSTANCE.width.getValue()).intValue() - module.remainingAnimation), ((Integer)INSTANCE.height.getValue()).intValue() + 10 * INSTANCE.count * (((Boolean)INSTANCE.sortUp.getValue()).booleanValue() ? 1 : -1), INSTANCE.color.getValue()); }
       else { FontUtil.drawStringWithShadow(customFont, modText, (int)((((Integer)INSTANCE.width.getValue()).intValue() - 2) - modWidth + module.remainingAnimation), ((Integer)INSTANCE.height.getValue()).intValue() + 10 * INSTANCE.count * (((Boolean)INSTANCE.sortUp.getValue()).booleanValue() ? 1 : -1), INSTANCE.color.getValue()); }
        INSTANCE.count++;
     }
   }
 }
