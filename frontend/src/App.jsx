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
import { useEffect, useMemo, useState } from 'react';

const speciesOptions = [
  { key: 'bovino', label: 'Bovinos' },
  { key: 'ovino', label: 'Ovinos' },
  { key: 'caprino', label: 'Caprinos' },
];

const matrizes = [
  { id: 1, species: 'bovino', name: 'Matriz Gloria', age_years: 5, previous_births: 2, failed_inseminations: 0, consanguinity_index: 0.08 },
  { id: 2, species: 'bovino', name: 'Matriz Estrela', age_years: 8, previous_births: 4, failed_inseminations: 1, consanguinity_index: 0.12 },
  { id: 3, species: 'ovino', name: 'Matriz Branca', age_years: 4, previous_births: 1, failed_inseminations: 0, consanguinity_index: 0.03 },
  { id: 4, species: 'ovino', name: 'Matriz Lua', age_years: 6, previous_births: 2, failed_inseminations: 2, consanguinity_index: 0.18 },
  { id: 5, species: 'caprino', name: 'Matriz Sombra', age_years: 5, previous_births: 2, failed_inseminations: 1, consanguinity_index: 0.22 },
  { id: 6, species: 'caprino', name: 'Matriz Luar', age_years: 7, previous_births: 3, failed_inseminations: 3, consanguinity_index: 0.42 },
];

const recentReports = [
  { species: 'bovino', title: 'Taxa de prenhez media', value: '78%' },
  { species: 'ovino', title: 'Indice de inseminacao', value: '65%' },
  { species: 'caprino', title: 'Eficiencia de lote', value: '71%' },
];

function App() {
  const [selectedSpecies, setSelectedSpecies] = useState('bovino');
  const [selectedMatriz, setSelectedMatriz] = useState('');
  const [loteSemen, setLoteSemen] = useState('');
  const [prediction, setPrediction] = useState(null);
  const [loading, setLoading] = useState(false);
  const [message, setMessage] = useState('Selecione matriz e lote para avaliacao');

  const filteredMatrizes = useMemo(
    () => matrizes.filter((item) => item.species === selectedSpecies),
    [selectedSpecies]
  );

  const filteredReports = useMemo(
    () => recentReports.filter((report) => report.species === selectedSpecies),
    [selectedSpecies]
  );

  const callPredictionApi = async () => {
    setLoading(true);
    setPrediction(null);
    setMessage('Consultando IA...');

    try {
      const matriz = matrizes.find((item) => item.id === Number(selectedMatriz));
      if (!matriz) {
        throw new Error('Matriz invalida.');
      }

      const response = await fetch('/api/v1/ai/predict-pregnancy', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          species: selectedSpecies,
          age_years: matriz.age_years,
          previous_births: matriz.previous_births,
          failed_inseminations: matriz.failed_inseminations,
          consanguinity_index: matriz.consanguinity_index,
        }),
      });

      if (!response.ok) {
        throw new Error('Erro ao consultar IA');
      }

      const data = await response.json();
      setPrediction(data);
      setMessage('Resultado recebido. Ajuste se necessario.');
    } catch (error) {
      setMessage('Nao foi possivel obter previsao da IA. Tente novamente.');
      setPrediction(null);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    setSelectedMatriz('');
    setLoteSemen('');
    setPrediction(null);
    setMessage('Selecione matriz e lote para avaliacao');
  }, [selectedSpecies]);

  useEffect(() => {
    if (!selectedMatriz || !loteSemen) {
      return;
    }

    const timer = setTimeout(() => {
      callPredictionApi();
    }, 550);

    return () => clearTimeout(timer);
  }, [selectedMatriz, loteSemen]);

  const cardStatus = () => {
    if (!prediction) return { label: 'Aguardando avaliacao', color: 'bg-slate-100 text-slate-700' };
    if (prediction.success_probability > 0.7) {
      return { label: 'Cruzamento de Alto Potencial', color: 'bg-emerald-100 text-emerald-800' };
    }
    if (prediction.success_probability < 0.4) {
      return { label: 'Risco de Rejeicao/Falha', color: 'bg-rose-100 text-rose-800' };
    }
    return { label: 'Probabilidade moderada', color: 'bg-amber-100 text-amber-800' };
  };

  return (
    <div className="min-h-screen bg-slate-50 px-4 py-6 sm:px-6 lg:px-8">
      <header className="mx-auto max-w-4xl">
        <div className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between mb-6">
          <div>
            <p className="text-sm uppercase tracking-[0.3em] text-slate-500">GenoPasto AI</p>
            <h1 className="mt-2 text-3xl font-semibold text-slate-900">Painel de Inseminacao</h1>
          </div>
          <div className="rounded-3xl bg-white p-3 shadow-soft">
            <span className="text-sm text-slate-500">Contexto atual</span>
            <p className="mt-1 font-semibold text-slate-900">{speciesOptions.find((item) => item.key === selectedSpecies).label}</p>
          </div>
        </div>

        <div className="grid gap-3 sm:grid-cols-3">
          {speciesOptions.map((option) => (
            <button
              key={option.key}
              type="button"
              onClick={() => setSelectedSpecies(option.key)}
              className={`rounded-3xl border px-4 py-3 text-left text-sm font-medium transition ${
                selectedSpecies === option.key
                  ? 'border-emerald-500 bg-emerald-50 text-emerald-700'
                  : 'border-slate-200 bg-white text-slate-700 hover:border-slate-400'
              }`}>
              {option.label}
            </button>
          ))}
        </div>
      </header>

      <main className="mx-auto mt-7 grid max-w-4xl gap-6 lg:grid-cols-[1.2fr_0.8fr]">
        <section className="space-y-6">
          <div className="rounded-3xl bg-white p-5 shadow-soft">
            <div className="flex flex-col gap-3 md:flex-row md:items-center md:justify-between">
              <div>
                <h2 className="text-xl font-semibold text-slate-900">Registrar Nova Inseminacao</h2>
                <p className="mt-1 text-sm text-slate-500">Os dados abaixo serao usados para consulta com o servico de IA.</p>
              </div>
              <span className="whitespace-nowrap rounded-full bg-slate-100 px-3 py-1 text-sm text-slate-600">Mobile-first</span>
            </div>

            <form className="mt-6 space-y-5">
              <div className="space-y-2">
                <label htmlFor="matriz" className="text-sm font-medium text-slate-700">Matriz</label>
                <select
                  id="matriz"
                  value={selectedMatriz}
                  onChange={(event) => setSelectedMatriz(event.target.value)}
                  onBlur={() => selectedMatriz && loteSemen && callPredictionApi()}
                  className="w-full rounded-3xl border border-slate-200 bg-slate-50 px-4 py-3 text-slate-900 outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-100">
                  <option value="">Selecione a matriz</option>
                  {filteredMatrizes.map((matriz) => (
                    <option key={matriz.id} value={matriz.id}>{matriz.name}</option>
                  ))}
                </select>
              </div>

              <div className="space-y-2">
                <label htmlFor="lote" className="text-sm font-medium text-slate-700">Lote de Semen</label>
                <input
                  id="lote"
                  type="text"
                  value={loteSemen}
                  onChange={(event) => setLoteSemen(event.target.value)}
                  onBlur={() => selectedMatriz && loteSemen && callPredictionApi()}
                  placeholder="Digite o numero do lote"
                  className="w-full rounded-3xl border border-slate-200 bg-slate-50 px-4 py-3 text-slate-900 outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-100"
                />
              </div>

              <div className="grid gap-4 sm:grid-cols-2">
                <div className="rounded-3xl bg-slate-50 p-4">
                  <p className="text-sm text-slate-500">Status da IA</p>
                  <p className="mt-2 text-lg font-semibold text-slate-900">{loading ? 'Consultando...' : message}</p>
                </div>
                <div className="rounded-3xl bg-slate-50 p-4">
                  <p className="text-sm text-slate-500">Contexto</p>
                  <p className="mt-2 text-lg font-semibold text-slate-900">{filteredMatrizes.length} matrizes</p>
                </div>
              </div>
            </form>

            <div className="mt-6 rounded-3xl border border-slate-200 p-5 shadow-sm">
              <div className={`rounded-3xl p-4 ${cardStatus().color}`}>
                <p className="text-sm font-semibold uppercase tracking-[0.24em]">Previsao</p>
                <div className="mt-3 flex items-end justify-between gap-4">
                  <div>
                    <p className="text-2xl font-semibold">
                      {prediction ? `${Math.round(prediction.success_probability * 100)}%` : '--'}
                    </p>
                    <p className="mt-1 text-sm text-slate-700">{cardStatus().label}</p>
                  </div>
                  <div className="rounded-3xl bg-white px-3 py-2 text-xs font-semibold uppercase tracking-[0.18em] text-slate-700 shadow-sm">
                    {prediction ? 'IA feedback' : 'Aguardando dados'}
                  </div>
                </div>
              </div>

              {prediction && (
                <div className="mt-4 space-y-3 text-sm text-slate-700">
                  <div>
                    <p className="font-semibold">Recomendacao</p>
                    <p>{prediction.recommendation}</p>
                  </div>
                  <div>
                    <p className="font-semibold">Fatores de risco</p>
                    <ul className="list-disc space-y-1 pl-5">
                      {prediction.risk_factors.length > 0 ? (
                        prediction.risk_factors.map((item) => <li key={item}>{item}</li>)
                      ) : (
                        <li>Sem fatores criticos identificados</li>
                      )}
                    </ul>
                  </div>
                </div>
              )}
            </div>
          </div>
        </section>

        <aside className="space-y-6">
          <div className="rounded-3xl bg-white p-5 shadow-soft">
            <h2 className="text-xl font-semibold text-slate-900">Relatorios rapidos</h2>
            <div className="mt-5 space-y-4">
              {filteredReports.map((report) => (
                <div key={report.title} className="rounded-3xl border border-slate-200 p-4">
                  <p className="text-sm text-slate-500">{report.title}</p>
                  <p className="mt-2 text-2xl font-semibold text-slate-900">{report.value}</p>
                </div>
              ))}
            </div>
          </div>

          <div className="rounded-3xl bg-emerald-50 p-5 shadow-soft">
            <h2 className="text-lg font-semibold text-emerald-900">Operador de campo</h2>
            <p className="mt-3 text-sm leading-6 text-emerald-800">
              Utilize esta tela para registrar inseminacoes com agilidade em dispositivos moveis. As acoes estao otimizadas para botoes grandes e leitura rapida.
            </p>
            <div className="mt-4 space-y-3 rounded-3xl bg-white p-4 text-sm text-slate-700">
              <p className="font-semibold">Dicas rapidas</p>
              <ul className="list-disc space-y-1 pl-5">
                <li>Use selecao de matriz antes do lote.</li>
                <li>Espere a consulta da IA antes de confirmar.</li>
                <li>Favor registrar somente dados validos.</li>
              </ul>
            </div>
          </div>
        </aside>
      </main>
    </div>
  );
}

export default App;
