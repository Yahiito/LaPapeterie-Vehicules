package fr.lapapeterie.vehicules.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.lapapeterie.economie.money.MoneyFormat;
import fr.lapapeterie.vehicules.block.FacingEntityBlock;
import fr.lapapeterie.vehicules.block.PompeBlockEntity;
import fr.lapapeterie.vehicules.station.StationPrices;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;

import java.util.List;
import java.util.Locale;

/**
 * Écran de la pompe : prix au litre, montant et litres qui défilent pendant le plein,
 * et la liste des prix de la station en dessous.
 */
public class PompeRenderer implements BlockEntityRenderer<PompeBlockEntity> {
    private static final int SCREEN = 0xFF0A0C0D;
    private static final int FRAME = 0xFF2B2F33;
    private static final int LED = 0xFFB52E;
    private static final int LED_DIM = 0x8A6A2A;

    private final Font font;

    public PompeRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(PompeBlockEntity pump, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Direction facing = pump.getBlockState().getValue(FacingEntityBlock.FACING);
        pose.pushPose();
        RenderUtil.faceFront(pose, facing);
        float z = 0.252F;
        int bright = RenderUtil.FULL_BRIGHT;

        // Cadre et écran principal
        RenderUtil.rect(pose, buffers, -0.35F, 1.27F, 0.35F, 1.82F, z, FRAME, light);
        RenderUtil.rect(pose, buffers, -0.32F, 1.30F, 0.32F, 1.79F, z + 0.001F, SCREEN, light);

        List<StationPrices.Display> display = pump.getDisplay();
        float tz = z + 0.003F;
        // Montant et litres (le prix au litre est lisible dans le tableau en dessous)
        int valueColor = pump.isDispensing() ? LED : LED_DIM;
        RenderUtil.text(pose, buffers, font, "MONTANT", -0.29F, 1.765F, tz, 0.045F, 0xA0A0A0, 0, bright);
        RenderUtil.text(pose, buffers, font, MoneyFormat.format(pump.getDispAmount()), 0.29F, 1.71F, tz, 0.1F, valueColor, 2, bright);
        RenderUtil.text(pose, buffers, font, pump.getDispUnit().equals("kWh") ? "KWH" : "LITRES", -0.29F, 1.575F, tz, 0.045F, 0xA0A0A0, 0, bright);
        RenderUtil.text(pose, buffers, font, String.format(Locale.FRANCE, "%.2f", pump.getDispUnits()), 0.29F, 1.52F, tz, 0.1F, valueColor, 2, bright);
        if (pump.isDispensing() && (pump.getLevel() == null || pump.getLevel().getGameTime() / 10 % 2 == 0)) {
            RenderUtil.rect(pose, buffers, -0.29F, 1.33F, -0.25F, 1.37F, tz, 0xFF2FBF5A, bright);
        }

        // Tableau des prix de la station (le carburant servi est surligné pendant le plein)
        if (!display.isEmpty()) {
            float top = 1.2F;
            float line = 0.075F;
            RenderUtil.rect(pose, buffers, -0.32F, top - display.size() * line - 0.03F, 0.32F, top + 0.02F, z, 0xFF14181C, light);
            if (!pump.getStationName().isEmpty()) {
                RenderUtil.text(pose, buffers, font, fit(pump.getStationName().toUpperCase(Locale.ROOT), 0.6F, 0.05F), 0F, 1.88F, tz, 0.05F, 0xFFFFFF, 1, bright);
            }
            for (StationPrices.Display d : display) {
                if (pump.isDispensing() && d.name().equals(pump.getDispProduct())) {
                    RenderUtil.rect(pose, buffers, -0.31F, top - line + 0.012F, 0.31F, top + 0.012F, z + 0.002F, 0xFF1E5E2E, bright);
                }
                RenderUtil.text(pose, buffers, font, fit(d.name(), 0.38F, 0.055F), -0.29F, top, tz, 0.055F, 0xE0E0E0, 0, bright);
                RenderUtil.text(pose, buffers, font, PriceBoardRenderer.ledPrice(d.price()), 0.29F, top, tz, 0.055F, LED, 2, bright);
                top -= line;
            }
        }
        renderNozzles(pose, buffers, pump, z, light);
        pose.popPose();
    }

    /** Pistolets de couleur, un par carburant, qui recouvrent la partie basse de la façade. */
    private void renderNozzles(PoseStack pose, MultiBufferSource buffers, PompeBlockEntity pump, float z, int light) {
        String[][] nozzles = {{"E85", "FF1F6FD0"}, {"E10", "FF2E9E3F"}, {"98", "FF176B2A"}, {"B7", "FFE8B21E"}, {"ÉLEC", "FF19A7C9"}};
        float bottom = 0.22F;
        float top = 0.86F;
        RenderUtil.rect(pose, buffers, -0.34F, bottom, 0.34F, top, z + 0.002F, 0xFFE9E4DA, light);
        float width = 0.68F / nozzles.length;
        for (int i = 0; i < nozzles.length; i++) {
            float x1 = -0.34F + i * width + 0.012F;
            float x2 = x1 + width - 0.024F;
            int color = (int) Long.parseLong(nozzles[i][1], 16);
            boolean active = pump.isDispensing() && matches(pump.getDispProduct(), nozzles[i][0]);
            // Support du pistolet
            RenderUtil.rect(pose, buffers, x1, top - 0.2F, x2, top - 0.02F, z + 0.004F, color, light);
            RenderUtil.text(pose, buffers, font, nozzles[i][0], (x1 + x2) / 2, top - 0.06F, z + 0.006F, 0.05F, 0xFFFFFF, 1, RenderUtil.FULL_BRIGHT);
            // Pistolet (absent pendant qu'il sert)
            if (!active) {
                float cx = (x1 + x2) / 2;
                RenderUtil.box(pose, buffers, cx - 0.03F, top - 0.38F, z + 0.004F, cx + 0.03F, top - 0.2F, z + 0.05F, RenderUtil.shade(color, 0.75F), light);
                RenderUtil.box(pose, buffers, cx - 0.012F, bottom + 0.02F, z + 0.01F, cx + 0.012F, top - 0.38F, z + 0.035F, 0xFF222222, light);
            }
        }
    }

    private static boolean matches(String product, String nozzle) {
        String p = product.toUpperCase(Locale.ROOT);
        return switch (nozzle) {
            case "E85" -> p.contains("E85") || p.contains("THANOL");
            case "E10" -> p.contains("E10") || p.contains("95");
            case "98" -> p.contains("98");
            case "B7" -> p.contains("GAZOLE") || p.contains("B7") || p.contains("DIESEL");
            default -> p.contains("LEC");
        };
    }

    /** Coupe le texte pour qu'il tienne dans la largeur (en blocs) à cette taille. */
    private String fit(String text, float maxWidth, float size) {
        int maxPixels = (int) (maxWidth / size * 9.0F);
        return font.plainSubstrByWidth(text, maxPixels);
    }

    @Override
    public int getViewDistance() {
        return 48;
    }
}
