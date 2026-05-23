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
import {
  CartesianGrid,
  Line,
  LineChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';

const speciesOptions = [
  { key: 'bovino', label: 'Bovinos' },
  { key: 'ovino', label: 'Ovinos' },
  { key: 'caprino', label: 'Caprinos' },
];

const reportSpeciesOptions = [
  { key: 'todas', label: 'Todas' },
  ...speciesOptions,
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

const pregnancyPerformance = [
  { month: '2026-01', species: 'bovino', total: 42, pregnant: 31 },
  { month: '2026-02', species: 'bovino', total: 48, pregnant: 36 },
  { month: '2026-03', species: 'bovino', total: 45, pregnant: 35 },
  { month: '2026-04', species: 'bovino', total: 52, pregnant: 43 },
  { month: '2026-05', species: 'bovino', total: 38, pregnant: 30 },
  { month: '2026-01', species: 'ovino', total: 27, pregnant: 18 },
  { month: '2026-02', species: 'ovino', total: 31, pregnant: 21 },
  { month: '2026-03', species: 'ovino', total: 29, pregnant: 20 },
  { month: '2026-04', species: 'ovino', total: 34, pregnant: 25 },
  { month: '2026-05', species: 'ovino', total: 24, pregnant: 17 },
  { month: '2026-01', species: 'caprino', total: 19, pregnant: 13 },
  { month: '2026-02', species: 'caprino', total: 22, pregnant: 15 },
  { month: '2026-03', species: 'caprino', total: 21, pregnant: 16 },
  { month: '2026-04', species: 'caprino', total: 26, pregnant: 20 },
  { month: '2026-05', species: 'caprino', total: 20, pregnant: 15 },
];

const monthFormatter = new Intl.DateTimeFormat('pt-BR', {
  month: 'short',
  timeZone: 'UTC',
});

function formatMonth(month) {
  const [year, monthNumber] = month.split('-').map(Number);
  return `${monthFormatter.format(new Date(Date.UTC(year, monthNumber - 1, 1)))} ${year}`;
}

function formatPercent(value) {
  return `${value.toFixed(1).replace('.', ',')}%`;
}

function buildCsv(rows) {
  const headers = ['Mes', 'Especie', 'Inseminacoes', 'Prenhez confirmada', 'Taxa de prenhez'];
  const body = rows.map((row) => [
    formatMonth(row.month),
    speciesOptions.find((option) => option.key === row.species)?.label ?? row.species,
    row.total,
    row.pregnant,
    formatPercent(row.pregnancyRate),
  ]);

  return [headers, ...body]
    .map((line) => line.map((cell) => `"${String(cell).replaceAll('"', '""')}"`).join(';'))
    .join('\n');
}

function App() {
  const [activePage, setActivePage] = useState('inseminacao');

  return (
    <div className="min-h-screen bg-slate-50 px-4 py-6 sm:px-6 lg:px-8">
      <header className="mx-auto max-w-6xl">
        <div className="mb-6 flex flex-col gap-4 md:flex-row md:items-center md:justify-between">
          <div>
            <p className="text-sm uppercase tracking-[0.3em] text-slate-500">GenoPasto AI</p>
            <h1 className="mt-2 text-3xl font-semibold text-slate-900">
              {activePage === 'relatorios' ? 'Relatorios e Desempenho' : 'Painel de Inseminacao'}
            </h1>
          </div>
          <nav className="flex w-full gap-2 rounded-lg border border-slate-200 bg-white p-1 shadow-soft md:w-auto">
            <button
              type="button"
              onClick={() => setActivePage('inseminacao')}
              className={`min-h-11 flex-1 rounded-md px-4 text-sm font-semibold transition md:flex-none ${
                activePage === 'inseminacao'
                  ? 'bg-emerald-600 text-white'
                  : 'text-slate-700 hover:bg-slate-100'
              }`}>
              Inseminacao
            </button>
            <button
              type="button"
              onClick={() => setActivePage('relatorios')}
              className={`min-h-11 flex-1 rounded-md px-4 text-sm font-semibold transition md:flex-none ${
                activePage === 'relatorios'
                  ? 'bg-emerald-600 text-white'
                  : 'text-slate-700 hover:bg-slate-100'
              }`}>
              Relatorios
            </button>
          </nav>
        </div>
      </header>

      {activePage === 'relatorios' ? <ReportsPage /> : <InseminationPage />}
    </div>
  );
}

function InseminationPage() {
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
      return undefined;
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
    <>
      <section className="mx-auto max-w-6xl">
        <div className="grid gap-3 sm:grid-cols-3">
          {speciesOptions.map((option) => (
            <button
              key={option.key}
              type="button"
              onClick={() => setSelectedSpecies(option.key)}
              className={`rounded-lg border px-4 py-3 text-left text-sm font-medium transition ${
                selectedSpecies === option.key
                  ? 'border-emerald-500 bg-emerald-50 text-emerald-700'
                  : 'border-slate-200 bg-white text-slate-700 hover:border-slate-400'
              }`}>
              {option.label}
            </button>
          ))}
        </div>
      </section>

      <main className="mx-auto mt-7 grid max-w-6xl gap-6 lg:grid-cols-[1.2fr_0.8fr]">
        <section className="space-y-6">
          <div className="rounded-lg bg-white p-5 shadow-soft">
            <div className="flex flex-col gap-3 md:flex-row md:items-center md:justify-between">
              <div>
                <h2 className="text-xl font-semibold text-slate-900">Registrar Nova Inseminacao</h2>
                <p className="mt-1 text-sm text-slate-500">Os dados abaixo serao usados para consulta com o servico de IA.</p>
              </div>
              <span className="whitespace-nowrap rounded-md bg-slate-100 px-3 py-1 text-sm text-slate-600">Mobile-first</span>
            </div>

            <form className="mt-6 space-y-5">
              <div className="space-y-2">
                <label htmlFor="matriz" className="text-sm font-medium text-slate-700">Matriz</label>
                <select
                  id="matriz"
                  value={selectedMatriz}
                  onChange={(event) => setSelectedMatriz(event.target.value)}
                  onBlur={() => selectedMatriz && loteSemen && callPredictionApi()}
                  className="w-full rounded-lg border border-slate-200 bg-slate-50 px-4 py-3 text-slate-900 outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-100">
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
                  className="w-full rounded-lg border border-slate-200 bg-slate-50 px-4 py-3 text-slate-900 outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-100"
                />
              </div>

              <div className="grid gap-4 sm:grid-cols-2">
                <div className="rounded-lg bg-slate-50 p-4">
                  <p className="text-sm text-slate-500">Status da IA</p>
                  <p className="mt-2 text-lg font-semibold text-slate-900">{loading ? 'Consultando...' : message}</p>
                </div>
                <div className="rounded-lg bg-slate-50 p-4">
                  <p className="text-sm text-slate-500">Contexto</p>
                  <p className="mt-2 text-lg font-semibold text-slate-900">{filteredMatrizes.length} matrizes</p>
                </div>
              </div>
            </form>

            <div className="mt-6 rounded-lg border border-slate-200 p-5 shadow-sm">
              <div className={`rounded-lg p-4 ${cardStatus().color}`}>
                <p className="text-sm font-semibold uppercase tracking-[0.24em]">Previsao</p>
                <div className="mt-3 flex items-end justify-between gap-4">
                  <div>
                    <p className="text-2xl font-semibold">
                      {prediction ? `${Math.round(prediction.success_probability * 100)}%` : '--'}
                    </p>
                    <p className="mt-1 text-sm text-slate-700">{cardStatus().label}</p>
                  </div>
                  <div className="rounded-md bg-white px-3 py-2 text-xs font-semibold uppercase tracking-[0.18em] text-slate-700 shadow-sm">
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
          <div className="rounded-lg bg-white p-5 shadow-soft">
            <h2 className="text-xl font-semibold text-slate-900">Relatorios rapidos</h2>
            <div className="mt-5 space-y-4">
              {filteredReports.map((report) => (
                <div key={report.title} className="rounded-lg border border-slate-200 p-4">
                  <p className="text-sm text-slate-500">{report.title}</p>
                  <p className="mt-2 text-2xl font-semibold text-slate-900">{report.value}</p>
                </div>
              ))}
            </div>
          </div>

          <div className="rounded-lg bg-emerald-50 p-5 shadow-soft">
            <h2 className="text-lg font-semibold text-emerald-900">Operador de campo</h2>
            <p className="mt-3 text-sm leading-6 text-emerald-800">
              Utilize esta tela para registrar inseminacoes com agilidade em dispositivos moveis.
            </p>
          </div>
        </aside>
      </main>
    </>
  );
}

function ReportsPage() {
  const [selectedSpecies, setSelectedSpecies] = useState('todas');
  const [startMonth, setStartMonth] = useState('2026-01');
  const [endMonth, setEndMonth] = useState('2026-05');

  const filteredRows = useMemo(() => {
    return pregnancyPerformance
      .filter((row) => selectedSpecies === 'todas' || row.species === selectedSpecies)
      .filter((row) => row.month >= startMonth && row.month <= endMonth)
      .map((row) => ({
        ...row,
        pregnancyRate: row.total === 0 ? 0 : (row.pregnant / row.total) * 100,
      }))
      .sort((left, right) => left.month.localeCompare(right.month) || left.species.localeCompare(right.species));
  }, [endMonth, selectedSpecies, startMonth]);

  const chartData = useMemo(() => {
    const grouped = new Map();

    filteredRows.forEach((row) => {
      const current = grouped.get(row.month) ?? { month: row.month, total: 0, pregnant: 0 };
      current.total += row.total;
      current.pregnant += row.pregnant;
      grouped.set(row.month, current);
    });

    return Array.from(grouped.values()).map((row) => ({
      month: formatMonth(row.month),
      taxaPrenhez: row.total === 0 ? 0 : Number(((row.pregnant / row.total) * 100).toFixed(1)),
    }));
  }, [filteredRows]);

  const summary = useMemo(() => {
    const total = filteredRows.reduce((sum, row) => sum + row.total, 0);
    const pregnant = filteredRows.reduce((sum, row) => sum + row.pregnant, 0);
    const rate = total === 0 ? 0 : (pregnant / total) * 100;
    return { total, pregnant, rate };
  }, [filteredRows]);

  const exportCsv = () => {
    const csv = buildCsv(filteredRows);
    const blob = new Blob([`\uFEFF${csv}`], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `relatorio-prenhez-${startMonth}-${endMonth}.csv`;
    link.click();
    URL.revokeObjectURL(url);
  };

  return (
    <main className="mx-auto max-w-6xl space-y-6">
      <section className="grid gap-4 lg:grid-cols-[1fr_auto] lg:items-end">
        <div className="grid gap-3 sm:grid-cols-3">
          <label className="space-y-2">
            <span className="text-sm font-medium text-slate-700">Periodo inicial</span>
            <input
              type="month"
              value={startMonth}
              max={endMonth}
              onChange={(event) => setStartMonth(event.target.value)}
              className="w-full rounded-lg border border-slate-200 bg-white px-3 py-3 text-slate-900 outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-100"
            />
          </label>
          <label className="space-y-2">
            <span className="text-sm font-medium text-slate-700">Periodo final</span>
            <input
              type="month"
              value={endMonth}
              min={startMonth}
              onChange={(event) => setEndMonth(event.target.value)}
              className="w-full rounded-lg border border-slate-200 bg-white px-3 py-3 text-slate-900 outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-100"
            />
          </label>
          <label className="space-y-2">
            <span className="text-sm font-medium text-slate-700">Especie</span>
            <select
              value={selectedSpecies}
              onChange={(event) => setSelectedSpecies(event.target.value)}
              className="w-full rounded-lg border border-slate-200 bg-white px-3 py-3 text-slate-900 outline-none focus:border-emerald-500 focus:ring-2 focus:ring-emerald-100">
              {reportSpeciesOptions.map((option) => (
                <option key={option.key} value={option.key}>{option.label}</option>
              ))}
            </select>
          </label>
        </div>
        <button
          type="button"
          onClick={exportCsv}
          disabled={filteredRows.length === 0}
          className="min-h-12 rounded-lg bg-emerald-600 px-5 text-sm font-semibold text-white shadow-soft transition hover:bg-emerald-700 disabled:cursor-not-allowed disabled:bg-slate-300">
          Exportar CSV
        </button>
      </section>

      <section className="grid gap-4 md:grid-cols-3">
        <MetricCard label="Inseminacoes" value={summary.total.toString()} />
        <MetricCard label="Prenhez confirmada" value={summary.pregnant.toString()} />
        <MetricCard label="Taxa de prenhez" value={formatPercent(summary.rate)} />
      </section>

      <section className="rounded-lg bg-white p-5 shadow-soft">
        <div className="mb-5 flex flex-col gap-2 md:flex-row md:items-center md:justify-between">
          <h2 className="text-xl font-semibold text-slate-900">Evolucao mensal da prenhez</h2>
          <span className="text-sm text-slate-500">{filteredRows.length} linhas filtradas</span>
        </div>
        <div className="h-72 w-full">
          <ResponsiveContainer width="100%" height="100%">
            <LineChart data={chartData} margin={{ left: -16, right: 16, top: 12, bottom: 8 }}>
              <CartesianGrid stroke="#e2e8f0" strokeDasharray="3 3" />
              <XAxis dataKey="month" tick={{ fill: '#475569', fontSize: 12 }} />
              <YAxis
                domain={[0, 100]}
                tick={{ fill: '#475569', fontSize: 12 }}
                tickFormatter={(value) => `${value}%`}
              />
              <Tooltip formatter={(value) => [`${value}%`, 'Taxa de prenhez']} />
              <Line
                type="monotone"
                dataKey="taxaPrenhez"
                stroke="#059669"
                strokeWidth={3}
                dot={{ r: 4, strokeWidth: 2, fill: '#ffffff' }}
                activeDot={{ r: 6 }}
              />
            </LineChart>
          </ResponsiveContainer>
        </div>
      </section>

      <section className="overflow-hidden rounded-lg bg-white shadow-soft">
        <div className="overflow-x-auto">
          <table className="min-w-full divide-y divide-slate-200 text-sm">
            <thead className="bg-slate-100 text-left text-slate-700">
              <tr>
                <th className="px-4 py-3 font-semibold">Mes</th>
                <th className="px-4 py-3 font-semibold">Especie</th>
                <th className="px-4 py-3 font-semibold">Inseminacoes</th>
                <th className="px-4 py-3 font-semibold">Prenhez</th>
                <th className="px-4 py-3 font-semibold">Taxa</th>
              </tr>
            </thead>
            <tbody className="divide-y divide-slate-100">
              {filteredRows.map((row) => (
                <tr key={`${row.month}-${row.species}`} className="text-slate-700">
                  <td className="px-4 py-3">{formatMonth(row.month)}</td>
                  <td className="px-4 py-3">{speciesOptions.find((option) => option.key === row.species)?.label}</td>
                  <td className="px-4 py-3">{row.total}</td>
                  <td className="px-4 py-3">{row.pregnant}</td>
                  <td className="px-4 py-3 font-semibold text-slate-900">{formatPercent(row.pregnancyRate)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </main>
  );
}

function MetricCard({ label, value }) {
  return (
    <div className="rounded-lg bg-white p-5 shadow-soft">
      <p className="text-sm text-slate-500">{label}</p>
      <p className="mt-2 text-3xl font-semibold text-slate-900">{value}</p>
    </div>
  );
}

export default App;
