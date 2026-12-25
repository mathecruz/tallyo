import { DecimalPipe, NgTemplateOutlet } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { categoryName } from '../../categories';
import { OverviewStore } from '../../overview.store';
import { ToastService } from '../../services/toast.service';
import { RecordFormComponent } from './record-form.component';
import { RecordResponseItem, TallyoApiService } from '../../tallyo-api.service';

const DAY = new Intl.DateTimeFormat('pt-BR', { day: 'numeric', month: 'long' });

@Component({
  selector: 'app-records',
  imports: [DecimalPipe, NgTemplateOutlet, RouterLink, RecordFormComponent],
  templateUrl: './records.component.html',
  styleUrl: './records.component.scss',
})
export class RecordsComponent {
  private readonly api = inject(TallyoApiService);
  private readonly toast = inject(ToastService);
  readonly store = inject(OverviewStore);

  readonly sizes = [10, 20, 30];
  adding = signal(false);
  editing = signal<number | null>(null);
  confirming = signal<number | null>(null);
  deleting = signal(false);

  title = computed(() => {
    const category = this.store.category();
    return category ? categoryName(category) : 'Lançamentos';
  });
  days = computed(() => {
    const days = new Map<string, RecordResponseItem[]>();
    for (const item of this.store.data()?.items ?? []) {
      const date = item.transactionDate;
      days.set(date, [...(days.get(date) ?? []), item]);
    }
    return [...days].map(([date, items]) => ({ name: dayName(date), items }));
  });
  empty = computed(() => {
    const data = this.store.data();
    return data?.totalRecords === 0 && !this.store.category();
  });
  range = computed(() => {
    const total = this.store.data()?.totalRecords ?? 0;
    const first = this.store.page() * this.store.size();
    const last = Math.min(total, first + this.store.size());
    return { first: first + 1, last, total };
  });

  detail(record: RecordResponseItem) {
    return record.transaction === 'IN'
      ? 'Entrada'
      : categoryName(record.category);
  }

  add() {
    this.confirming.set(null);
    this.editing.set(null);
    this.adding.set(true);
    focusLater('app-record-form input');
  }

  cancelAdd() {
    this.adding.set(false);
    focusLater('.add');
  }

  added() {
    this.adding.set(false);
    focusRecords();
    this.store.pick(null);
  }

  edit(id: number, row: HTMLElement) {
    this.adding.set(false);
    this.confirming.set(null);
    this.editing.set(id);
    setTimeout(() => row.querySelector<HTMLElement>('input')?.focus());
  }

  cancelEdit(row: HTMLElement) {
    this.editing.set(null);
    setTimeout(() => row.querySelector<HTMLElement>('.edit')?.focus());
  }

  saved() {
    this.editing.set(null);
    focusRecords();
    this.store.load();
  }

  ask(id: number, row: HTMLElement) {
    this.editing.set(null);
    this.confirming.set(id);
    setTimeout(() => row.querySelector<HTMLElement>('.keep')?.focus());
  }

  keep(row: HTMLElement) {
    this.confirming.set(null);
    setTimeout(() => row.querySelector<HTMLElement>('.remove')?.focus());
  }

  deleteRecord(id: number) {
    this.deleting.set(true);
    this.api.deleteRecord(id).subscribe({
      next: () => {
        this.deleting.set(false);
        this.confirming.set(null);
        focusRecords();
        this.store.load();
      },
      error: () => {
        this.deleting.set(false);
        this.toast.error(
          'O lançamento não foi excluído',
          'Verifique sua conexão e tente de novo.',
        );
      },
    });
  }
}

function focusLater(selector: string) {
  setTimeout(() => document.querySelector<HTMLElement>(selector)?.focus());
}

export function focusRecords() {
  const heading = document.getElementById('records-title');
  const still = matchMedia('(prefers-reduced-motion: reduce)').matches;
  heading?.focus({ preventScroll: true });
  heading?.scrollIntoView({
    behavior: still ? 'auto' : 'smooth',
    block: matchMedia('(max-width: 860px)').matches ? 'start' : 'nearest',
  });
}

function dayName(date: string) {
  const [year, month, day] = date.split('-').map(Number);
  const name = DAY.format(new Date(year, month - 1, day));
  return year === new Date().getFullYear() ? name : `${name} de ${year}`;
}
