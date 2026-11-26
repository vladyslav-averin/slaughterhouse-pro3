package pro3.station2.model;

import jakarta.persistence.*;

@Entity
@Table(name = "pending_events")
public class PendingEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "text")
    private String payload;

    @Column(nullable = false)
    private boolean sent;

    public PendingEvent() {
    }

    public PendingEvent(String payload) {
        this.payload = payload;
    }

    public Long getId() {
        return id;
    }

    public String getPayload() {
        return payload;
    }

    public void setSent(boolean sent) {
        this.sent = sent;
    }
}
