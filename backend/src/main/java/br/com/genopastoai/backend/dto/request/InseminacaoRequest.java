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
package br.com.genopastoai.backend.dto.request;

import br.com.genopastoai.backend.domain.StatusPrenhez;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InseminacaoRequest {

    @NotNull
    private Long matrizId;

    @NotBlank
    private String loteSemen;

    @NotBlank
    private String reprodutor;

    @NotNull
    private LocalDate dataProcedimento;

    @NotBlank
    private String veterinarioResponsavel;

    @NotNull
    private StatusPrenhez statusPrenhez;

    @NotNull
    @Min(0)
    private Integer previousBirths;

    @NotNull
    @Min(0)
    private Integer failedInseminations;

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("1.0")
    private Double consanguinityIndex;
}
