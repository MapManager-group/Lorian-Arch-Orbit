package com.davidblackcn.mixin.client.compat;

import com.davidblackcn.lorianarchorbit.client.connected.ChestConnectionCapModel;
import com.davidblackcn.lorianarchorbit.client.connected.ConnectedTextureRuntime;
import com.davidblackcn.lorianarchorbit.client.connected.ConnectionFixKind;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;

/** OBE bakes closed chests without calling ChestRenderer.submit. */
@Pseudo
@Mixin(targets = "fr.madu59.obe.client.model.BlockEntityStateModel", remap = false)
public abstract class ObeChestModelMixin {
    // OBE 1.3.2 visits the whole model in one pass. Keep both signatures optional
    // so an API change in OBE cannot make a missing method fatal during startup.
    @WrapMethod(
            method = "getBakedQuads(Ljava/util/List;Lnet/minecraft/client/model/geom/ModelPart;"
                    + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;"
                    + "Lnet/minecraft/world/level/block/state/BlockState;)V",
            require = 0, expect = 0
    )
    private void lorianArchOrbit$bakeClosedChestCap(
            List<BakedQuad> quads, ModelPart root, PoseStack poses, TextureAtlasSprite sprite,
            BlockState state, Operation<Void> original
    ) {
        original.call(quads, root, poses, sprite, state);
        TextureAtlasSprite capSprite = lorianArchOrbit$capSprite(sprite, state);
        if (capSprite == null) return;
        ModelPart cap = ChestConnectionCapModel.closedRoot(state.getValue(ChestBlock.TYPE));
        original.call(quads, cap, poses, capSprite, state);
    }

    // Older OBE versions bake each named child separately. Only add its matching face.
    @WrapMethod(
            method = "getBakedQuads(Ljava/util/List;Lnet/minecraft/client/model/geom/ModelPart;"
                    + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/texture/TextureAtlasSprite;"
                    + "Ljava/lang/String;Lnet/minecraft/world/level/block/state/BlockState;)V",
            require = 0, expect = 0
    )
    private void lorianArchOrbit$bakeClosedChestPart(
            List<BakedQuad> quads, ModelPart part, PoseStack poses, TextureAtlasSprite sprite,
            String partName, BlockState state, Operation<Void> original
    ) {
        original.call(quads, part, poses, sprite, partName, state);
        TextureAtlasSprite capSprite = lorianArchOrbit$capSprite(sprite, state);
        if (capSprite == null) return;
        ModelPart cap = ChestConnectionCapModel.closedRoot(state.getValue(ChestBlock.TYPE));
        if (cap.hasChild(partName)) {
            original.call(quads, cap.getChild(partName), poses, capSprite, partName, state);
        }
    }

    @Unique
    private static TextureAtlasSprite lorianArchOrbit$capSprite(TextureAtlasSprite sprite, BlockState state) {
        if (state == null || !(state.getBlock() instanceof ChestBlock)
                || !ConnectedTextureRuntime.enabled(ConnectionFixKind.CHEST)) return null;
        ChestType type = state.getValue(ChestBlock.TYPE);
        if (type == ChestType.SINGLE) return null;
        Identifier opposite = ChestConnectionCapModel.oppositeTexture(sprite.contents().name(), type);
        if (opposite == null) return null;

        // OBE stitches entity textures into the block atlas.
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS).getSprite(opposite);
    }
}
