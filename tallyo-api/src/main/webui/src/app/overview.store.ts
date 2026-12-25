import { Injectable, computed, inject, signal } from '@angular/core';
import { Subscription } from 'rxjs';
import { RecordPageResponse, TallyoApiService } from './tallyo-api.service';

const HIDDEN_KEY = 'tallyo:hidden-amounts';

@Injectable()
export class OverviewStore {
  private readonly api = inject(TallyoApiService);
  private request?: Subscription;

  data = signal<RecordPageResponse | null>(null);
  failed = signal(false);
  loading = signal(false);
  page = signal(0);
  size = signal(10);
  category = signal<string | null>(null);
  hidden = signal(localStorage.getItem(HIDDEN_KEY) === 'true');

  balance = computed(
    () => (this.data()?.totalIn ?? 0) - (this.data()?.totalExpenses ?? 0),
  );
  slices = computed(
    () =>
      this.data()?.expensesByCategory.map(({ category, total }) => ({
        key: category ?? 'NONE',
        value: total,
      })) ?? null,
  );

  load() {
    this.request?.unsubscribe();
    this.loading.set(true);
    this.failed.set(false);
    this.request = this.api
      .getRecords(this.page(), this.size(), this.category())
      .subscribe({
        next: (body) => {
          if (body.items.length === 0 && this.page() > 0) {
            this.goTo(this.page() - 1);
            return;
          }
          if (body.totalRecords === 0 && this.category()) {
            this.pick(null);
            return;
          }
          this.data.set(body);
          this.loading.set(false);
        },
        error: () => {
          this.failed.set(true);
          this.loading.set(false);
        },
      });
  }

  goTo(page: number) {
    this.page.set(page);
    this.load();
  }

  resize(size: number) {
    this.size.set(size);
    this.goTo(0);
  }

  pick(category: string | null) {
    this.category.set(category);
    this.goTo(0);
  }

  toggleHidden() {
    this.hidden.update((hidden) => !hidden);
    localStorage.setItem(HIDDEN_KEY, String(this.hidden()));
  }
}
