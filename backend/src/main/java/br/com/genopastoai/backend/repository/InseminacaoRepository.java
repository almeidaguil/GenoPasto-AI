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

import br.com.genopastoai.backend.domain.Inseminacao;
import br.com.genopastoai.backend.domain.StatusPrenhez;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

@org.springframework.stereotype.Repository
public interface InseminacaoRepository extends Repository<Inseminacao, Long> {

    Inseminacao save(Inseminacao inseminacao);

    @Query("""
        select inseminacao
        from Inseminacao inseminacao
        where inseminacao.id = :id
          and inseminacao.produtor.id = ?#{T(br.com.genopastoai.backend.security.SecurityUtils).getRequiredCurrentProdutorId()}
        """)
    Optional<Inseminacao> findById(@Param("id") Long id);

    @Query("""
        select count(inseminacao)
        from Inseminacao inseminacao
        where inseminacao.matriz.id = :matrizId
          and inseminacao.produtor.id = ?#{T(br.com.genopastoai.backend.security.SecurityUtils).getRequiredCurrentProdutorId()}
        """)
    long countByMatrizId(@Param("matrizId") Long matrizId);

    @Query("""
        select count(inseminacao)
        from Inseminacao inseminacao
        where inseminacao.statusPrenhez = :statusPrenhez
          and inseminacao.produtor.id = ?#{T(br.com.genopastoai.backend.security.SecurityUtils).getRequiredCurrentProdutorId()}
        """)
    long countByStatusPrenhez(@Param("statusPrenhez") StatusPrenhez statusPrenhez);

    @Query("""
        select inseminacao
        from Inseminacao inseminacao
        where inseminacao.statusPrenhez = :statusPrenhez
          and inseminacao.produtor.id = ?#{T(br.com.genopastoai.backend.security.SecurityUtils).getRequiredCurrentProdutorId()}
        """)
    java.util.List<Inseminacao> findAllByStatusPrenhez(@Param("statusPrenhez") StatusPrenhez statusPrenhez);
}
