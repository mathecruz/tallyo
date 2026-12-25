const CATEGORY_NAMES: Record<string, string> = {
  FIXED_COSTS: 'Custos fixos',
  COMFORT: 'Conforto',
  PLEASURES: 'Prazeres',
  GOALS: 'Metas',
  FINANCIAL_FREEDOM: 'Liberdade financeira',
  KNOWLEDGE: 'Conhecimento',
  GENERAL: 'Geral',
  NONE: 'Sem categoria',
};

export const categoryName = (category: string | null) =>
  CATEGORY_NAMES[category ?? 'NONE'] ?? 'Sem categoria';
