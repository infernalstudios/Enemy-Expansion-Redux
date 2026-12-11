package org.infernalstudios.enemyexp.client.entity.model;

import net.minecraft.resources.ResourceLocation;
import org.infernalstudios.enemyexp.EEMod;
import org.infernalstudios.enemyexp.content.entity.WaspEntity;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class WaspModel extends DefaultedEntityGeoModel<WaspEntity> {
    public WaspModel() {
        super(EEMod.location("wasp"), true);
    }

    @Override
    public ResourceLocation getTextureResource(WaspEntity animatable) {
        return EEMod.location("textures/entity/" + animatable.getTexture() + ".png");
    }
}
