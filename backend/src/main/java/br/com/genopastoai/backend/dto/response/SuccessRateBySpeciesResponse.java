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
import lombok.Getter;

@Getter
public class SuccessRateBySpeciesResponse {

    private final Especie especie;
    private final long totalInseminacoes;
    private final long prenhezConfirmada;
    private final double taxaSucessoPercentual;

    public SuccessRateBySpeciesResponse(Especie especie,
                                        long totalInseminacoes,
                                        long prenhezConfirmada,
                                        double taxaSucessoPercentual) {
        this.especie = especie;
        this.totalInseminacoes = totalInseminacoes;
        this.prenhezConfirmada = prenhezConfirmada;
        this.taxaSucessoPercentual = taxaSucessoPercentual;
    }
}
