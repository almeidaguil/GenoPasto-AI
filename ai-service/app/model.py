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
import numpy as np
from sklearn.ensemble import RandomForestClassifier
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import OneHotEncoder, StandardScaler
from sklearn.compose import ColumnTransformer

from .schemas import PregnancyPredictionRequest


class AIPregnancyModel:
    def __init__(self) -> None:
        self.pipeline = self._build_pipeline()
        self._train_mock_model()

    def _build_pipeline(self):
        categorical_features = ["species"]
        numeric_features = ["age_years", "previous_births", "failed_inseminations", "consanguinity_index"]

        categorical_transformer = OneHotEncoder(handle_unknown="ignore")
        numeric_transformer = StandardScaler()

        preprocessor = ColumnTransformer(
            transformers=[
                ("cat", categorical_transformer, categorical_features),
                ("num", numeric_transformer, numeric_features),
            ]
        )

        return Pipeline(
            steps=[
                ("preprocessor", preprocessor),
                ("classifier", RandomForestClassifier(n_estimators=100, random_state=42)),
            ]
        )

    def _train_mock_model(self) -> None:
        data = [
            ["bovino", 3, 1, 0, 0.05],
            ["bovino", 6, 3, 2, 0.15],
            ["bovino", 10, 5, 4, 0.45],
            ["ovino", 2, 0, 0, 0.02],
            ["ovino", 5, 2, 1, 0.12],
            ["ovino", 8, 4, 3, 0.35],
            ["caprino", 4, 1, 1, 0.08],
            ["caprino", 7, 3, 2, 0.55],
            ["caprino", 11, 6, 5, 0.65],
            ["bovino", 7, 4, 4, 0.25],
            ["ovino", 9, 5, 3, 0.48],
            ["caprino", 5, 2, 0, 0.10],
            ["bovino", 2, 0, 0, 0.01],
            ["ovino", 6, 3, 1, 0.30],
            ["caprino", 9, 5, 4, 0.72],
        ]
        labels = [1, 1, 0, 1, 1, 0, 1, 0, 0, 0, 0, 1, 1, 0, 0]

        X = np.array(data)
        y = np.array(labels)
        self.pipeline.fit(X, y)

    def predict(self, request: PregnancyPredictionRequest) -> dict:
        input_data = [
            [
                request.species.value,
                request.age_years,
                request.previous_births,
                request.failed_inseminations,
                request.consanguinity_index,
            ]
        ]
        probability = float(self.pipeline.predict_proba(input_data)[0, 1])
        risk_factors = self._build_risk_factors(request)
        recommendation = self._build_recommendation(probability, risk_factors)

        return {
            "success_probability": round(probability, 2),
            "risk_factors": risk_factors,
            "recommendation": recommendation,
        }

    def _build_risk_factors(self, request: PregnancyPredictionRequest) -> list[str]:
        factors = []
        if request.consanguinity_index >= 0.40:
            factors.append("Alta consanguinidade")
        if request.age_years >= 9:
            factors.append("Idade avançada da matriz")
        if request.failed_inseminations >= 3:
            factors.append("Histórico de inseminações falhas")
        if request.previous_births == 0 and request.age_years > 6:
            factors.append("Matriz primípara com idade elevada")
        return factors

    def _build_recommendation(self, probability: float, risk_factors: list[str]) -> str:
        if probability >= 0.70 and not risk_factors:
            return "Procedimento recomendado"
        if probability >= 0.60:
            return "Procedimento recomendado com ressalvas"
        if probability >= 0.40:
            return "Procedimento com cautela e avaliação adicional"
        return "Procedimento não recomendado sem intervenção adicional"
