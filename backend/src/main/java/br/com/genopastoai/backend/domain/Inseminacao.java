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
package br.com.genopastoai.backend.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

@Entity
@Table(name = "inseminacao")
@FilterDef(name = "produtorFilter", parameters = @ParamDef(name = "produtorId", type = Long.class))
@Filter(name = "produtorFilter", condition = "produtor_id = :produtorId")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Inseminacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "matriz_id", nullable = false)
    private Animal matriz;

    @NotNull
    @ManyToOne
    @JoinColumn(name = "produtor_id", nullable = false)
    private Produtor produtor;

    @NotBlank
    @Column(name = "lote_semen", nullable = false)
    private String loteSemen;

    @NotBlank
    @Column(name = "reprodutor", nullable = false)
    private String reprodutor;

    @NotNull
    @Column(name = "data_procedimento", nullable = false)
    private LocalDate dataProcedimento;

    @NotBlank
    @Column(name = "veterinario_responsavel", nullable = false)
    private String veterinarioResponsavel;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status_prenhez", nullable = false)
    private StatusPrenhez statusPrenhez;
}
