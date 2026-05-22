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

CREATE TYPE especie AS ENUM ('BOVINO', 'OVINO', 'CAPRINO');
CREATE TYPE status_prenhez AS ENUM ('AGUARDANDO_TOQUE', 'PRENHEZ_CONFIRMADA', 'FALHA');

CREATE TABLE produtor (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    cpf VARCHAR(256) NOT NULL UNIQUE,
    telefone VARCHAR(256) NOT NULL
);

CREATE TABLE animal (
    id BIGSERIAL PRIMARY KEY,
    especie especie NOT NULL,
    identificacao VARCHAR(128) NOT NULL UNIQUE,
    raca VARCHAR(128) NOT NULL,
    data_nascimento DATE NOT NULL,
    linhagem_genetica JSONB NOT NULL
);

CREATE TABLE inseminacao (
    id BIGSERIAL PRIMARY KEY,
    matriz_id BIGINT NOT NULL REFERENCES animal(id) ON DELETE RESTRICT,
    lote_semen VARCHAR(128) NOT NULL,
    reprodutor VARCHAR(128) NOT NULL,
    data_procedimento DATE NOT NULL,
    veterinario_responsavel VARCHAR(255) NOT NULL,
    status_prenhez status_prenhez NOT NULL
);

CREATE INDEX idx_animal_especie ON animal(especie);
CREATE INDEX idx_inseminacao_matriz_id ON inseminacao(matriz_id);
