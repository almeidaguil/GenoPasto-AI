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
from fastapi import FastAPI, HTTPException, Request
from fastapi.responses import JSONResponse
from starlette.concurrency import run_in_threadpool

from .model import AIPregnancyModel
from .schemas import PregnancyPredictionRequest, PregnancyPredictionResponse

app = FastAPI(
    title="GenoPasto AI Service",
    version="0.1.0",
    description="Serviço FastAPI para previsão de prenhez em inseminação de bovinos, ovinos e caprinos.",
)

model = AIPregnancyModel()


@app.exception_handler(Exception)
async def global_exception_handler(request: Request, exc: Exception):
    if isinstance(exc, HTTPException):
        return JSONResponse(status_code=exc.status_code, content={"detail": exc.detail})
    return JSONResponse(
        status_code=500,
        content={"detail": "Erro interno no serviço de IA. Tente novamente mais tarde."},
    )


@app.post(
    "/api/v1/ai/predict-pregnancy",
    response_model=PregnancyPredictionResponse,
    summary="Previsão de prenhez para inseminação",
)
async def predict_pregnancy(request_data: PregnancyPredictionRequest):
    try:
        result = await run_in_threadpool(model.predict, request_data)
        return PregnancyPredictionResponse(**result)
    except HTTPException:
        raise
    except Exception as error:
        raise HTTPException(
            status_code=500,
            detail="Falha ao processar a previsão. Verifique os dados e tente novamente.",
        ) from error
