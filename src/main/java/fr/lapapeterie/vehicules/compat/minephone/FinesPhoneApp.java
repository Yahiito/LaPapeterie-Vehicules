package fr.lapapeterie.vehicules.compat.minephone;

import com.minephone.client.gui.App;
import fr.lapapeterie.vehicules.client.fines.FinesClient;
import fr.lapapeterie.vehicules.client.fines.FinesView;
import net.minecraft.client.gui.GuiGraphics;

/** Appli « Amendes » pour MinePhone : la même interface que l'écran /amendes, au format téléphone. */
public class FinesPhoneApp extends App {
    private final FinesView view = new FinesView();

    @Override
    public void open(String arg) {
        super.open(arg);
        FinesClient.requestList();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int top = y + TOP;
        view.render(graphics, font, x, top, w, h - TOP, (hx, hy, hw, hh, action) -> os.hit(hx, hy, hw, hh, action));
    }

    @Override
    public boolean scroll(double mouseX, double mouseY, double delta) {
        view.scroll(delta);
        return true;
    }

    @Override
    public boolean key(int keyCode, int scanCode, int modifiers) {
        return view.keyPressed(keyCode) || super.key(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean chr(char c) {
        return view.charTyped(c) || super.chr(c);
    }

    @Override
    public boolean back() {
        return view.back() || super.back();
    }
}
