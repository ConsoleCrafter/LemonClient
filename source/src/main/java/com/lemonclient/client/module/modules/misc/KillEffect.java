package com.lemonclient.client.module.modules.misc;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.Module.Declaration;
 import java.util.ArrayList;
 import net.minecraft.entity.Entity;
 import net.minecraft.entity.effect.EntityLightningBolt;
 import net.minecraft.entity.player.EntityPlayer;
 import net.minecraft.init.SoundEvents;
 import net.minecraft.world.World;

 @Declaration(name = "KillEffect", category = Category.Misc)
 public class KillEffect extends Module {
   BooleanSetting thunder = registerBoolean("Thunder", true);
   IntegerSetting numbersThunder = registerInteger("Number Thunder", 1, 1, 10);
   BooleanSetting sound = registerBoolean("Sound", true);
   IntegerSetting numberSound = registerInteger("Number Sound", 1, 1, 10);
   ArrayList<EntityPlayer> playersDead = new ArrayList<>();

   protected void onEnable() {
     this.playersDead.clear();
   }

   public void onUpdate() {
     if (mc.field_71441_e == null) {
       this.playersDead.clear();

       return;
     }
     mc.field_71441_e.field_73010_i.forEach(entity -> {
           if (this.playersDead.contains(entity)) {
             if (entity.func_110143_aJ() > 0.0F)
               this.playersDead.remove(entity);
           } else if (entity.func_110143_aJ() == 0.0F) {
             if (((Boolean)this.thunder.getValue()).booleanValue())
               for (int i = 0; i < ((Integer)this.numbersThunder.getValue()).intValue(); i++)
                 mc.field_71441_e.func_72838_d((Entity)new EntityLightningBolt((World)mc.field_71441_e, entity.field_70165_t, entity.field_70163_u, entity.field_70161_v, true));
             if (((Boolean)this.sound.getValue()).booleanValue())
               for (int i = 0; i < ((Integer)this.numberSound.getValue()).intValue(); i++)
                 mc.field_71439_g.func_184185_a(SoundEvents.field_187754_de, 0.5F, 1.0F);
             this.playersDead.add(entity);
           }
         });
   }
 }
