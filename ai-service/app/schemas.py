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
from enum import Enum
from typing import List

from pydantic import BaseModel, Field, validator


class Species(str, Enum):
    bovino = "bovino"
    ovino = "ovino"
    caprino = "caprino"


class PregnancyPredictionRequest(BaseModel):
    species: Species = Field(..., description="Espécie da matriz (bovino, ovino, caprino)")
    age_years: int = Field(..., ge=1, le=20, description="Idade da matriz em anos")
    previous_births: int = Field(..., ge=0, le=20, description="Número de partos anteriores")
    failed_inseminations: int = Field(..., ge=0, le=20, description="Quantidade de inseminações falhas no histórico")
    consanguinity_index: float = Field(
        ..., ge=0.0, le=1.0, description="Índice de consanguinidade estimado entre 0.0 e 1.0"
    )

    @validator("age_years")
    def validate_age(cls, value):
        if value < 1:
            raise ValueError("A idade da matriz deve ser no mínimo 1 ano.")
        return value


class PregnancyPredictionResponse(BaseModel):
    success_probability: float = Field(..., ge=0.0, le=1.0)
    risk_factors: List[str]
    recommendation: str
