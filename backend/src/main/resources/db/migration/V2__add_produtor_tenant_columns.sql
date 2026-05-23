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

ALTER TABLE animal
    ADD COLUMN produtor_id BIGINT NOT NULL REFERENCES produtor(id) ON DELETE RESTRICT;

ALTER TABLE inseminacao
    ADD COLUMN produtor_id BIGINT NOT NULL REFERENCES produtor(id) ON DELETE RESTRICT;

CREATE INDEX idx_animal_produtor_id ON animal(produtor_id);
CREATE INDEX idx_inseminacao_produtor_id ON inseminacao(produtor_id);
