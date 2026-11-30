package onl.tesseract.tesseractVelocity.domain.admin;

import java.util.UUID;

public sealed interface BanTarget permits BanTarget.Player, BanTarget.Ip {

    record Player(UUID playerUUID) implements BanTarget {
        @Override
        public String toString() {
            return playerUUID.toString();
        }
    }

    record Ip(String address) implements BanTarget {
        @Override
        public String toString() {
            return address;
        }
    }
}
