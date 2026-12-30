package ru.practicum.stats.server.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.practicum.stats.dto.EndpointHitDto;
import ru.practicum.stats.dto.ViewStatsDto;
import ru.practicum.stats.server.model.Hit;
import ru.practicum.stats.server.repository.StatsRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatsService {
    private final StatsRepository repository;

    @Transactional
    public void save(EndpointHitDto dto) {
        LocalDateTime ts = dto.getTimestamp() != null
                ? dto.getTimestamp()
                : LocalDateTime.now();
        repository.save(new Hit(dto.getApp(), dto.getUri(), dto.getIp(), ts));
    }

    @Transactional(readOnly = true)
    public List<ViewStatsDto> getStats(LocalDateTime start, LocalDateTime end,
                                       List<String> uris, boolean unique) {

        if (start.isAfter(end)) {
            throw new IllegalArgumentException("start должен быть раньше end");
        }

        List<StatsRepository.Projection> result;

        if (uris == null || uris.isEmpty()) {
            result = unique
                    ? repository.findUniqueStatsAll(start, end)
                    : repository.findAllStats(start, end);
        } else {
            result = unique
                    ? repository.findUniqueStatsByUris(start, end, uris)
                    : repository.findStatsByUris(start, end, uris);
        }

        return result.stream()
                .map(p -> new ViewStatsDto(p.getApp(), p.getUri(), p.getHits()))
                .toList();
    }
}