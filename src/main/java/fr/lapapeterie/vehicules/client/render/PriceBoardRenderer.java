package fr.lapapeterie.vehicules.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import fr.lapapeterie.vehicules.block.FacingEntityBlock;
import fr.lapapeterie.vehicules.block.PriceBoardBlockEntity;
import fr.lapapeterie.vehicules.station.StationPrices;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Totem de prix : un bloc plein de la taille choisie (socle, corps gris, chapeau de couleur),
 * avec sur sa face avant (et sur l'arrière en double face) l'enseigne au nom de la station
 * et une ligne lumineuse par carburant, mise à jour en direct quand le gérant change ses prix.
 */
public class PriceBoardRenderer implements BlockEntityRenderer<PriceBoardBlockEntity> {
    private static final int GREY = 0xFF5E5650;
    private static final int BASE = 0xFF3A3530;
    private static final int DARK = 0xFF46403A;
    private static final int LED_BG = 0xFF0B0B0B;
    private static final int LED = 0xFF4A3D;
    /** Décalage des faces dessinées devant le corps du totem (évite le scintillement). */
    private static final float FACE = 0.502F;

    private final Font font;

    public PriceBoardRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(PriceBoardBlockEntity totem, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Direction facing = totem.getBlockState().getValue(FacingEntityBlock.FACING);
        int w = totem.getWidth();
        int h = totem.getHeight();
        int accent = totem.getAccentColor();
        float left = -0.5F;
        float right = w - 0.5F;
        int frontLight = lightAt(totem, facing, h, light);
        int backLight = lightAt(totem, facing.getOpposite(), h, light);

        pose.pushPose();
        RenderUtil.faceFront(pose, facing);

        // Socle, corps et chapeau
        RenderUtil.box(pose, buffers, left - 0.03F, 0F, -0.53F, right + 0.03F, 0.35F, 0.53F, BASE, frontLight);
        RenderUtil.box(pose, buffers, left, 0.35F, -0.5F, right, h - 0.12F, 0.5F, GREY, frontLight);
        RenderUtil.box(pose, buffers, left - 0.03F, h - 0.12F, -0.53F, right + 0.03F, h, 0.53F, accent, frontLight);

        face(totem, pose, buffers, left, right, h, accent, frontLight);
        float cx = (w - 1) / 2.0F;
        pose.translate(cx, 0, 0);
        pose.mulPose(Axis.YP.rotationDegrees(180));
        pose.translate(-cx, 0, 0);
        if (totem.isDoubleSided()) {
            face(totem, pose, buffers, left, right, h, accent, backLight);
        } else {
            // Dos : simple bandeau de couleur
            RenderUtil.rect(pose, buffers, left + 0.08F, h - 0.6F, right - 0.08F, h - 0.3F, FACE, accent, backLight);
        }
        pose.popPose();
    }

    /** Une face du totem : enseigne, bandeau « CARBURANTS » et lignes de prix. */
    private void face(PriceBoardBlockEntity totem, PoseStack pose, MultiBufferSource buffers, float left, float right,
                      int h, int accent, int light) {
        float margin = 0.07F;
        float x1 = left + margin;
        float x2 = right - margin;
        float width = x2 - x1;
        float cx = (x1 + x2) / 2;
        float z = FACE;

        // Enseigne
        float signTop = h - 0.2F;
        float signHeight = Math.max(0.5F, Math.min(1.0F, h * 0.17F));
        float signBottom = signTop - signHeight;
        RenderUtil.rect(pose, buffers, x1, signBottom, x2, signTop, z, DARK, light);
        String name = totem.getStationName().toUpperCase();
        float nameSize = fit(name, width - 0.08F, signHeight * 0.5F);
        RenderUtil.text(pose, buffers, font, name, cx, (signTop + signBottom) / 2 + nameSize / 2, z + 0.002F, nameSize,
                0xFFFFFF, 1, RenderUtil.FULL_BRIGHT);

        // Bandeau
        float bandHeight = Math.min(0.32F, signHeight * 0.45F);
        float bandTop = signBottom - 0.05F;
        float bandBottom = bandTop - bandHeight;
        RenderUtil.rect(pose, buffers, x1, bandBottom, x2, bandTop, z, accent, light);
        float bandSize = fit("CARBURANTS", width - 0.08F, bandHeight * 0.55F);
        RenderUtil.text(pose, buffers, font, "CARBURANTS", cx, bandTop - (bandHeight - bandSize) / 2 - 0.005F, z + 0.002F,
                bandSize, 0xFFFFFF, 1, RenderUtil.FULL_BRIGHT);

        // Lignes de prix, de haut en bas jusqu'au socle
        List<StationPrices.Display> display = totem.getDisplay();
        if (display.isEmpty()) {
            return;
        }
        float areaTop = bandBottom - 0.06F;
        float areaBottom = 0.45F;
        float rowHeight = Math.min(0.9F, (areaTop - areaBottom) / display.size());
        if (rowHeight < 0.08F) {
            return;
        }
        float ledRight = x1 + width * 0.56F;
        float top = areaTop;
        for (StationPrices.Display d : display) {
            RenderUtil.rect(pose, buffers, x1, top - rowHeight + 0.04F, ledRight, top - 0.02F, z, LED_BG, light);
            String price = ledPrice(d.price());
            float ledSize = fit(price, ledRight - x1 - 0.06F, rowHeight * 0.62F);
            RenderUtil.text(pose, buffers, font, price, (x1 + ledRight) / 2, top - (rowHeight - ledSize) / 2 - 0.01F,
                    z + 0.002F, ledSize, LED, 1, RenderUtil.FULL_BRIGHT);
            String label = d.name().toUpperCase();
            float labelSize = fit(label, x2 - ledRight - 0.06F, rowHeight * 0.4F);
            RenderUtil.text(pose, buffers, font, label, ledRight + 0.04F, top - (rowHeight - labelSize) / 2 - 0.01F,
                    z + 0.002F, labelSize, 0xFFFFFF, 0, RenderUtil.FULL_BRIGHT);
            top -= rowHeight;
        }
    }

    /** Lumière devant une face (le totem lui-même est plein, donc sombre à l'intérieur). */
    private static int lightAt(PriceBoardBlockEntity totem, Direction side, int h, int fallback) {
        Level level = totem.getLevel();
        if (level == null) {
            return fallback;
        }
        BlockPos pos = totem.getBlockPos().relative(side).above(Math.min(h - 1, 2));
        return LevelRenderer.getLightColor(level, pos);
    }

    /** Taille de texte (en blocs) pour que le texte tienne dans la largeur donnée. */
    private float fit(String text, float maxWidth, float maxSize) {
        float width = font.width(text) / 9.0F;
        return width <= 0 ? maxSize : Math.max(0.01F, Math.min(maxSize, maxWidth / width));
    }

    /** « 1.820 » : affichage à 3 décimales comme sur les vrais totems. */
    static String ledPrice(long cents) {
        return (cents / 100) + "." + String.format("%02d", cents % 100) + "0";
    }

    @Override
    public boolean shouldRenderOffScreen(PriceBoardBlockEntity totem) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 96;
    }
}
