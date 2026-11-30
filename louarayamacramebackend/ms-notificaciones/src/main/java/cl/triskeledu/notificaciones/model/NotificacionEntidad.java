package cl.triskeledu.notificaciones.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
public class NotificacionEntidad {
    @Id
    @Column(name = "notification_id", length = 64)
    private String notificationId;

    @Column(nullable = false, columnDefinition = "text")
    private String title;

    @Column(nullable = false, columnDefinition = "text")
    private String message;

    @Column(name = "notification_type", nullable = false, length = 20)
    private String notificationType;

    @Column(name = "target_route", nullable = false, length = 40)
    private String targetRoute;
}
