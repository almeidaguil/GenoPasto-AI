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

import br.com.genopastoai.backend.domain.Animal;
import br.com.genopastoai.backend.domain.Inseminacao;
import br.com.genopastoai.backend.dto.request.AiPredictionRequest;
import br.com.genopastoai.backend.dto.request.InseminacaoRequest;
import br.com.genopastoai.backend.dto.response.AiPredictionResponse;
import br.com.genopastoai.backend.dto.response.InseminacaoResponse;
import br.com.genopastoai.backend.feign.AiFeignClient;
import br.com.genopastoai.backend.repository.AnimalRepository;
import br.com.genopastoai.backend.repository.InseminacaoRepository;
import br.com.genopastoai.backend.security.SecurityUtils;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.transaction.Transactional;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class InseminacaoServiceImpl implements InseminacaoService {

    private static final String AI_SERVICE_CIRCUIT = "aiService";

    private final InseminacaoRepository inseminacaoRepository;
    private final AnimalRepository animalRepository;
    private final AiFeignClient aiFeignClient;

    @Override
    @Transactional
    public InseminacaoResponse createInseminacao(InseminacaoRequest request) {
        Animal matriz = animalRepository.findById(request.getMatrizId())
            .orElseThrow(() -> new IllegalArgumentException("Matriz não encontrada para o ID informado."));

        Double ageYears = calculateAgeYears(matriz.getDataNascimento());
        AiPredictionRequest aiRequest = AiPredictionRequest.builder()
            .species(matriz.getEspecie().name().toLowerCase())
            .ageYears(ageYears.intValue())
            .previousBirths(request.getPreviousBirths())
            .failedInseminations(request.getFailedInseminations())
            .consanguinityIndex(request.getConsanguinityIndex())
            .build();

        AiPredictionResponse prediction = fetchAiPrediction(request.getMatrizId(), aiRequest);

        SecurityUtils.getCurrentProdutorId().ifPresent(currentProdutorId -> {
            if (!currentProdutorId.equals(matriz.getProdutor().getId())) {
                throw new AccessDeniedException("Acesso negado ao animal de outro produtor.");
            }
        });

        Inseminacao inseminacao = Inseminacao.builder()
            .matriz(matriz)
            .produtor(matriz.getProdutor())
            .loteSemen(request.getLoteSemen())
            .reprodutor(request.getReprodutor())
            .dataProcedimento(request.getDataProcedimento())
            .veterinarioResponsavel(request.getVeterinarioResponsavel())
            .statusPrenhez(request.getStatusPrenhez())
            .build();

        Inseminacao saved = inseminacaoRepository.save(inseminacao);

        return buildResponse(saved, prediction);
    }

    @Override
    public InseminacaoResponse getInseminacaoById(Long id) {
        Inseminacao inseminacao = inseminacaoRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Inseminação não encontrada."));

        AiPredictionResponse prediction = AiPredictionResponse.builder()
            .successProbability(null)
            .riskFactors(List.of())
            .recommendation("Dados da previsão não disponíveis para consulta histórica.")
            .build();

        return buildResponse(inseminacao, prediction);
    }

    @CircuitBreaker(name = AI_SERVICE_CIRCUIT, fallbackMethod = "fallbackPrediction")
    public AiPredictionResponse fetchAiPrediction(Long matrizId, AiPredictionRequest request) {
        return aiFeignClient.predictPregnancy(request);
    }

    private AiPredictionResponse fallbackPrediction(Long matrizId, AiPredictionRequest request, Throwable throwable) {
        long historyCount = inseminacaoRepository.countByMatrizId(matrizId);
        double base = 0.72;
        base -= request.getFailedInseminations() * 0.08;
        base -= request.getConsanguinityIndex() * 0.18;
        base -= Math.max(0, request.getAgeYears() - 8) * 0.03;
        base -= request.getPreviousBirths() == 0 ? 0.05 : 0.0;
        base -= Math.min(0.05, historyCount * 0.01);

        double probability = Math.max(0.05, Math.min(0.95, base));

        List<String> riskFactors = List.of();
        if (request.getConsanguinityIndex() >= 0.40) {
            riskFactors = List.of("Alta consanguinidade");
        } else if (request.getFailedInseminations() >= 3) {
            riskFactors = List.of("Histórico de inseminações falhas");
        }

        String recommendation;
        if (probability >= 0.70) {
            recommendation = "Procedimento recomendado com base no histórico local.";
        } else if (probability >= 0.45) {
            recommendation = "Procedimento com cautela. Verificar status da matriz.";
        } else {
            recommendation = "Procedimento não recomendado sem avaliação adicional.";
        }

        return AiPredictionResponse.builder()
            .successProbability(probability)
            .riskFactors(riskFactors)
            .recommendation(recommendation)
            .build();
    }

    private double calculateAgeYears(LocalDate birthDate) {
        return Period.between(birthDate, LocalDate.now()).getYears();
    }

    private InseminacaoResponse buildResponse(Inseminacao inseminacao, AiPredictionResponse prediction) {
        return InseminacaoResponse.builder()
            .id(inseminacao.getId())
            .matrizId(inseminacao.getMatriz().getId())
            .matrizIdentificacao(inseminacao.getMatriz().getIdentificacao())
            .loteSemen(inseminacao.getLoteSemen())
            .reprodutor(inseminacao.getReprodutor())
            .dataProcedimento(inseminacao.getDataProcedimento())
            .veterinarioResponsavel(inseminacao.getVeterinarioResponsavel())
            .statusPrenhez(inseminacao.getStatusPrenhez())
            .successProbability(prediction.getSuccessProbability())
            .riskFactors(prediction.getRiskFactors())
            .recommendation(prediction.getRecommendation())
            .build();
    }
}
