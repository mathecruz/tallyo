import { Component, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { formatCurrency } from '@angular/common';
import { NavigationEnd, Router, RouterModule } from '@angular/router';
import { filter, map, startWith } from 'rxjs';
import { focusRecords } from '../../components/records/records.component';
import { PromenadeComponent } from '../../components/promenade/promenade.component';
import { OverviewStore } from '../../overview.store';
import { ToastService } from '../../services/toast.service';
import { TallyoApiService } from '../../tallyo-api.service';

@Component({
  selector: 'app-home',
  imports: [RouterModule, PromenadeComponent],
  providers: [OverviewStore],
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss',
})
export class HomeComponent {
  private readonly router = inject(Router);
  private readonly tallyoApiService = inject(TallyoApiService);
  private readonly toast = inject(ToastService);
  readonly store = inject(OverviewStore);

  readonly away = toSignal(
    this.router.events.pipe(
      filter((event) => event instanceof NavigationEnd),
      startWith(null),
      map(() => this.router.url.startsWith('/home/user-configs')),
    ),
    { initialValue: false },
  );

  constructor() {
    this.store.load();
  }

  money(value: number | undefined) {
    if (this.store.hidden()) {
      return 'R$ ••••';
    }
    return this.store.data()
      ? formatCurrency(value ?? 0, 'pt-BR', 'R$', 'BRL')
      : this.store.failed()
        ? '—'
        : 'R$ …';
  }

  onPick(category: string) {
    const opening = this.store.category() !== category;
    this.store.pick(opening ? category : null);
    if (opening && matchMedia('(max-width: 860px)').matches) {
      focusRecords();
    }
    if (this.away()) {
      this.router.navigate(['/home']);
    }
  }

  onLogout() {
    this.tallyoApiService.logout().subscribe({
      next: () => this.router.navigate(['/']),
      error: () =>
        this.toast.error(
          'Você ainda não saiu',
          'Verifique sua conexão e tente de novo.',
        ),
    });
  }
}
