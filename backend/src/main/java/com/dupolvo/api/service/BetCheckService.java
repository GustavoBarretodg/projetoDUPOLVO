package com.dupolvo.api.service;

import com.dupolvo.api.model.Bet;
import com.dupolvo.api.model.DrawResult;
import com.dupolvo.api.repository.BetRepository;
import com.dupolvo.api.repository.DrawResultRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

// Confere cada aposta avulsa contra o concurso em que ela concorreu: o
// primeiro sorteio (20h) depois de ela ter sido criada. Os resultados ficam
// em draw_results pra nao consultar a API externa de novo.
@Service
public class BetCheckService {

    private static final DateTimeFormatter BR_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final LocalTime DRAW_TIME = LocalTime.of(20, 0);
    // Limite de concursos pra tras na primeira conferencia (~2 meses de Lotofacil).
    private static final int MAX_LOOKBACK = 60;

    private final BetRepository betRepository;
    private final DrawResultRepository drawResultRepository;
    private final LoteriaResultadoService loteriaResultadoService;

    public BetCheckService(BetRepository betRepository, DrawResultRepository drawResultRepository,
                           LoteriaResultadoService loteriaResultadoService) {
        this.betRepository = betRepository;
        this.drawResultRepository = drawResultRepository;
        this.loteriaResultadoService = loteriaResultadoService;
    }

    @Scheduled(initialDelay = 60_000, fixedDelay = 3_600_000)
    public void scheduledCheck() {
        checkPendingBets();
    }

    public synchronized void checkPendingBets() {
        Map<String, List<Bet>> byGame = betRepository.findByCheckedAtIsNullAndBolaoIdIsNull().stream()
                .filter(b -> b.getGameType() != null && b.getCreatedAt() != null && b.getBet() != null && !b.getBet().isEmpty())
                .collect(Collectors.groupingBy(Bet::getGameType));

        for (Map.Entry<String, List<Bet>> entry : byGame.entrySet()) {
            String game = entry.getKey();
            DrawResult latest = saveLatest(game);
            if (latest == null) continue;

            for (Bet bet : entry.getValue()) {
                if (!bet.getCreatedAt().isBefore(drawAt(latest))) continue;

                DrawResult draw = findDrawFor(game, bet.getCreatedAt(), latest);
                if (draw == null) continue;

                int hits = (int) bet.getBet().stream().filter(draw.getDezenas()::contains).count();
                bet.setConcurso(draw.getConcurso());
                bet.setHits(hits);
                bet.setCheckedAt(LocalDateTime.now());
                betRepository.save(bet);
            }
        }
    }

    private DrawResult findDrawFor(String game, LocalDateTime createdAt, DrawResult latest) {
        DrawResult candidate = latest;
        for (int i = 0; i < MAX_LOOKBACK; i++) {
            DrawResult previous = getDraw(game, candidate.getConcurso() - 1);
            if (previous == null) return null;
            if (!createdAt.isBefore(drawAt(previous))) return candidate;
            candidate = previous;
        }
        return null;
    }

    private DrawResult saveLatest(String game) {
        Map<String, Object> latest = loteriaResultadoService.getLatest(game);
        if (latest == null || latest.get("concurso") == null) return null;
        int concurso = (Integer) latest.get("concurso");
        return drawResultRepository.findByGameTypeAndConcurso(game, concurso)
                .orElseGet(() -> save(game, latest));
    }

    private DrawResult getDraw(String game, int concurso) {
        if (concurso < 1) return null;
        Optional<DrawResult> stored = drawResultRepository.findByGameTypeAndConcurso(game, concurso);
        if (stored.isPresent()) return stored.get();

        Map<String, Object> raw = loteriaResultadoService.getByConcurso(game, concurso);
        return raw == null ? null : save(game, raw);
    }

    @SuppressWarnings("unchecked")
    private DrawResult save(String game, Map<String, Object> raw) {
        LocalDate date;
        try {
            date = LocalDate.parse((String) raw.get("data"), BR_DATE);
        } catch (Exception e) {
            return null;
        }

        DrawResult draw = new DrawResult();
        draw.setGameType(game);
        draw.setConcurso((Integer) raw.get("concurso"));
        draw.setDrawDate(date);
        draw.setDezenas(((List<String>) raw.get("dezenas")).stream().map(Integer::valueOf).sorted().toList());
        return drawResultRepository.save(draw);
    }

    private LocalDateTime drawAt(DrawResult draw) {
        return draw.getDrawDate().atTime(DRAW_TIME);
    }
}
