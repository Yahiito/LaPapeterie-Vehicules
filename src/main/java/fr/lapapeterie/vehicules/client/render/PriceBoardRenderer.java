package fr.lapapeterie.vehicules.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.lapapeterie.vehicules.block.FacingEntityBlock;
import fr.lapapeterie.vehicules.block.PriceBoardBlockEntity;
import fr.lapapeterie.vehicules.station.StationPrices;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

import java.util.List;

/**
 * Totem de prix (2 × 5 blocs) : mât orange, panneau gris, enseigne avec le nom de la station
 * et une ligne lumineuse par carburant, mise à jour en direct quand le gérant change ses prix.
 */
public class PriceBoardRenderer implements BlockEntityRenderer<PriceBoardBlockEntity> {
    private static final int ORANGE = 0xFFF29100;
    private static final int GREY = 0xFF5E5650;
    private static final int DARK = 0xFF46403A;
    private static final int LED_BG = 0xFF0B0B0B;
    private static final int LED = 0xFF4A3D;

    private final Font font;

    public PriceBoardRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(PriceBoardBlockEntity totem, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Direction facing = totem.getBlockState().getValue(FacingEntityBlock.FACING);
        int panelLight = totem.getLevel() == null ? light
                : LevelRenderer.getLightColor(totem.getLevel(), totem.getBlockPos().above(3));
        pose.pushPose();
        RenderUtil.faceFront(pose, facing);

        // Mât : bas gris, haut orange
        RenderUtil.box(pose, buffers, -0.45F, 0F, -0.12F, -0.12F, 1.3F, 0.12F, 0xFF5A524B, light);
        RenderUtil.box(pose, buffers, -0.45F, 1.3F, -0.12F, -0.12F, 4.95F, 0.12F, ORANGE, panelLight);
        // Panneau
        RenderUtil.box(pose, buffers, -0.12F, 1.55F, -0.09F, 1.45F, 4.95F, 0.09F, GREY, panelLight);

        float z = 0.092F;
        // Enseigne
        RenderUtil.rect(pose, buffers, -0.06F, 3.96F, 1.39F, 4.89F, z, DARK, panelLight);
        String name = totem.getStationName().toUpperCase();
        float nameSize = fit(name, 1.3F, 0.24F);
        RenderUtil.text(pose, buffers, font, name, 0.665F, 4.43F + nameSize / 2, z + 0.002F, nameSize, 0xFFFFFF, 1, RenderUtil.FULL_BRIGHT);
        // Bandeau
        RenderUtil.rect(pose, buffers, -0.06F, 3.58F, 1.39F, 3.9F, z, ORANGE, panelLight);
        RenderUtil.text(pose, buffers, font, "CARBURANTS", 0.665F, 3.82F, z + 0.002F, 0.15F, 0xFFFFFF, 1, RenderUtil.FULL_BRIGHT);

        // Lignes de prix
        List<StationPrices.Display> display = totem.getDisplay();
        int rows = Math.max(5, display.size());
        float rowHeight = (3.5F - 1.62F) / rows;
        float top = 3.5F;
        for (StationPrices.Display d : display) {
            RenderUtil.rect(pose, buffers, -0.05F, top - rowHeight + 0.04F, 0.74F, top - 0.02F, z, LED_BG, panelLight);
            float ledSize = rowHeight * 0.62F;
            RenderUtil.text(pose, buffers, font, ledPrice(d.price()), 0.345F, top - (rowHeight - ledSize) / 2 - 0.01F,
                    z + 0.002F, ledSize, LED, 1, RenderUtil.FULL_BRIGHT);
            String label = d.name().toUpperCase();
            float labelSize = fit(label, 0.6F, rowHeight * 0.4F);
            RenderUtil.text(pose, buffers, font, label, 0.79F, top - (rowHeight - labelSize) / 2 - 0.01F,
                    z + 0.002F, labelSize, 0xFFFFFF, 0, RenderUtil.FULL_BRIGHT);
            top -= rowHeight;
        }
        pose.popPose();
    }

    /** Taille de texte (en blocs) pour que le texte tienne dans la largeur donnée. */
    private float fit(String text, float maxWidth, float maxSize) {
        float width = font.width(text) / 9.0F;
        return width <= 0 ? maxSize : Math.min(maxSize, maxWidth / width);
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
