package com.davidblackcn.lorianarchorbit.client.connected;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.server.Bootstrap;
import net.minecraft.SharedConstants;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;
import org.joml.Vector3f;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class ConnectedTextureModelFixerTest {
    @Test
    public void classifiesStandardVanillaConnectedBlocks() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        assertEquals(ConnectionFixKind.WALL,
                ConnectedTextureModelFixer.kind(Blocks.COBBLESTONE_WALL.defaultBlockState()));
        assertEquals(ConnectionFixKind.DOOR,
                ConnectedTextureModelFixer.kind(Blocks.OAK_DOOR.defaultBlockState()));
        assertEquals(ConnectionFixKind.PISTON,
                ConnectedTextureModelFixer.kind(Blocks.PISTON.defaultBlockState()
                        .setValue(PistonBaseBlock.EXTENDED, true)));
        assertEquals(ConnectionFixKind.PISTON,
                ConnectedTextureModelFixer.kind(Blocks.PISTON_HEAD.defaultBlockState()
                        .setValue(PistonHeadBlock.SHORT, false)));
        assertEquals(ConnectionFixKind.NETHER_PORTAL,
                ConnectedTextureModelFixer.kind(Blocks.NETHER_PORTAL.defaultBlockState()));
        assertNull(ConnectedTextureModelFixer.kind(Blocks.PISTON_HEAD.defaultBlockState()
                .setValue(PistonHeadBlock.SHORT, true)));
        assertNull(ConnectedTextureModelFixer.kind(Blocks.STONE.defaultBlockState()));
    }

    @Test
    public void bedSeamsMatchTheStrawBaseAndRaisedMattressInEveryOrientation() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        for (Direction edge : Direction.Plane.HORIZONTAL) {
            var straw = ConnectedTextureModelFixer.bedEdgeBounds(Blocks.STRAW_BED.defaultBlockState(), edge);
            var regular = ConnectedTextureModelFixer.bedEdgeBounds(Blocks.BED.red().defaultBlockState(), edge);
            assertEquals(0F, straw.minY());
            assertEquals(4 / 16F, straw.maxY());
            assertEquals(3 / 16F, regular.minY());
            assertEquals(9 / 16F, regular.maxY());
            assertEquals(edge, straw.direction());
            assertEquals(edge == Direction.EAST ? 1F : 0F, straw.minX());
            assertEquals(edge == Direction.WEST ? 0F : 1F, straw.maxX());
            assertEquals(edge == Direction.SOUTH ? 1F : 0F, straw.minZ());
            assertEquals(edge == Direction.NORTH ? 0F : 1F, straw.maxZ());
        }
    }

    @Test
    public void strawHeadCoverageDependsOnPixelsInsideTheSeamUv() {
        var id = Identifier.fromNamespaceAndPath("minecraft", "block/straw_bed");
        var image = new NativeImage(64, 64, true);
        image.setPixel(7, 21, 0xFFFFFFFF);
        try (var contents = new SpriteContents(id, new FrameSize(64, 64), image)) {
            var sprite = new TextureAtlasSprite(id, contents, 256, 128, 64, 32, 0) {};
            var material = new BakedQuad.MaterialInfo(sprite, null, null, null, null, -1, null, 0);
            var position = new Vector3f();
            float u0 = sprite.getU(8 / 64F), u1 = sprite.getU(24 / 64F);
            float v0 = sprite.getV(21 / 64F), v1 = sprite.getV(25 / 64F);
            var seam = new BakedQuad(position, position, position, position,
                    UVPair.pack(u1, v1), UVPair.pack(u1, v0), UVPair.pack(u0, v0), UVPair.pack(u0, v1),
                    Direction.NORTH, material);
            assertFalse(ConnectedTextureModelFixer.hasVisibleTexel(seam));
            image.setPixel(23, 24, 0x80FFFFFF);
            assertTrue(ConnectedTextureModelFixer.hasVisibleTexel(seam));
        }
    }

    @Test
    public void glassPaneFixOnlyKeepsMismatchedVerticalConnectionFaces() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        var straight = Blocks.GLASS_PANE.defaultBlockState()
                .setValue(CrossCollisionBlock.NORTH, true)
                .setValue(CrossCollisionBlock.SOUTH, true);
        var corner = Blocks.GLASS_PANE.defaultBlockState()
                .setValue(CrossCollisionBlock.NORTH, true)
                .setValue(CrossCollisionBlock.EAST, true);

        assertTrue(GlassPaneConnectionFix.shouldRenderSharedFace(straight, corner, Direction.UP));
        assertTrue(GlassPaneConnectionFix.shouldRenderSharedFace(corner, straight, Direction.DOWN));
        assertFalse(GlassPaneConnectionFix.shouldRenderSharedFace(straight, straight, Direction.UP));
        assertFalse(GlassPaneConnectionFix.shouldRenderSharedFace(straight, corner, Direction.NORTH));
        assertFalse(GlassPaneConnectionFix.shouldRenderSharedFace(
                straight, Blocks.IRON_BARS.defaultBlockState(), Direction.UP
        ));
    }

    @Test
    public void doorConnectionCopiesTheOppositeHorizontalEndFace() {
        assertEquals(Direction.DOWN, ConnectedTextureModelFixer.doorSourceDirection(Direction.UP));
        assertEquals(Direction.UP, ConnectedTextureModelFixer.doorSourceDirection(Direction.DOWN));
        assertThrows(IllegalArgumentException.class,
                () -> ConnectedTextureModelFixer.doorSourceDirection(Direction.NORTH));
    }

    @Test
    public void pistonConnectionUsesExactBaseAndHeadContactFacesForEveryDirection() {
        for (Direction facing : Direction.values()) {
            var base = ConnectedTextureModelFixer.pistonBaseConnectionBounds(facing);
            var head = ConnectedTextureModelFixer.pistonHeadConnectionBounds(facing);
            assertEquals(facing, base.direction());
            assertEquals(facing.getOpposite(), head.direction());
            assertTrue(switch (facing.getAxis()) {
                case X -> base.minX() == base.maxX() && head.minX() == head.maxX();
                case Y -> base.minY() == base.maxY() && head.minY() == head.maxY();
                case Z -> base.minZ() == base.maxZ() && head.minZ() == head.maxZ();
            });
            assertTrue(ConnectedTextureModelFixer.pistonSideDirection(facing).getAxis() != facing.getAxis());
        }
    }

    @Test
    public void pistonHeadUsesTheMiddleQuarterOfTheOppositeFaceUv() {
        assertEquals(6.0F, UVPair.unpackU(ConnectedTextureModelFixer.centerCropUv(
                UVPair.pack(0, 0), 8, 8
        )));
        assertEquals(6.0F, UVPair.unpackV(ConnectedTextureModelFixer.centerCropUv(
                UVPair.pack(0, 0), 8, 8
        )));
        assertEquals(10.0F, UVPair.unpackU(ConnectedTextureModelFixer.centerCropUv(
                UVPair.pack(16, 16), 8, 8
        )));
        assertEquals(10.0F, UVPair.unpackV(ConnectedTextureModelFixer.centerCropUv(
                UVPair.pack(16, 16), 8, 8
        )));
    }

    @Test
    public void netherPortalEdgesUseExactFourTexelCropsForBothAxes() {
        var xFaces = ConnectedTextureModelFixer.netherPortalConnectionFaces(Direction.Axis.X);
        var zFaces = ConnectedTextureModelFixer.netherPortalConnectionFaces(Direction.Axis.Z);

        assertEquals(4, xFaces.size());
        assertEquals(4, zFaces.size());
        assertTrue(xFaces.stream().allMatch(face -> face.uScale() == 1 || face.uScale() == 0.25F));
        assertTrue(xFaces.stream().allMatch(face -> face.vScale() == 1 || face.vScale() == 0.25F));
        assertTrue(zFaces.stream().allMatch(face -> face.uScale() == 0.25F));
        assertTrue(zFaces.stream().allMatch(face -> face.vScale() == 1));
        assertEquals(6.0F, UVPair.unpackU(ConnectedTextureModelFixer.centerCropUv(
                UVPair.pack(0, 0), 8, 8, 0.25F, 1
        )));
        assertEquals(0.0F, UVPair.unpackV(ConnectedTextureModelFixer.centerCropUv(
                UVPair.pack(0, 0), 8, 8, 0.25F, 1
        )));
    }
}
