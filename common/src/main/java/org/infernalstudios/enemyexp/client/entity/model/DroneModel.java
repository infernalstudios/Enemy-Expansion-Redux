package org.infernalstudios.enemyexp.client.entity.model;

import net.minecraft.resources.ResourceLocation;
import org.infernalstudios.enemyexp.EEMod;
import org.infernalstudios.enemyexp.content.entity.DroneEntity;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class DroneModel extends DefaultedEntityGeoModel<DroneEntity> {
    public DroneModel() {
        super(EEMod.location("drone"), true);
    }

    @Override
    public ResourceLocation getTextureResource(DroneEntity animatable) {
        return EEMod.location("textures/entity/wasp_drone.png");
    }
}
