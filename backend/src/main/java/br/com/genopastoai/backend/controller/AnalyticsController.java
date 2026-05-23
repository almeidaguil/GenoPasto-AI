/*
 * Copyright (C) 2026 GenoPasto AI
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package br.com.genopastoai.backend.controller;

import br.com.genopastoai.backend.domain.Especie;
import br.com.genopastoai.backend.domain.StatusPrenhez;
import br.com.genopastoai.backend.dto.response.PendingExamsBySpeciesResponse;
import br.com.genopastoai.backend.dto.response.ReprodutorEfficiencyResponse;
import br.com.genopastoai.backend.dto.response.SuccessRateBySpeciesResponse;
import br.com.genopastoai.backend.repository.AnalyticsRepository;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsRepository analyticsRepository;

    @GetMapping("/municipio/relatorios/taxa-sucesso")
    @PreAuthorize("hasRole('ADMIN_MUNICIPIO')")
    public List<SuccessRateBySpeciesResponse> getSuccessRateBySpecies() {
        List<SuccessRateBySpeciesResponse> rates = analyticsRepository.findSuccessRateBySpecies(
            StatusPrenhez.PRENHEZ_CONFIRMADA
        );
        return completeSuccessRatesBySpecies(rates);
    }

    @GetMapping("/municipio/relatorios/ranking-reprodutores")
    @PreAuthorize("hasRole('ADMIN_MUNICIPIO')")
    public List<ReprodutorEfficiencyResponse> getReprodutorEfficiencyRanking() {
        return analyticsRepository.findReprodutorEfficiencyRanking(StatusPrenhez.PRENHEZ_CONFIRMADA);
    }

    @GetMapping("/municipio/relatorios/matrizes-aguardando-exame")
    @PreAuthorize("hasRole('ADMIN_MUNICIPIO')")
    public List<PendingExamsBySpeciesResponse> getPendingExamsBySpecies() {
        List<PendingExamsBySpeciesResponse> pendingExams = analyticsRepository.findPendingExamsBySpecies(
            StatusPrenhez.AGUARDANDO_TOQUE
        );
        return completePendingExamsBySpecies(pendingExams);
    }

    @GetMapping("/municipio/summary")
    @PreAuthorize("hasRole('ADMIN_MUNICIPIO')")
    public Map<String, Object> getMunicipioSummary() {
        long bovinos = analyticsRepository.countMunicipalAnimalsByEspecie(Especie.BOVINO);
        long ovinos = analyticsRepository.countMunicipalAnimalsByEspecie(Especie.OVINO);
        long caprinos = analyticsRepository.countMunicipalAnimalsByEspecie(Especie.CAPRINO);

        long aguardandoToque = analyticsRepository.countMunicipalInseminacoesByStatus(StatusPrenhez.AGUARDANDO_TOQUE);
        long prenhezConfirmada = analyticsRepository.countMunicipalInseminacoesByStatus(StatusPrenhez.PRENHEZ_CONFIRMADA);
        long falha = analyticsRepository.countMunicipalInseminacoesByStatus(StatusPrenhez.FALHA);

        return Map.of(
            "bovinos", bovinos,
            "ovinos", ovinos,
            "caprinos", caprinos,
            "aguardandoToque", aguardandoToque,
            "prenhezConfirmada", prenhezConfirmada,
            "falha", falha
        );
    }

    private List<SuccessRateBySpeciesResponse> completeSuccessRatesBySpecies(
        List<SuccessRateBySpeciesResponse> rates
    ) {
        Map<Especie, SuccessRateBySpeciesResponse> bySpecies = new EnumMap<>(Especie.class);
        rates.forEach(rate -> bySpecies.put(rate.getEspecie(), rate));

        return Arrays.stream(Especie.values())
            .map(especie -> bySpecies.getOrDefault(
                especie,
                new SuccessRateBySpeciesResponse(especie, 0L, 0L, 0.0)
            ))
            .toList();
    }

    private List<PendingExamsBySpeciesResponse> completePendingExamsBySpecies(
        List<PendingExamsBySpeciesResponse> pendingExams
    ) {
        Map<Especie, PendingExamsBySpeciesResponse> bySpecies = new EnumMap<>(Especie.class);
        pendingExams.forEach(pending -> bySpecies.put(pending.getEspecie(), pending));

        return Arrays.stream(Especie.values())
            .map(especie -> bySpecies.getOrDefault(
                especie,
                new PendingExamsBySpeciesResponse(especie, 0L)
            ))
            .toList();
    }
}
