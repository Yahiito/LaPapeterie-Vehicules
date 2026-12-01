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
        String product;
        long unitPrice;
        String unit;
        if (pump.isDispensing() || display.isEmpty()) {
            product = pump.getDispProduct();
            unitPrice = pump.getDispUnitPrice();
            unit = pump.getDispUnit();
        } else {
            // Au repos : les carburants défilent toutes les 2 secondes
            long time = pump.getLevel() == null ? 0 : pump.getLevel().getGameTime();
            StationPrices.Display d = display.get((int) ((time / 40) % display.size()));
            product = d.name();
            unitPrice = d.price();
            unit = d.unit();
        }
        float tz = z + 0.003F;
        if (!product.isEmpty()) {
            RenderUtil.text(pose, buffers, font, fit(product.toUpperCase(Locale.ROOT), 0.36F, 0.07F), -0.29F, 1.765F, tz, 0.07F, 0xFFFFFF, 0, bright);
            RenderUtil.text(pose, buffers, font, MoneyFormat.format(unitPrice) + "/" + unit, 0.29F, 1.765F, tz, 0.07F, LED, 2, bright);
        }
        int valueColor = pump.isDispensing() ? LED : LED_DIM;
        RenderUtil.text(pose, buffers, font, "MONTANT", -0.29F, 1.64F, tz, 0.05F, 0xA0A0A0, 0, bright);
        RenderUtil.text(pose, buffers, font, MoneyFormat.format(pump.getDispAmount()), 0.29F, 1.665F, tz, 0.1F, valueColor, 2, bright);
        RenderUtil.text(pose, buffers, font, pump.getDispUnit().equals("kWh") ? "KWH" : "LITRES", -0.29F, 1.47F, tz, 0.05F, 0xA0A0A0, 0, bright);
        RenderUtil.text(pose, buffers, font, String.format(Locale.FRANCE, "%.2f", pump.getDispUnits()), 0.29F, 1.495F, tz, 0.1F, valueColor, 2, bright);
        if (pump.isDispensing() && (pump.getLevel() == null || pump.getLevel().getGameTime() / 10 % 2 == 0)) {
            RenderUtil.rect(pose, buffers, -0.29F, 1.33F, -0.25F, 1.37F, tz, 0xFF2FBF5A, bright);
        }

        // Tableau des prix de la station
        if (!display.isEmpty()) {
            float top = 1.2F;
            float line = 0.075F;
            RenderUtil.rect(pose, buffers, -0.32F, top - display.size() * line - 0.03F, 0.32F, top + 0.02F, z, 0xFF14181C, light);
            if (!pump.getStationName().isEmpty()) {
                RenderUtil.text(pose, buffers, font, fit(pump.getStationName().toUpperCase(Locale.ROOT), 0.6F, 0.05F), 0F, 1.88F, tz, 0.05F, 0xFFFFFF, 1, bright);
            }
            for (StationPrices.Display d : display) {
                RenderUtil.text(pose, buffers, font, fit(d.name(), 0.38F, 0.055F), -0.29F, top, tz, 0.055F, 0xE0E0E0, 0, bright);
                RenderUtil.text(pose, buffers, font, PriceBoardRenderer.ledPrice(d.price()), 0.29F, top, tz, 0.055F, LED, 2, bright);
                top -= line;
            }
        }
        pose.popPose();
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
