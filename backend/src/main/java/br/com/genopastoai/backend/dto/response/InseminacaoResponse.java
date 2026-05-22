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
package br.com.genopastoai.backend.dto.response;

import br.com.genopastoai.backend.domain.StatusPrenhez;
import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InseminacaoResponse {

    private Long id;
    private Long matrizId;
    private String matrizIdentificacao;
    private String loteSemen;
    private String reprodutor;
    private LocalDate dataProcedimento;
    private String veterinarioResponsavel;
    private StatusPrenhez statusPrenhez;
    private Double successProbability;
    private List<String> riskFactors;
    private String recommendation;
}
