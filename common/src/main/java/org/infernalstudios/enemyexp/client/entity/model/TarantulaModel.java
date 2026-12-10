package org.infernalstudios.enemyexp.client.entity.model;

import org.infernalstudios.enemyexp.EEMod;
import org.infernalstudios.enemyexp.content.entity.TarantulaEntity;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

public class TarantulaModel extends DefaultedEntityGeoModel<TarantulaEntity> {
    public TarantulaModel() {
        super(EEMod.location("tarantula"), true);
    }
}
