package dev.crystalfps;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.phys.AABB;
import org.joml.Quaternionf;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/**
 * Purely visual prediction. Nothing here adds, removes or moves a real entity,
 * so hit detection and packets are exactly vanilla.
 */
public final class CrystalVisuals {
    private static final long TIMEOUT_MS = 600; // reappear / vanish if the server disagrees
    private static final Map<Integer, Long> hidden = new HashMap<>();
    private static final Map<BlockPos, Long> ghosts = new HashMap<>();
    private static ClientLevel lastLevel;
    private static ModelPart cube, glass, base;
    private static final RenderType TYPE = RenderType.entityCutoutNoCull(
            ResourceLocation.withDefaultNamespace("textures/entity/end_crystal/end_crystal.png"));

    public static void attacked(EndCrystal crystal) {
        checkLevel();
        long now = System.currentTimeMillis();
        hidden.values().removeIf(t -> t < now);
        hidden.put(crystal.getId(), now + TIMEOUT_MS);
    }

    public static boolean isHidden(int entityId) {
        if (hidden.isEmpty()) return false;
        Long until = hidden.get(entityId);
        return until != null && until > System.currentTimeMillis();
    }

    public static void placed(BlockPos support) {
        checkLevel();
        ghosts.put(support.above(), System.currentTimeMillis() + TIMEOUT_MS);
    }

    private static void checkLevel() {
        ClientLevel level = Minecraft.getInstance().level;
        if (level != lastLevel) {
            lastLevel = level;
            hidden.clear();
            ghosts.clear();
        }
    }

    public static void renderGhosts(PoseStack pose, MultiBufferSource.BufferSource buffers,
                                    double camX, double camY, double camZ) {
        if (ghosts.isEmpty()) return;
        checkLevel();
        if (lastLevel == null) return;
        long now = System.currentTimeMillis();
        for (Iterator<Map.Entry<BlockPos, Long>> it = ghosts.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<BlockPos, Long> e = it.next();
            BlockPos p = e.getKey();
            // Drop the preview once the real crystal arrives or it times out.
            if (e.getValue() < now || !lastLevel.getEntitiesOfClass(EndCrystal.class, new AABB(p)).isEmpty()) {
                it.remove();
                continue;
            }
            pose.pushPose();
            pose.translate(p.getX() + 0.5 - camX, p.getY() - camY, p.getZ() + 0.5 - camZ);
            draw(pose, buffers, LevelRenderer.getLightColor(lastLevel, p), 0f, -1.4f, false);
            pose.popPose();
        }
        buffers.endBatch(TYPE);
    }

    public static void draw(PoseStack pose, MultiBufferSource buffers, int light,
                            float spin, float height, boolean showBase) {
        if (cube == null) {
            ModelPart root = Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.END_CRYSTAL);
            cube = root.getChild("cube");
            glass = root.getChild("glass");
            base = root.getChild("base");
        }
        VertexConsumer vc = buffers.getBuffer(TYPE);
        int overlay = OverlayTexture.NO_OVERLAY;
        float sin45 = (float) Math.sin(Math.PI / 4);
        Quaternionf tilt = new Quaternionf().setAngleAxis((float) (Math.PI / 3), sin45, 0f, sin45);
        int layers = (int) Modules.CRYSTAL_LAYERS.get();

        pose.pushPose();
        pose.scale(2f, 2f, 2f);
        pose.translate(0f, -0.5f, 0f);
        if (showBase) base.render(pose, vc, light, overlay);
        pose.mulPose(Axis.YP.rotationDegrees(spin));
        pose.translate(0f, 1.5f + height / 2f, 0f);
        pose.mulPose(tilt);
        if (layers >= 2) glass.render(pose, vc, light, overlay);
        pose.scale(0.875f, 0.875f, 0.875f);
        pose.mulPose(tilt);
        pose.mulPose(Axis.YP.rotationDegrees(spin));
        if (layers >= 3) glass.render(pose, vc, light, overlay);
        pose.scale(0.875f, 0.875f, 0.875f);
        pose.mulPose(tilt);
        pose.mulPose(Axis.YP.rotationDegrees(spin));
        cube.render(pose, vc, light, overlay);
        pose.popPose();
    }

    private CrystalVisuals() {}
}
