package fr.lapapeterie.vehicules.client;

import fr.lapapeterie.economie.client.PinField;
import fr.lapapeterie.economie.money.MoneyFormat;
import fr.lapapeterie.vehicules.network.ModNetwork;
import fr.lapapeterie.vehicules.network.PumpActionPacket;
import fr.lapapeterie.vehicules.network.PumpStatePacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Écran de la pompe : faire le plein (client) ou régler les prix (gérant). */
public class PumpScreen extends Screen {
    private static final int WIDTH = 300;
    private static final int HEIGHT = 270;

    private PumpStatePacket state;
    private int selected = -1;
    private String quantityText = "";
    private EditBox quantityBox;
    private EditBox pinBox;
    private String pinText = "";
    private final List<EditBox> priceBoxes = new ArrayList<>();
    private int left;
    private int top;

    public PumpScreen(PumpStatePacket state) {
        super(Component.literal("Station-service"));
        this.state = state;
    }

    public BlockPos getPos() {
        return state.pos;
    }

    public boolean isConfig() {
        return state.config;
    }

    public void update(PumpStatePacket newState) {
        this.state = newState;
        if (quantityBox != null) {
            quantityText = quantityBox.getValue();
        }
        if (pinBox != null) {
            pinText = newState.error ? "" : pinBox.getValue();
        }
        rebuildWidgets();
    }

    @Override
    protected void init() {
        left = (width - WIDTH) / 2;
        top = (height - HEIGHT) / 2;
        priceBoxes.clear();
        quantityBox = null;
        pinBox = null;
        addRenderableWidget(Button.builder(Component.literal("✕"), b -> onClose())
                .bounds(left + WIDTH - 18, top + 3, 14, 14).build());
        if (state.config) {
            initConfig();
        } else {
            initCustomer();
        }
    }

    // ------------------------------------------------------------- Client

    private void initCustomer() {
        int y = top + 74;
        for (int i = 0; i < state.products.size(); i++) {
            PumpStatePacket.Product product = state.products.get(i);
            final int index = i;
            String label = (i == selected ? "▶ " : "") + product.name() + " — " + MoneyFormat.format(product.price()) + "/" + product.unit();
            addRenderableWidget(Button.builder(Component.literal(label), b -> {
                selected = index;
                update(state);
            }).bounds(left + 10, y, WIDTH - 20, 18).build());
            y += 20;
        }

        y += 4;
        quantityBox = new EditBox(font, left + 10, y, 120, 18, Component.literal("Quantité"));
        quantityBox.setHint(Component.literal("Quantité (vide = plein)"));
        quantityBox.setMaxLength(8);
        quantityBox.setValue(quantityText);
        addRenderableWidget(quantityBox);
        addRenderableWidget(Button.builder(Component.literal("+5"), b -> addQuantity(5)).bounds(left + 135, y - 1, 34, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+10"), b -> addQuantity(10)).bounds(left + 172, y - 1, 34, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Le plein"), b -> quantityBox.setValue(""))
                .bounds(left + 209, y - 1, WIDTH - 219, 20).build());

        y += 24;
        pinBox = PinField.create(font, left + 10, y + 1, 52, 18, "Code");
        pinBox.setValue(pinText);
        addRenderableWidget(pinBox);
        int payWidth = (WIDTH - 24 - 56) / 2;
        Button card = Button.builder(Component.literal("Payer par carte"), b -> buy(true))
                .bounds(left + 66, y, payWidth, 20).build();
        card.active = state.hasCard && state.hasVehicle;
        addRenderableWidget(card);
        Button cash = Button.builder(Component.literal("Payer en espèces"), b -> buy(false))
                .bounds(left + 70 + payWidth, y, payWidth, 20).build();
        cash.active = state.hasVehicle;
        addRenderableWidget(cash);
    }

    private void addQuantity(double amount) {
        double current = parseQuantity();
        quantityBox.setValue(format(Math.max(0, current) + amount));
    }

    /** Quantité saisie, ou -1 pour « le plein ». */
    private double parseQuantity() {
        String text = quantityBox == null ? quantityText : quantityBox.getValue();
        if (text == null || text.isBlank()) {
            return -1;
        }
        try {
            return Double.parseDouble(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String format(double value) {
        return value == Math.floor(value) ? String.valueOf((long) value) : String.format(Locale.ROOT, "%.2f", value);
    }

    private void buy(boolean byCard) {
        if (selected < 0) {
            return;
        }
        quantityText = quantityBox.getValue();
        String pin = pinBox == null ? "" : pinBox.getValue();
        if (byCard && pin.length() != 4) {
            pinBox.setFocused(true);
            setFocused(pinBox);
            return;
        }
        pinText = pin;
        ModNetwork.sendToServer(PumpActionPacket.buy(state.pos, selected, parseQuantity(), byCard, byCard ? pin : ""));
    }

    // -------------------------------------------------------------- Gérant

    private void initConfig() {
        int y = top + 52;
        for (PumpStatePacket.Product product : state.products) {
            EditBox box = new EditBox(font, left + WIDTH - 90, y, 80, 16, Component.literal(product.name()));
            box.setMaxLength(10);
            box.setValue(MoneyFormat.format(product.price()).replace(" €", "").replace(" ", ""));
            addRenderableWidget(box);
            priceBoxes.add(box);
            y += 22;
        }
        addRenderableWidget(Button.builder(Component.literal("Enregistrer les prix"), b -> {
            long[] prices = new long[priceBoxes.size()];
            for (int i = 0; i < prices.length; i++) {
                prices[i] = MoneyFormat.parse(priceBoxes.get(i).getValue());
            }
            ModNetwork.sendToServer(PumpActionPacket.savePrices(state.pos, prices));
        }).bounds(left + 10, top + HEIGHT - 44, WIDTH - 20, 20).build());
    }

    // -------------------------------------------------------------- Rendu

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.fill(left - 2, top - 2, left + WIDTH + 2, top + HEIGHT + 2, 0xFF1C1F23);
        graphics.fill(left, top, left + WIDTH, top + HEIGHT, 0xFFECEFF2);
        graphics.fill(left, top, left + WIDTH, top + 20, 0xFFC8102E);
        String title = state.config ? "Station-service — Espace gérant" : "Station-service";
        graphics.drawString(font, title, left + 8, top + 6, 0xFFFFFF, false);
        if (!state.ownerName.isEmpty()) {
            String owner = "Gérant : " + state.ownerName;
            graphics.drawString(font, owner, left + WIDTH - 24 - font.width(owner), top + 6, 0xFFD6DC, false);
        }

        if (state.config) {
            graphics.drawString(font, "Prix de vente par unité (en €)", left + 10, top + 28, 0x333333, false);
            graphics.drawString(font, "Chiffre d'affaires : " + MoneyFormat.format(state.turnover), left + 10, top + 38, 0x1F7A3A, false);
            int y = top + 56;
            for (PumpStatePacket.Product product : state.products) {
                graphics.drawString(font, product.name() + " (€/" + product.unit() + ")", left + 10, y, 0x222222, false);
                y += 22;
            }
        } else {
            renderCustomer(graphics);
        }

        if (!state.message.isEmpty()) {
            graphics.drawCenteredString(font, font.plainSubstrByWidth(state.message, WIDTH - 10),
                    left + WIDTH / 2, top + HEIGHT - 16, state.error ? 0xD32F2F : 0x1F7A3A);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderCustomer(GuiGraphics graphics) {
        // Afficheur du véhicule
        graphics.fill(left + 8, top + 24, left + WIDTH - 8, top + 68, 0xFF111416);
        if (!state.hasVehicle) {
            graphics.drawCenteredString(font, "Approchez votre véhicule de la pompe", left + WIDTH / 2, top + 40, 0xF0B429);
            return;
        }
        String plate = state.plate.isEmpty() ? "SANS PLAQUE" : state.plate;
        graphics.drawString(font, font.plainSubstrByWidth(state.vehicleName, WIDTH - 110), left + 12, top + 28, 0xF0B429, false);
        // Plaque façon française (bandes bleues)
        int px = left + WIDTH - 88;
        graphics.fill(px, top + 26, px + 76, top + 38, 0xFFFFFFFF);
        graphics.fill(px, top + 26, px + 7, top + 38, 0xFF1F3E8C);
        graphics.fill(px + 69, top + 26, px + 76, top + 38, 0xFF1F3E8C);
        graphics.drawCenteredString(font, plate, px + 38, top + 28, 0x111111);

        double unit = Math.max(1, state.mbPerUnit);
        double level = state.level / unit;
        double capacity = state.capacity / unit;
        String tank = String.format(Locale.FRANCE, "Réservoir : %.1f / %.1f", level, capacity)
                + (state.fluid.isEmpty() ? " (vide)" : " (" + state.fluid + ")");
        graphics.drawString(font, tank, left + 12, top + 42, 0xFFFFFF, false);
        int barWidth = WIDTH - 24;
        graphics.fill(left + 12, top + 54, left + 12 + barWidth, top + 62, 0xFF333333);
        int filled = capacity <= 0 ? 0 : (int) (barWidth * Math.min(1, level / capacity));
        graphics.fill(left + 12, top + 54, left + 12 + filled, top + 62, 0xFF2FBF5A);

        // Estimation
        int estimateY = top + 74 + state.products.size() * 20 + 4 + 24 + 24;
        if (selected >= 0 && selected < state.products.size()) {
            PumpStatePacket.Product product = state.products.get(selected);
            double quantity = parseQuantity();
            double space = Math.max(0, capacity - level);
            double served = quantity <= 0 ? space : Math.min(quantity, space);
            long estimate = Math.round(served * product.price());
            graphics.drawString(font, String.format(Locale.FRANCE, "Estimation : %.2f %s = %s", served, product.unit(),
                    MoneyFormat.format(estimate)), left + 10, estimateY, 0x222222, false);
        } else {
            graphics.drawString(font, "Choisissez un carburant", left + 10, estimateY, 0x777777, false);
        }
        String wallet = "Liquide : " + MoneyFormat.format(state.cash) + (state.hasCard ? "  |  Carte : OK" : "  |  Pas de carte");
        graphics.drawString(font, wallet, left + 10, estimateY + 11, 0x555555, false);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
