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
package br.com.genopastoai.backend.service;

import br.com.genopastoai.backend.domain.Especie;
import br.com.genopastoai.backend.domain.Inseminacao;
import br.com.genopastoai.backend.domain.StatusPrenhez;
import br.com.genopastoai.backend.dto.response.MatrizAguardandoDiagnosticoResponse;
import br.com.genopastoai.backend.repository.InseminacaoRepository;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RegrasZootecnicasServiceImpl implements RegrasZootecnicasService {

    private final InseminacaoRepository inseminacaoRepository;

    @Override
    public LocalDate calcularDpp(LocalDate dataInseminacao, Especie especie) {
        return dataInseminacao.plusDays(getGestationDays(especie));
    }

    @Override
    public LocalDate calcularDataDiagnostico(LocalDate dataInseminacao, Especie especie) {
        return dataInseminacao.plusDays(getDiagnosisDays(especie));
    }

    @Override
    public List<MatrizAguardandoDiagnosticoResponse> listarMatrizesAguardandoDiagnostico() {
        LocalDate hoje = LocalDate.now();
        return inseminacaoRepository.findAllByStatusPrenhez(StatusPrenhez.PENDENTE).stream()
            .filter(inseminacao -> isDiagnosticoAtrasado(inseminacao, hoje))
            .map(inseminacao -> {
                LocalDate dataPrevistaDiagnostico = calcularDataDiagnostico(inseminacao.getDataProcedimento(), inseminacao.getMatriz().getEspecie());
                return new MatrizAguardandoDiagnosticoResponse(
                    inseminacao.getId(),
                    inseminacao.getMatriz().getId(),
                    inseminacao.getMatriz().getIdentificacao(),
                    inseminacao.getMatriz().getEspecie(),
                    inseminacao.getDataProcedimento(),
                    dataPrevistaDiagnostico,
                    calcularDpp(inseminacao.getDataProcedimento(), inseminacao.getMatriz().getEspecie()),
                    ChronoUnit.DAYS.between(dataPrevistaDiagnostico, hoje)
                );
            })
            .toList();
    }

    private int getGestationDays(Especie especie) {
        return switch (especie) {
            case BOVINO -> 284;
            case OVINO, CAPRINO -> 150;
        };
    }

    private int getDiagnosisDays(Especie especie) {
        return switch (especie) {
            case BOVINO -> 30;
            case OVINO, CAPRINO -> 45;
        };
    }

    private boolean isDiagnosticoAtrasado(Inseminacao inseminacao, LocalDate referencia) {
        LocalDate dataDiagnostico = calcularDataDiagnostico(inseminacao.getDataProcedimento(), inseminacao.getMatriz().getEspecie());
        return referencia.isAfter(dataDiagnostico);
    }
}
