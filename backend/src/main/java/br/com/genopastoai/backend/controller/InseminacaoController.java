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

import br.com.genopastoai.backend.dto.request.InseminacaoRequest;
import br.com.genopastoai.backend.dto.response.InseminacaoResponse;
import br.com.genopastoai.backend.service.InseminacaoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/inseminacoes")
@RequiredArgsConstructor
public class InseminacaoController {

    private final InseminacaoService inseminacaoService;

    @PostMapping
    @PreAuthorize("hasRole('PRODUTOR')")
    public ResponseEntity<InseminacaoResponse> createInseminacao(
        @Valid @RequestBody InseminacaoRequest request
    ) {
        InseminacaoResponse response = inseminacaoService.createInseminacao(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('PRODUTOR')")
    public ResponseEntity<InseminacaoResponse> getInseminacao(@PathVariable Long id) {
        InseminacaoResponse response = inseminacaoService.getInseminacaoById(id);
        return ResponseEntity.ok(response);
    }
}
