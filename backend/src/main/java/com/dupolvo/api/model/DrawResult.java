package com.dupolvo.api.model;

import com.dupolvo.api.converter.ListConverter;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.List;

// Resultado de um concurso, guardado pra conferir apostas antigas sem depender
// da API externa (que so devolve o ultimo resultado no cache em memoria).
@Entity
@Table(name = "draw_results", uniqueConstraints = @UniqueConstraint(columnNames = {"game_type", "concurso"}))
public class DrawResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "game_type", nullable = false)
    private String gameType;

    @Column(nullable = false)
    private Integer concurso;

    @Column(name = "draw_date", nullable = false)
    private LocalDate drawDate;

    @Convert(converter = ListConverter.class)
    @Column(columnDefinition = "TEXT")
    private List<Integer> dezenas;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getGameType() { return gameType; }
    public void setGameType(String gameType) { this.gameType = gameType; }

    public Integer getConcurso() { return concurso; }
    public void setConcurso(Integer concurso) { this.concurso = concurso; }

    public LocalDate getDrawDate() { return drawDate; }
    public void setDrawDate(LocalDate drawDate) { this.drawDate = drawDate; }

    public List<Integer> getDezenas() { return dezenas; }
    public void setDezenas(List<Integer> dezenas) { this.dezenas = dezenas; }
}
