package net.tobin.moosecraft.entity.client;

import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.util.Identifier;
import net.tobin.moosecraft.Moosecraft;

public class ModEntityModelLayers {
    public static final EntityModelLayer MOOSE =
            new EntityModelLayer(Identifier.of(Moosecraft.MOD_ID, "moose"), "main");
}
