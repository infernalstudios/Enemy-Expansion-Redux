package org.infernalstudios.enemyexp.client.entity.model;

import net.minecraft.resources.ResourceLocation;
import org.infernalstudios.enemyexp.EEMod;
import org.infernalstudios.enemyexp.content.entity.ScorpionEntity;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class ScorpionModel extends DefaultedEntityGeoModel<ScorpionEntity> {
    public ScorpionModel() {
        super(EEMod.location("scorpion"), true);
    }

    @Override
    public ResourceLocation getTextureResource(ScorpionEntity animatable) {
        return EEMod.location("textures/entity/scorpion.png");
    }
}
