package onl.tesseract.tesseractVelocity.repository.vote.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import onl.tesseract.tesseractVelocity.domain.vote.VoteSite;

@Entity
@Table(name = "t_vote_site")
public class VoteSiteEntity {
    @Id
    @Column(name = "service_name", nullable = false)
    private String serviceName = "";

    @Column(name = "address", nullable = false)
    private String address = "";

    @Column(name = "delay_minutes", nullable = false)
    private int delayMinutes = 0;

    public VoteSiteEntity() {
    }

    public VoteSiteEntity(String serviceName, String address, int delayMinutes) {
        this.serviceName = serviceName;
        this.address = address;
        this.delayMinutes = delayMinutes;
    }

    public VoteSite toDomain() {
        return new VoteSite(serviceName, address, delayMinutes);
    }

    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public int getDelayMinutes() { return delayMinutes; }
    public void setDelayMinutes(int delayMinutes) { this.delayMinutes = delayMinutes; }
}
