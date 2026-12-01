package com.lemonclient.client.module.modules.render;
 import com.lemonclient.api.event.events.RenderEvent;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.ColorSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.util.font.FontUtil;
 import com.lemonclient.api.util.misc.ColorUtil;
 import com.lemonclient.api.util.player.social.SocialManager;
 import com.lemonclient.api.util.render.GSColor;
 import com.lemonclient.api.util.render.RenderUtil;
 import com.lemonclient.client.manager.managers.TotemPopManager;
 import com.lemonclient.client.module.Module.Declaration;
 import com.lemonclient.client.module.ModuleManager;
 import com.lemonclient.client.module.modules.gui.ColorMain;
 import net.minecraft.client.entity.EntityPlayerSP;
 import net.minecraft.client.renderer.GlStateManager;
 import net.minecraft.client.renderer.RenderHelper;
 import net.minecraft.enchantment.Enchantment;
 import net.minecraft.enchantment.EnchantmentHelper;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.init.Items;
 import net.minecraft.item.ItemStack;
 import net.minecraft.util.ResourceLocation;
 import net.minecraft.util.math.Vec3d;
 import net.minecraft.util.text.TextFormatting;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Category;

 @Declaration(name = "Nametags", category = Category.Render)
 public class Nametags extends Module {
   IntegerSetting range = registerInteger("Range", 100, 10, 260);
   DoubleSetting scale = registerDouble("Scale", 0.005D, 0.001D, 0.01D);
   DoubleSetting maxScale = registerDouble("Max Scale", 0.5D, 0.01D, 2.0D);
   BooleanSetting renderSelf = registerBoolean("Render Self", false);
   BooleanSetting showDurability = registerBoolean("Durability", true);
   BooleanSetting showItems = registerBoolean("Items", true);
   BooleanSetting showEnchantName = registerBoolean("Enchants", true);
   ModeSetting levelColor = registerMode("Level Color", ColorUtil.colors, "Green", () -> (Boolean)this.showEnchantName.getValue());
   BooleanSetting showItemName = registerBoolean("Item Name", false);
   BooleanSetting showGameMode = registerBoolean("Gamemode", false);
   BooleanSetting showHealth = registerBoolean("Health", true);
   BooleanSetting showPing = registerBoolean("Ping", false);
   BooleanSetting showTotem = registerBoolean("Totem Pops", true);
   BooleanSetting showEntityID = registerBoolean("Entity Id", false);
   public BooleanSetting border = registerBoolean("Border", false);
   public BooleanSetting outline = registerBoolean("Outline", false);
   public BooleanSetting customColor = registerBoolean("Custom Color", true, () -> (Boolean)this.outline.getValue());
   public ColorSetting borderColor = registerColor("Border Color", new GSColor(255, 0, 0, 255), () -> Boolean.valueOf((((Boolean)this.outline.getValue()).booleanValue() && ((Boolean)this.customColor.getValue()).booleanValue())));

   public void onWorldRender(RenderEvent event) {
     if (mc.field_71439_g == null || mc.field_71441_e == null) {
       return;
     }

     mc.field_71441_e.field_73010_i.stream().filter(this::shouldRender).forEach(entityPlayer -> {
           Vec3d vec3d = findEntityVec3d(entityPlayer);
           renderNameTags(entityPlayer, vec3d.field_72450_a, vec3d.field_72448_b, vec3d.field_72449_c);
         });
   }

   private boolean shouldRender(EntityPlayer entityPlayer) {
     if (entityPlayer == mc.field_71439_g && !((Boolean)this.renderSelf.getValue()).booleanValue()) {
       Entity player = mc.func_175606_aa();
       EntityPlayerSP entityPlayerSP = (EntityPlayerSP)(player == null ? mc.field_71439_g : player);
       if (entityPlayerSP == mc.field_71439_g) return false;

     }
     if (entityPlayer.func_70005_c_().length() == 0) return false;

     if (entityPlayer.field_70128_L || entityPlayer.func_110143_aJ() <= 0.0F) return false;

     return (entityPlayer.func_70032_d((Entity)mc.field_71439_g) <= ((Integer)this.range.getValue()).intValue());
   }

   private Vec3d findEntityVec3d(EntityPlayer entityPlayer) {
     double posX = balancePosition(entityPlayer.field_70165_t, entityPlayer.field_70142_S);
     double posY = balancePosition(entityPlayer.field_70163_u, entityPlayer.field_70137_T);
     double posZ = balancePosition(entityPlayer.field_70161_v, entityPlayer.field_70136_U);

     return new Vec3d(posX, posY, posZ);
   }

   private double balancePosition(double newPosition, double oldPosition) {
     return oldPosition + (newPosition - oldPosition) * mc.field_71428_T.field_194147_b;
   }

   private void renderNameTags(EntityPlayer entityPlayer, double posX, double posY, double posZ) {
     double adjustedY = posY + (entityPlayer.func_70093_af() ? 1.9D : 2.1D);

     String[] name = new String[1];
     name[0] = buildEntityNameString(entityPlayer);

     RenderUtil.drawNametag(posX, adjustedY, posZ, name, findTextColor(entityPlayer), 2, ((Double)this.scale.getValue()).doubleValue(), ((Double)this.maxScale.getValue()).doubleValue());
     renderItemsAndArmor(entityPlayer, 0, 0);
     GlStateManager.func_179121_F();
   }

   private String buildEntityNameString(EntityPlayer entityPlayer) {
     String name = entityPlayer.func_70005_c_();

     if (((Boolean)this.showEntityID.getValue()).booleanValue()) {
       name = name + " ID: " + entityPlayer.func_145782_y();
     }

     if (((Boolean)this.showGameMode.getValue()).booleanValue()) {
       if (entityPlayer.func_184812_l_()) {
         name = name + " [C]";
       } else if (entityPlayer.func_175149_v()) {
         name = name + " [I]";
       } else {
         name = name + " [S]";
       }
     }

     if (((Boolean)this.showTotem.getValue()).booleanValue()) {
       name = name + " [" + TotemPopManager.INSTANCE.getPlayerPopCount(entityPlayer.func_70005_c_()) + "]";
     }

     if (((Boolean)this.showPing.getValue()).booleanValue()) {
       int value = 0;

       if (mc.func_147114_u() != null && mc.func_147114_u().func_175102_a(entityPlayer.func_110124_au()) != null) {
         value = mc.func_147114_u().func_175102_a(entityPlayer.func_110124_au()).func_178853_c();
       }

       name = name + " " + value + "ms";
     }

     if (((Boolean)this.showHealth.getValue()).booleanValue()) {
       int health = (int)(entityPlayer.func_110143_aJ() + entityPlayer.func_110139_bj());
       TextFormatting textFormatting = findHealthColor(health);

       name = name + " " + textFormatting + health;
     }

     return name;
   }

   private TextFormatting findHealthColor(int health) {
     if (health <= 0)
       return TextFormatting.DARK_RED;
     if (health <= 5)
       return TextFormatting.RED;
     if (health <= 10)
       return TextFormatting.GOLD;
     if (health <= 15)
       return TextFormatting.YELLOW;
     if (health <= 20) {
       return TextFormatting.DARK_GREEN;
     }

     return TextFormatting.GREEN;
   }

   private GSColor findTextColor(EntityPlayer entityPlayer) {
     ColorMain colorMain = (ColorMain)ModuleManager.getModule(ColorMain.class);
     if (SocialManager.isFriend(entityPlayer.func_70005_c_()))
       return colorMain.getFriendGSColor();
     if (SocialManager.isEnemy(entityPlayer.func_70005_c_()))
       return colorMain.getEnemyGSColor();
     if (entityPlayer.func_82150_aj())
       return new GSColor(128, 128, 128);
     if (mc.func_147114_u() != null && mc.func_147114_u().func_175102_a(entityPlayer.func_110124_au()) == null)
       return new GSColor(239, 1, 71);
     if (entityPlayer.func_70093_af()) {
       return new GSColor(255, 153, 0);
     }

     return new GSColor(255, 255, 255);
   }

   private void renderItemsAndArmor(EntityPlayer entityPlayer, int posX, int posY) {
     ItemStack mainHandItem = entityPlayer.func_184614_ca();
     ItemStack offHandItem = entityPlayer.func_184592_cb();

     int armorCount = 3;
     for (int i = 0; i <= 3; i++) {
       ItemStack itemStack = (ItemStack)entityPlayer.field_71071_by.field_70460_b.get(armorCount);

       if (!itemStack.func_190926_b()) {
         posX -= 8;

         int size = EnchantmentHelper.func_82781_a(itemStack).size();

         if (((Boolean)this.showItems.getValue()).booleanValue() && size > posY) {
           posY = size;
         }
       }
       armorCount--;
     }

     if (!mainHandItem.func_190926_b() && (((Boolean)this.showItems.getValue()).booleanValue() || (((Boolean)this.showDurability.getValue()).booleanValue() && offHandItem.func_77984_f()))) {
       posX -= 8;

       int enchantSize = EnchantmentHelper.func_82781_a(offHandItem).size();
       if (((Boolean)this.showItems.getValue()).booleanValue() && enchantSize > posY) {
         posY = enchantSize;
       }
     }

     if (!mainHandItem.func_190926_b()) {

       int enchantSize = EnchantmentHelper.func_82781_a(mainHandItem).size();

       if (((Boolean)this.showItems.getValue()).booleanValue() && enchantSize > posY) {
         posY = enchantSize;
       }

       int armorY = findArmorY(posY);

       if (((Boolean)this.showItems.getValue()).booleanValue() || (((Boolean)this.showDurability.getValue()).booleanValue() && mainHandItem.func_77984_f())) {
         posX -= 8;
       }

       if (((Boolean)this.showItems.getValue()).booleanValue()) {
         renderItem(mainHandItem, posX, armorY, posY);
         armorY -= 32;
       }

       if (((Boolean)this.showDurability.getValue()).booleanValue() && mainHandItem.func_77984_f()) {
         renderItemDurability(mainHandItem, posX, armorY);
       }

       ColorMain colorMain = (ColorMain)ModuleManager.getModule(ColorMain.class);
       armorY -= ((Boolean)colorMain.customFont.getValue()).booleanValue() ? FontUtil.getFontHeight(((Boolean)colorMain.customFont.getValue()).booleanValue()) : mc.field_71466_p.field_78288_b;

       if (((Boolean)this.showItemName.getValue()).booleanValue()) {
         renderItemName(mainHandItem, armorY);
       }

       if (((Boolean)this.showItems.getValue()).booleanValue() || (((Boolean)this.showDurability.getValue()).booleanValue() && mainHandItem.func_77984_f())) {
         posX += 16;
       }
     }

     int armorCount2 = 3;
     for (int j = 0; j <= 3; j++) {
       ItemStack itemStack = (ItemStack)entityPlayer.field_71071_by.field_70460_b.get(armorCount2);

       if (!itemStack.func_190926_b()) {
         int armorY = findArmorY(posY);

         if (((Boolean)this.showItems.getValue()).booleanValue()) {
           renderItem(itemStack, posX, armorY, posY);
           armorY -= 32;
         }

         if (((Boolean)this.showDurability.getValue()).booleanValue() && itemStack.func_77984_f()) {
           renderItemDurability(itemStack, posX, armorY);
         }
         posX += 16;
       }
       armorCount2--;
     }

     if (!offHandItem.func_190926_b()) {
       int armorY = findArmorY(posY);

       if (((Boolean)this.showItems.getValue()).booleanValue()) {
         renderItem(offHandItem, posX, armorY, posY);
         armorY -= 32;
       }

       if (((Boolean)this.showDurability.getValue()).booleanValue() && offHandItem.func_77984_f()) {
         renderItemDurability(offHandItem, posX, armorY);
       }
     }
   }

   private int findArmorY(int posY) {
     int posY2 = ((Boolean)this.showItems.getValue()).booleanValue() ? -26 : -27;
     if (posY > 4) {
       posY2 -= (posY - 4) * 8;
     }

     return posY2;
   }

   private void renderItemName(ItemStack itemStack, int posY) {
     GlStateManager.func_179098_w();
     GlStateManager.func_179094_E();
     GlStateManager.func_179139_a(0.5D, 0.5D, 0.5D);
     ColorMain colorMain = (ColorMain)ModuleManager.getModule(ColorMain.class);
     FontUtil.drawStringWithShadow(((Boolean)colorMain.customFont.getValue()).booleanValue(), itemStack.func_82833_r(), -FontUtil.getStringWidth(((Boolean)colorMain.customFont.getValue()).booleanValue(), itemStack.func_82833_r()) / 2, posY, new GSColor(255, 255, 255));
     GlStateManager.func_179121_F();
     GlStateManager.func_179090_x();
   }

   private void renderItemDurability(ItemStack itemStack, int posX, int posY) {
     float damagePercent = (itemStack.func_77958_k() - itemStack.func_77952_i()) / itemStack.func_77958_k();

     float green = damagePercent;
     if (green > 1.0F) { green = 1.0F; }
     else if (green < 0.0F) { green = 0.0F; }

     float red = 1.0F - green;

     GlStateManager.func_179098_w();
     GlStateManager.func_179094_E();
     GlStateManager.func_179139_a(0.5D, 0.5D, 0.5D);
     ColorMain colorMain = (ColorMain)ModuleManager.getModule(ColorMain.class);
     FontUtil.drawStringWithShadow(((Boolean)colorMain.customFont.getValue()).booleanValue(), (int)(damagePercent * 100.0F) + "%", posX * 2, posY, new GSColor((int)(red * 255.0F), (int)(green * 255.0F), 0));
     GlStateManager.func_179121_F();
     GlStateManager.func_179090_x();
   }

   private void renderItem(ItemStack itemStack, int posX, int posY, int posY2) {
     GlStateManager.func_179098_w();
     GlStateManager.func_179132_a(true);
     GlStateManager.func_179086_m(256);
     GlStateManager.func_179126_j();
     GlStateManager.func_179118_c();

     int posY3 = (posY2 > 4) ? ((posY2 - 4) * 8 / 2) : 0;

     (mc.func_175599_af()).field_77023_b = -150.0F;
     RenderHelper.func_74519_b();
     mc.func_175599_af().func_180450_b(itemStack, posX, posY + posY3);
     mc.func_175599_af().func_175030_a(mc.field_71466_p, itemStack, posX, posY + posY3);
     RenderHelper.func_74518_a();
     (mc.func_175599_af()).field_77023_b = 0.0F;
     RenderUtil.prepare();
     GlStateManager.func_179094_E();
     GlStateManager.func_179139_a(0.5D, 0.5D, 0.5D);
     renderEnchants(itemStack, posX, posY - 24);
     GlStateManager.func_179121_F();
   }

   private void renderEnchants(ItemStack itemStack, int posX, int posY) {
     GlStateManager.func_179098_w();

     for (Enchantment enchantment : EnchantmentHelper.func_82781_a(itemStack).keySet()) {
       if (enchantment == null) {
         continue;
       }

       if (((Boolean)this.showEnchantName.getValue()).booleanValue()) {
         int level = EnchantmentHelper.func_77506_a(enchantment, itemStack);
         ColorMain colorMain = (ColorMain)ModuleManager.getModule(ColorMain.class);
         FontUtil.drawStringWithShadow(((Boolean)colorMain.customFont.getValue()).booleanValue(), findStringForEnchants(enchantment, level), posX * 2, posY, new GSColor(255, 255, 255));
       }
       posY += 8;
     }

     if (itemStack.func_77973_b().equals(Items.field_151153_ao) && itemStack.func_77962_s()) {
       ColorMain colorMain = (ColorMain)ModuleManager.getModule(ColorMain.class);
       FontUtil.drawStringWithShadow(((Boolean)colorMain.customFont.getValue()).booleanValue(), "God", posX * 2, posY + ((!((Boolean)this.showEnchantName.getValue()).booleanValue() && ((Boolean)this.showItems.getValue()).booleanValue()) ? 8 : 0), new GSColor(195, 77, 65));
     }

     GlStateManager.func_179090_x();
   }

   private String findStringForEnchants(Enchantment enchantment, int level) {
     ResourceLocation resourceLocation = (ResourceLocation)Enchantment.field_185264_b.func_177774_c(enchantment);

     String string = (resourceLocation == null) ? enchantment.func_77320_a() : resourceLocation.toString();

     int charCount = (level > 1) ? 12 : 13;

     if (string.length() > charCount) {
       string = string.substring(10, charCount);
     }

     return string.substring(0, 1).toUpperCase() + string.substring(1) + ColorUtil.settingToTextFormatting(this.levelColor) + ((level > 1) ? String.valueOf(level) : "");
   }
 }
