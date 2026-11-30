package cl.triskeledu.eventos.service;

import cl.triskeledu.eventos.dto.SolicitudEvento;
import cl.triskeledu.eventos.dto.RespuestaEvento;
import cl.triskeledu.eventos.exception.ExcepcionApi;
import cl.triskeledu.eventos.model.EventoEntidad;
import cl.triskeledu.eventos.model.InformacionEventoEntidad;
import cl.triskeledu.eventos.model.HorarioEventoEntidad;
import cl.triskeledu.eventos.repository.RepositorioInformacionEventos;
import cl.triskeledu.eventos.repository.RepositorioEventos;
import cl.triskeledu.eventos.repository.RepositorioHorariosEvento;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ServicioEventos {
    private final RepositorioEventos eventRepository;
    private final RepositorioHorariosEvento scheduleRepository;
    private final RepositorioInformacionEventos infoRepository;

    public ServicioEventos(
            RepositorioEventos eventRepository,
            RepositorioHorariosEvento scheduleRepository,
            RepositorioInformacionEventos infoRepository
    ) {
        this.eventRepository = eventRepository;
        this.scheduleRepository = scheduleRepository;
        this.infoRepository = infoRepository;
    }

    @Transactional(readOnly = true)
    public List<RespuestaEvento> findAll(String city, String status, String query) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return eventRepository.findAll().stream()
                .filter(event -> city == null || city.isBlank() || event.getCity().equalsIgnoreCase(city.trim()))
                .filter(event -> status == null || status.isBlank()
                        || infoRepository.findById(event.getEventId()).map(InformacionEventoEntidad::getStatus)
                        .map(value -> value.equalsIgnoreCase(status.trim())).orElse(false))
                .filter(event -> normalizedQuery.isBlank()
                        || event.getTitle().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                        || event.getLocationName().toLowerCase(Locale.ROOT).contains(normalizedQuery)
                        || event.getCity().toLowerCase(Locale.ROOT).contains(normalizedQuery))
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public RespuestaEvento findById(String eventId) {
        return toResponse(findEvent(eventId));
    }

    @Transactional
    public RespuestaEvento create(SolicitudEvento request) {
        EventoEntidad event = new EventoEntidad();
        event.setEventId("evt_" + UUID.randomUUID());
        return save(event, request);
    }

    @Transactional
    public RespuestaEvento update(String eventId, SolicitudEvento request) {
        return save(findEvent(eventId), request);
    }

    @Transactional
    public void delete(String eventId) {
        eventRepository.delete(findEvent(eventId));
    }

    private RespuestaEvento save(EventoEntidad event, SolicitudEvento request) {
        if (!List.of("En curso", "Próximo").contains(request.status())) {
            throw new ExcepcionApi(HttpStatus.BAD_REQUEST, "El estado debe ser En curso o Próximo.");
        }
        if (request.latitude() < -90 || request.latitude() > 90
                || request.longitude() < -180 || request.longitude() > 180) {
            throw new ExcepcionApi(HttpStatus.BAD_REQUEST, "Las coordenadas geográficas están fuera de rango.");
        }
        event.setTitle(request.title().trim());
        event.setLocationName(request.locationName().trim());
        event.setAddress(request.address().trim());
        event.setCity(request.city().trim());
        event = eventRepository.saveAndFlush(event);

        HorarioEventoEntidad schedule = scheduleRepository.findById(event.getEventId()).orElseGet(HorarioEventoEntidad::new);
        schedule.setEvent(event);
        schedule.setCoordinates("(" + request.longitude() + "," + request.latitude() + ")");
        schedule.setStartDate(request.startDate().trim());
        schedule.setEndDate(request.endDate().trim());
        schedule.setSchedule(request.schedule().trim());
        scheduleRepository.save(schedule);

        InformacionEventoEntidad info = infoRepository.findById(event.getEventId()).orElseGet(InformacionEventoEntidad::new);
        info.setEvent(event);
        info.setStandNumber(request.standNumber().trim());
        info.setDescription(request.description().trim());
        info.setStatus(request.status());
        info.setFeaturedCollection(request.featuredCollection().trim());
        infoRepository.save(info);
        return toResponse(event);
    }

    private EventoEntidad findEvent(String eventId) {
        return eventRepository.findById(eventId)
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.NOT_FOUND, "Evento no encontrado."));
    }

    private RespuestaEvento toResponse(EventoEntidad event) {
        HorarioEventoEntidad schedule = scheduleRepository.findById(event.getEventId())
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.INTERNAL_SERVER_ERROR, "El horario del evento está incompleto."));
        InformacionEventoEntidad info = infoRepository.findById(event.getEventId())
                .orElseThrow(() -> new ExcepcionApi(HttpStatus.INTERNAL_SERVER_ERROR, "La información del evento está incompleta."));
        double[] coordinates = parsePoint(schedule.getCoordinates());
        return new RespuestaEvento(
                event.getEventId(), event.getTitle(), event.getLocationName(), event.getAddress(), event.getCity(),
                coordinates[1], coordinates[0], schedule.getStartDate(), schedule.getEndDate(), schedule.getSchedule(),
                info.getStandNumber(), info.getDescription(), info.getStatus(), info.getFeaturedCollection()
        );
    }

    private double[] parsePoint(String point) {
        String normalized = point.trim().replace("(", "").replace(")", "");
        String[] parts = normalized.split(",");
        if (parts.length != 2) {
            throw new ExcepcionApi(HttpStatus.INTERNAL_SERVER_ERROR, "Las coordenadas almacenadas del evento no son válidas.");
        }
        try {
            return new double[]{Double.parseDouble(parts[0].trim()), Double.parseDouble(parts[1].trim())};
        } catch (NumberFormatException exception) {
            throw new ExcepcionApi(HttpStatus.INTERNAL_SERVER_ERROR, "Las coordenadas almacenadas del evento no son válidas.");
        }
    }
}
