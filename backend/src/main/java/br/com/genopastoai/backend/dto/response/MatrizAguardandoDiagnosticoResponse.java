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

import br.com.genopastoai.backend.domain.Especie;
import java.time.LocalDate;
import lombok.Getter;

@Getter
public class MatrizAguardandoDiagnosticoResponse {

    private final Long inseminacaoId;
    private final Long matrizId;
    private final String matrizIdentificacao;
    private final Especie especie;
    private final LocalDate dataInseminacao;
    private final LocalDate dataPrevistaDiagnostico;
    private final LocalDate dataProvavelParto;
    private final long diasAtraso;

    public MatrizAguardandoDiagnosticoResponse(
        Long inseminacaoId,
        Long matrizId,
        String matrizIdentificacao,
        Especie especie,
        LocalDate dataInseminacao,
        LocalDate dataPrevistaDiagnostico,
        LocalDate dataProvavelParto,
        long diasAtraso
    ) {
        this.inseminacaoId = inseminacaoId;
        this.matrizId = matrizId;
        this.matrizIdentificacao = matrizIdentificacao;
        this.especie = especie;
        this.dataInseminacao = dataInseminacao;
        this.dataPrevistaDiagnostico = dataPrevistaDiagnostico;
        this.dataProvavelParto = dataProvavelParto;
        this.diasAtraso = diasAtraso;
    }
}
