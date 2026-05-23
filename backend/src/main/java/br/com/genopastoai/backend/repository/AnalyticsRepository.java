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
package br.com.genopastoai.backend.repository;

import br.com.genopastoai.backend.domain.Especie;
import br.com.genopastoai.backend.domain.Inseminacao;
import br.com.genopastoai.backend.domain.StatusPrenhez;
import br.com.genopastoai.backend.dto.response.PendingExamsBySpeciesResponse;
import br.com.genopastoai.backend.dto.response.ReprodutorEfficiencyResponse;
import br.com.genopastoai.backend.dto.response.SuccessRateBySpeciesResponse;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

@org.springframework.stereotype.Repository
public interface AnalyticsRepository extends Repository<Inseminacao, Long> {

    @Query("""
        select new br.com.genopastoai.backend.dto.response.SuccessRateBySpeciesResponse(
            inseminacao.matriz.especie,
            count(inseminacao.id),
            sum(case when inseminacao.statusPrenhez = :successStatus then 1 else 0 end),
            (
                sum(case when inseminacao.statusPrenhez = :successStatus then 1.0 else 0.0 end)
                * 100.0
            ) / count(inseminacao.id)
        )
        from Inseminacao inseminacao
        group by inseminacao.matriz.especie
        """)
    List<SuccessRateBySpeciesResponse> findSuccessRateBySpecies(@Param("successStatus") StatusPrenhez successStatus);

    @Query("""
        select new br.com.genopastoai.backend.dto.response.ReprodutorEfficiencyResponse(
            inseminacao.matriz.especie,
            inseminacao.reprodutor,
            inseminacao.loteSemen,
            count(inseminacao.id),
            sum(case when inseminacao.statusPrenhez = :successStatus then 1 else 0 end),
            (
                sum(case when inseminacao.statusPrenhez = :successStatus then 1.0 else 0.0 end)
                * 100.0
            ) / count(inseminacao.id)
        )
        from Inseminacao inseminacao
        group by inseminacao.matriz.especie, inseminacao.reprodutor, inseminacao.loteSemen
        order by (
            sum(case when inseminacao.statusPrenhez = :successStatus then 1.0 else 0.0 end)
            / count(inseminacao.id)
        ) desc, count(inseminacao.id) desc, inseminacao.reprodutor asc, inseminacao.loteSemen asc
        """)
    List<ReprodutorEfficiencyResponse> findReprodutorEfficiencyRanking(
        @Param("successStatus") StatusPrenhez successStatus
    );

    @Query("""
        select new br.com.genopastoai.backend.dto.response.PendingExamsBySpeciesResponse(
            inseminacao.matriz.especie,
            count(distinct inseminacao.matriz.id)
        )
        from Inseminacao inseminacao
        where inseminacao.statusPrenhez = :pendingStatus
        group by inseminacao.matriz.especie
        """)
    List<PendingExamsBySpeciesResponse> findPendingExamsBySpecies(
        @Param("pendingStatus") StatusPrenhez pendingStatus
    );

    @Query("""
        select count(animal.id)
        from Animal animal
        where animal.especie = :especie
        """)
    long countMunicipalAnimalsByEspecie(@Param("especie") Especie especie);

    @Query("""
        select count(inseminacao.id)
        from Inseminacao inseminacao
        where inseminacao.statusPrenhez = :statusPrenhez
        """)
    long countMunicipalInseminacoesByStatus(@Param("statusPrenhez") StatusPrenhez statusPrenhez);
}
