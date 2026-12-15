package com.dupolvo.api.service;

import com.dupolvo.api.model.Bet;
import com.dupolvo.api.model.Bolao;
import com.dupolvo.api.model.User;
import com.dupolvo.api.repository.BetRepository;
import com.dupolvo.api.repository.BolaoParticipantRepository;
import com.dupolvo.api.repository.BolaoRepository;
import com.dupolvo.api.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SuperAdminService {

    private final UserRepository userRepository;
    private final BetRepository betRepository;
    private final BolaoRepository bolaoRepository;
    private final BolaoParticipantRepository participantRepository;
    private final BetCheckService betCheckService;

    public SuperAdminService(UserRepository userRepository, BetRepository betRepository,
                              BolaoRepository bolaoRepository, BolaoParticipantRepository participantRepository,
                              BetCheckService betCheckService) {
        this.userRepository = userRepository;
        this.betRepository = betRepository;
        this.bolaoRepository = bolaoRepository;
        this.participantRepository = participantRepository;
        this.betCheckService = betCheckService;
    }

    public Map<String, Object> getPendingAdmins() {
        Map<String, Object> response = new HashMap<>();
        List<User> pending = userRepository.findByRoleAndStatus("ADMIN", "PENDING");

        List<Map<String, Object>> result = new ArrayList<>();
        for (User u : pending) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", u.getId());
            item.put("name", u.getName());
            item.put("email", u.getEmail());
            item.put("phone", u.getPhone());
            item.put("city", u.getCity());
            result.add(item);
        }

        response.put("data", result);
        return response;
    }

    public Map<String, Object> approveAdmin(Long userId, boolean approved) {
        Map<String, Object> response = new HashMap<>();

        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) {
            response.put("message", "user_not_found");
            return response;
        }

        User user = userOpt.get();
        user.setStatus(approved ? "ACTIVE" : "REJECTED");
        userRepository.save(user);

        response.put("message", approved ? "admin_approved" : "admin_rejected");
        return response;
    }

    // ===== Dashboard =====
    // Estatisticas de acerto so contam Lotofacil (unico jogo aberto pra aposta)
    // e so apostas avulsas: bolao pertence ao cambista que criou, nao a cidade.
    // O mes e o da criacao da aposta.

    private static final String LOTOFACIL = "LOTOFACIL";
    private static final int MIN_PRIZE_HITS = 11;

    public Map<String, Object> getDashboard(String month) {
        betCheckService.checkPendingBets();
        YearMonth ym = parseMonth(month);

        List<User> users = userRepository.findAll();
        Map<Long, User> userById = users.stream().collect(Collectors.toMap(User::getId, u -> u));
        List<Bet> monthBets = directBetsInMonth(ym);

        SortedSet<String> cities = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (User u : users) {
            boolean counts = "USER".equals(u.getRole()) || ("ADMIN".equals(u.getRole()) && "ACTIVE".equals(u.getStatus()));
            if (counts && u.getCity() != null && !u.getCity().isBlank()) cities.add(u.getCity().trim());
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (String city : cities) {
            List<Bet> cityBets = betsOfCity(monthBets, userById, city);
            List<Bet> marked = cityBets.stream().filter(this::isMarked).toList();

            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("city", city);
            entry.put("cambistas", users.stream().filter(u -> isActiveCambistaOf(u, city)).count());
            entry.put("clients", users.stream().filter(u -> "USER".equals(u.getRole()) && sameCity(u, city)).count());
            entry.put("bets", cityBets.size());
            entry.put("markedClients", distinctUsers(marked.stream().filter(this::isChecked)));
            entry.put("winnerClients", distinctUsers(marked.stream().filter(this::isWinner)));
            entry.put("unmarkedBets", cityBets.stream().filter(b -> !isMarked(b)).count());
            entry.put("unmarkedWinners", cityBets.stream().filter(b -> !isMarked(b) && isWinner(b)).count());
            result.add(entry);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("month", ym.toString());
        response.put("data", result);
        return response;
    }

    public Map<String, Object> getCityDetail(String city, String month) {
        YearMonth ym = parseMonth(month);
        List<User> users = userRepository.findAll();
        Map<Long, User> userById = users.stream().collect(Collectors.toMap(User::getId, u -> u));
        List<Bet> cityBets = betsOfCity(directBetsInMonth(ym), userById, city);

        List<Map<String, Object>> cambistas = new ArrayList<>();
        for (User c : users) {
            if (!isActiveCambistaOf(c, city)) continue;
            List<Bet> byHim = cityBets.stream().filter(b -> c.getId().equals(b.getMarkedBy())).toList();

            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", c.getId());
            item.put("name", c.getName());
            item.put("email", c.getEmail());
            item.put("phone", c.getPhone());
            item.put("markedBets", byHim.size());
            item.put("markedClients", distinctUsers(byHim.stream()));
            item.put("winnerClients", distinctUsers(byHim.stream().filter(this::isWinner)));
            cambistas.add(item);
        }
        cambistas.sort(Comparator.comparing(m -> ((String) m.get("name")).toLowerCase()));

        List<Map<String, Object>> unmarked = cityBets.stream()
                .filter(b -> !isMarked(b))
                .sorted(Comparator.comparing((Bet b) -> !isWinner(b))
                        .thenComparing(Bet::getCreatedAt, Comparator.reverseOrder()))
                .map(b -> betRow(b, userById.get(b.getIdUser())))
                .toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("city", city);
        response.put("month", ym.toString());
        response.put("cambistas", cambistas);
        response.put("unmarked", unmarked);
        response.put("unmarkedWinners", cityBets.stream().filter(b -> !isMarked(b) && isWinner(b)).count());
        // Marcadas antes de o sistema registrar quem marcou.
        response.put("markedWithoutCambista", cityBets.stream().filter(b -> isMarked(b) && b.getMarkedBy() == null).count());
        return response;
    }

    public Map<String, Object> getCambistaDetail(Long cambistaId, String month) {
        Map<String, Object> response = new LinkedHashMap<>();
        User cambista = userRepository.findById(cambistaId).orElse(null);
        if (cambista == null || !"ADMIN".equals(cambista.getRole())) {
            response.put("message", "cambista_not_found");
            return response;
        }

        YearMonth ym = parseMonth(month);
        Map<Long, User> userById = userRepository.findAll().stream().collect(Collectors.toMap(User::getId, u -> u));
        List<Bet> marked = directBetsInMonth(ym).stream()
                .filter(b -> isMarked(b) && cambistaId.equals(b.getMarkedBy()))
                .toList();
        List<Bet> checked = marked.stream().filter(this::isChecked).toList();

        Map<String, Long> tiers = new LinkedHashMap<>();
        tiers.put("t15", checked.stream().filter(b -> b.getHits() == 15).count());
        tiers.put("t13_14", checked.stream().filter(b -> b.getHits() >= 13 && b.getHits() <= 14).count());
        tiers.put("t11_12", checked.stream().filter(b -> b.getHits() >= 11 && b.getHits() <= 12).count());
        tiers.put("below", checked.stream().filter(b -> b.getHits() < MIN_PRIZE_HITS).count());

        List<Map<String, Object>> winners15 = checked.stream()
                .filter(b -> b.getHits() == 15)
                .map(b -> betRow(b, userById.get(b.getIdUser())))
                .toList();

        response.put("id", cambista.getId());
        response.put("name", cambista.getName());
        response.put("email", cambista.getEmail());
        response.put("phone", cambista.getPhone());
        response.put("city", cambista.getCity());
        response.put("month", ym.toString());
        response.put("markedClients", distinctUsers(checked.stream()));
        response.put("markedBets", marked.size());
        response.put("checkedBets", checked.size());
        response.put("awaitingResult", marked.size() - checked.size());
        response.put("tiers", tiers);
        response.put("winners15", winners15);
        response.put("bolaosSold", bolaosSold(cambistaId));
        return response;
    }

    private List<Map<String, Object>> bolaosSold(Long adminId) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Bolao b : bolaoRepository.findByAdminId(adminId)) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("bolaoId", b.getId());
            item.put("name", b.getName());
            item.put("quotasSold", participantRepository.countByBolaoId(b.getId()));
            item.put("maxQuotas", b.getMaxQuotas());
            result.add(item);
        }
        result.sort((a, b) -> ((Integer) b.get("quotasSold")).compareTo((Integer) a.get("quotasSold")));
        return result;
    }

    private Map<String, Object> betRow(Bet b, User u) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("betId", b.getId());
        row.put("userName", u != null ? u.getName() : "—");
        row.put("userPhone", u != null ? u.getPhone() : "");
        row.put("createdAt", b.getCreatedAt());
        row.put("numbers", b.getBet());
        row.put("concurso", b.getConcurso());
        row.put("hits", isChecked(b) ? b.getHits() : null);
        row.put("winner", isWinner(b));
        return row;
    }

    private List<Bet> directBetsInMonth(YearMonth ym) {
        return betRepository.findAll().stream()
                .filter(b -> b.getBolaoId() == null && b.getCreatedAt() != null)
                .filter(b -> !Boolean.TRUE.equals(b.getPrintOnly()))
                .filter(b -> YearMonth.from(b.getCreatedAt()).equals(ym))
                .toList();
    }

    private List<Bet> betsOfCity(List<Bet> bets, Map<Long, User> userById, String city) {
        return bets.stream().filter(b -> sameCity(userById.get(b.getIdUser()), city)).toList();
    }

    private boolean sameCity(User u, String city) {
        return u != null && u.getCity() != null && u.getCity().trim().equalsIgnoreCase(city.trim());
    }

    private boolean isActiveCambistaOf(User u, String city) {
        return "ADMIN".equals(u.getRole()) && "ACTIVE".equals(u.getStatus()) && sameCity(u, city);
    }

    private boolean isMarked(Bet b) {
        return Boolean.TRUE.equals(b.getMarked());
    }

    private boolean isChecked(Bet b) {
        return b.getCheckedAt() != null && b.getHits() != null && LOTOFACIL.equals(b.getGameType());
    }

    private boolean isWinner(Bet b) {
        return isChecked(b) && b.getHits() >= MIN_PRIZE_HITS;
    }

    private long distinctUsers(java.util.stream.Stream<Bet> bets) {
        return bets.map(Bet::getIdUser).distinct().count();
    }

    private YearMonth parseMonth(String month) {
        if (month == null || month.isBlank()) return YearMonth.now();
        try {
            return YearMonth.parse(month);
        } catch (Exception e) {
            return YearMonth.now();
        }
    }

    public Map<String, Object> resetUsers() {
        Map<String, Object> response = new HashMap<>();

        betRepository.deleteAll();

        List<User> nonSuperAdmins = userRepository.findByRoleNot("SUPER_ADMIN");
        userRepository.deleteAll(nonSuperAdmins);

        response.put("message", "database_reset");
        response.put("deleted_users", nonSuperAdmins.size());
        return response;
    }
}
