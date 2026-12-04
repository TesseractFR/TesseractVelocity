package onl.tesseract.tesseractVelocity.domain.admin;

import onl.tesseract.tesseractVelocity.domain.player.PlayerId;

public sealed interface BanTarget permits BanTarget.Player, BanTarget.Ip {

    record Player(PlayerId playerId) implements BanTarget {
        @Override
        public String toString() {
            return playerId.toString();
        }
    }

    record Ip(String address) implements BanTarget {
        @Override
        public String toString() {
            return address;
        }
    }
}
