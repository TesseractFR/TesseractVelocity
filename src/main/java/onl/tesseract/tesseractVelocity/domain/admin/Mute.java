package onl.tesseract.tesseractVelocity.domain.admin;

import onl.tesseract.tesseractVelocity.domain.player.PlayerId;

import java.time.Instant;
import java.util.Objects;

public final class Mute {
    private Integer id;
    private PlayerId playerId;
    private String muteIp;
    private String muteStaff;
    private String muteReason;
    private String muteServer;
    private Instant muteBegin;
    private Instant muteEnd;
    private Boolean muteState = false;
    private Instant muteUnmutedate;
    private String muteUnmutestaff;
    private String muteUnmutereason;

    public Mute() {
    }

    public Mute(Integer id, PlayerId playerId, String muteIp, String muteStaff, String muteReason, String muteServer,
                Instant muteBegin, Instant muteEnd, Boolean muteState, Instant muteUnmutedate,
                String muteUnmutestaff, String muteUnmutereason) {
        this.id = id;
        this.playerId = playerId;
        this.muteIp = muteIp;
        this.muteStaff = muteStaff;
        this.muteReason = muteReason;
        this.muteServer = muteServer;
        this.muteBegin = muteBegin;
        this.muteEnd = muteEnd;
        this.muteState = muteState;
        this.muteUnmutedate = muteUnmutedate;
        this.muteUnmutestaff = muteUnmutestaff;
        this.muteUnmutereason = muteUnmutereason;
    }

    public boolean isActive() {
        Instant now = Instant.now();
        return Boolean.TRUE.equals(muteState) && (muteEnd == null || now.isBefore(muteEnd));
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public PlayerId getPlayerId() { return playerId; }
    public void setPlayerId(PlayerId playerId) { this.playerId = playerId; }
    public String getMuteIp() { return muteIp; }
    public void setMuteIp(String muteIp) { this.muteIp = muteIp; }
    public String getMuteStaff() { return muteStaff; }
    public void setMuteStaff(String muteStaff) { this.muteStaff = muteStaff; }
    public String getMuteReason() { return muteReason; }
    public void setMuteReason(String muteReason) { this.muteReason = muteReason; }
    public String getMuteServer() { return muteServer; }
    public void setMuteServer(String muteServer) { this.muteServer = muteServer; }
    public Instant getMuteBegin() { return muteBegin; }
    public void setMuteBegin(Instant muteBegin) { this.muteBegin = muteBegin; }
    public Instant getMuteEnd() { return muteEnd; }
    public void setMuteEnd(Instant muteEnd) { this.muteEnd = muteEnd; }
    public Boolean getMuteState() { return muteState; }
    public void setMuteState(Boolean muteState) { this.muteState = muteState; }
    public Instant getMuteUnmutedate() { return muteUnmutedate; }
    public void setMuteUnmutedate(Instant muteUnmutedate) { this.muteUnmutedate = muteUnmutedate; }
    public String getMuteUnmutestaff() { return muteUnmutestaff; }
    public void setMuteUnmutestaff(String muteUnmutestaff) { this.muteUnmutestaff = muteUnmutestaff; }
    public String getMuteUnmutereason() { return muteUnmutereason; }
    public void setMuteUnmutereason(String muteUnmutereason) { this.muteUnmutereason = muteUnmutereason; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Mute other)) return false;
        return Objects.equals(id, other.id) && Objects.equals(playerId, other.playerId)
                && Objects.equals(muteIp, other.muteIp) && Objects.equals(muteStaff, other.muteStaff)
                && Objects.equals(muteReason, other.muteReason) && Objects.equals(muteServer, other.muteServer)
                && Objects.equals(muteBegin, other.muteBegin) && Objects.equals(muteEnd, other.muteEnd)
                && Objects.equals(muteState, other.muteState)
                && Objects.equals(muteUnmutedate, other.muteUnmutedate)
                && Objects.equals(muteUnmutestaff, other.muteUnmutestaff)
                && Objects.equals(muteUnmutereason, other.muteUnmutereason);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, playerId, muteIp, muteStaff, muteReason, muteServer, muteBegin, muteEnd, muteState,
                muteUnmutedate, muteUnmutestaff, muteUnmutereason);
    }

    @Override
    public String toString() {
        return "Mute(id=" + id + ", playerId=" + playerId + ", muteIp=" + muteIp + ", muteStaff=" + muteStaff
                + ", muteReason=" + muteReason + ", muteServer=" + muteServer + ", muteBegin=" + muteBegin
                + ", muteEnd=" + muteEnd + ", muteState=" + muteState + ", muteUnmutedate=" + muteUnmutedate
                + ", muteUnmutestaff=" + muteUnmutestaff + ", muteUnmutereason=" + muteUnmutereason + ")";
    }
}
