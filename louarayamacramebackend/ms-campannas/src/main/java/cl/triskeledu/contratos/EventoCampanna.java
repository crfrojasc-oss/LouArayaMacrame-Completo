package cl.triskeledu.contratos;

import java.util.List;

public record EventoCampanna(
        String eventId,
        String eventType,
        String campaignId,
        String title,
        String subtitle,
        List<UsuarioProyeccionEvento> users
) {
}
