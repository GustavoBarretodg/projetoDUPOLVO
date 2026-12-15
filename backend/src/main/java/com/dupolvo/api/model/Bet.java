package com.dupolvo.api.model;

import com.dupolvo.api.converter.ListConverter;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "bets")
public class Bet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_bet")
    private Long idBet;

    @Column(name = "id_user", nullable = false)
    private Long idUser;

    @Convert(converter = ListConverter.class)
    @Column(columnDefinition = "TEXT")
    private List<Integer> bet;

    @Column(name = "paid", nullable = false)
    private Boolean marked = false;

    @Column(name = "game_type")
    private String gameType;

    @Column(name = "bolao_id")
    private Long bolaoId;

    @Column(name = "bolao_name")
    private String bolaoName;

    @Column(name = "quota_price")
    private Double quotaPrice;

    @Column(name = "paid_at")
    private LocalDateTime markedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    // Cliente pagou R$ 0,50 pra imprimir esse cartao no pedido; o PDF libera
    // quando o cambista marca (confirmando o pagamento).
    @Column(name = "print_requested", columnDefinition = "BOOLEAN DEFAULT false")
    private Boolean printRequested = false;

    public Boolean getPrintRequested() { return printRequested; }
    public void setPrintRequested(Boolean printRequested) { this.printRequested = printRequested; }

    // Cliente so pagou a impressao e vai jogar na loterica por conta propria:
    // nao e aposta do DuPolvo (fica fora da checagem de dezenas e das estatisticas).
    @Column(name = "print_only", columnDefinition = "BOOLEAN DEFAULT false")
    private Boolean printOnly = false;

    public Boolean getPrintOnly() { return printOnly; }
    public void setPrintOnly(Boolean printOnly) { this.printOnly = printOnly; }

    // Cambista que marcou; qualquer cambista da cidade pode marcar.
    @Column(name = "marked_by")
    private Long markedBy;

    // Preenchidos pelo BetCheckService quando o concurso da aposta sai.
    @Column(name = "concurso")
    private Integer concurso;

    @Column(name = "hits")
    private Integer hits;

    @Column(name = "checked_at")
    private LocalDateTime checkedAt;

    public Long getMarkedBy() { return markedBy; }
    public void setMarkedBy(Long markedBy) { this.markedBy = markedBy; }

    public Integer getConcurso() { return concurso; }
    public void setConcurso(Integer concurso) { this.concurso = concurso; }

    public Integer getHits() { return hits; }
    public void setHits(Integer hits) { this.hits = hits; }

    public LocalDateTime getCheckedAt() { return checkedAt; }
    public void setCheckedAt(LocalDateTime checkedAt) { this.checkedAt = checkedAt; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getIdBet() { return idBet; }
    public void setIdBet(Long idBet) { this.idBet = idBet; }

    public Long getIdUser() { return idUser; }
    public void setIdUser(Long idUser) { this.idUser = idUser; }

    public List<Integer> getBet() { return bet; }
    public void setBet(List<Integer> bet) { this.bet = bet; }

    public Boolean getMarked() { return marked; }
    public void setMarked(Boolean marked) { this.marked = marked; }

    public String getGameType() { return gameType; }
    public void setGameType(String gameType) { this.gameType = gameType; }

    public Long getBolaoId() { return bolaoId; }
    public void setBolaoId(Long bolaoId) { this.bolaoId = bolaoId; }

    public String getBolaoName() { return bolaoName; }
    public void setBolaoName(String bolaoName) { this.bolaoName = bolaoName; }

    public Double getQuotaPrice() { return quotaPrice; }
    public void setQuotaPrice(Double quotaPrice) { this.quotaPrice = quotaPrice; }

    public LocalDateTime getMarkedAt() { return markedAt; }
    public void setMarkedAt(LocalDateTime markedAt) { this.markedAt = markedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
