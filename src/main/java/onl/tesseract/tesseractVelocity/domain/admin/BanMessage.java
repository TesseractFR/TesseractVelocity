package onl.tesseract.tesseractVelocity.domain.admin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

public final class BanMessage {
    private BanMessage() {
    }

    public static Component buildBanMessage(Ban ban) {
        return Component.text()
                .append(Component.text("§cVous êtes banni du serveur.\n", NamedTextColor.RED))
                .append(Component.text("§7Raison: ", NamedTextColor.GRAY))
                .append(Component.text(ban.getReason() + "\n", NamedTextColor.WHITE))
                .append(Component.text(ban.getEnd() != null
                        ? "Expire le " + ban.getEnd()
                        : "Ban définitif", NamedTextColor.GRAY))
                .build();
    }
}
