package onl.tesseract.tesseractVelocity.domain.admin;

import onl.tesseract.tesseractVelocity.domain.player.PlayerId;

import java.time.Instant;
import java.util.Objects;

public final class Ban {
    private Integer id;
    private PlayerId playerId;
    private String ip;
    private String staff;
    private String reason;
    private String server;
    private Instant begin;
    private Instant end;
    private Boolean state = false;
    private Instant unbandate;
    private String unbanstaff;
    private String unbanreason;

    public Ban() {
    }

    public Ban(Integer id, PlayerId playerId, String ip, String staff, String reason, String server, Instant begin,
               Instant end, Boolean state, Instant unbandate, String unbanstaff, String unbanreason) {
        this.id = id;
        this.playerId = playerId;
        this.ip = ip;
        this.staff = staff;
        this.reason = reason;
        this.server = server;
        this.begin = begin;
        this.end = end;
        this.state = state;
        this.unbandate = unbandate;
        this.unbanstaff = unbanstaff;
        this.unbanreason = unbanreason;
    }

    public boolean isActive() {
        Instant now = Instant.now();
        return Boolean.TRUE.equals(state) && (end == null || now.isBefore(end));
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public PlayerId getPlayerId() { return playerId; }
    public void setPlayerId(PlayerId playerId) { this.playerId = playerId; }
    public String getIp() { return ip; }
    public void setIp(String ip) { this.ip = ip; }
    public String getStaff() { return staff; }
    public void setStaff(String staff) { this.staff = staff; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getServer() { return server; }
    public void setServer(String server) { this.server = server; }
    public Instant getBegin() { return begin; }
    public void setBegin(Instant begin) { this.begin = begin; }
    public Instant getEnd() { return end; }
    public void setEnd(Instant end) { this.end = end; }
    public Boolean getState() { return state; }
    public void setState(Boolean state) { this.state = state; }
    public Instant getUnbandate() { return unbandate; }
    public void setUnbandate(Instant unbandate) { this.unbandate = unbandate; }
    public String getUnbanstaff() { return unbanstaff; }
    public void setUnbanstaff(String unbanstaff) { this.unbanstaff = unbanstaff; }
    public String getUnbanreason() { return unbanreason; }
    public void setUnbanreason(String unbanreason) { this.unbanreason = unbanreason; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Ban other)) return false;
        return Objects.equals(id, other.id) && Objects.equals(playerId, other.playerId) && Objects.equals(ip, other.ip)
                && Objects.equals(staff, other.staff) && Objects.equals(reason, other.reason)
                && Objects.equals(server, other.server) && Objects.equals(begin, other.begin)
                && Objects.equals(end, other.end) && Objects.equals(state, other.state)
                && Objects.equals(unbandate, other.unbandate) && Objects.equals(unbanstaff, other.unbanstaff)
                && Objects.equals(unbanreason, other.unbanreason);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, playerId, ip, staff, reason, server, begin, end, state, unbandate, unbanstaff, unbanreason);
    }

    @Override
    public String toString() {
        return "Ban(id=" + id + ", playerId=" + playerId + ", ip=" + ip + ", staff=" + staff + ", reason=" + reason
                + ", server=" + server + ", begin=" + begin + ", end=" + end + ", state=" + state
                + ", unbandate=" + unbandate + ", unbanstaff=" + unbanstaff + ", unbanreason=" + unbanreason + ")";
    }
}
