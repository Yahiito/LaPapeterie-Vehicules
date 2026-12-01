package fr.lapapeterie.vehicules.compat.minephone;

import com.minephone.client.ClientPhone;
import com.minephone.client.gui.Apps;
import fr.lapapeterie.vehicules.client.fines.FinesClient;

/**
 * Intégration du mod MinePhone : ajoute l'appli « Amendes » au Store du téléphone
 * et envoie les avis de contravention en notification.
 * <p>
 * Cette classe n'est chargée que si MinePhone est installé (voir {@code ClientEvents}).
 */
public final class MinePhoneCompat {
    public static final String APP_ID = "amendes";

    private MinePhoneCompat() {}

    public static void init() {
        Apps.ALL.put(APP_ID, new Apps.Info(APP_ID, "Amendes", "ANTAI",
                "Vos avis de contravention : photo du radar, paiement par carte, désignation du conducteur.",
                "Utilitaires", 3.4F, false, FinesPhoneApp::new));
        FinesClient.phoneNotifier = (title, body) -> ClientPhone.notify(APP_ID, title, body);
    }
}
