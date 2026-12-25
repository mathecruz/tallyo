import { Component, inject, signal } from '@angular/core';
import {
  FormBuilder,
  FormControl,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { InputMask } from 'primeng/inputmask';
import { finalize } from 'rxjs';
import { InvalidDirective } from '../../invalid.directive';
import { ToastService } from '../../services/toast.service';
import { TallyoApiService } from '../../tallyo-api.service';

@Component({
  selector: 'app-user-config',
  imports: [InputMask, InvalidDirective, ReactiveFormsModule],
  templateUrl: './user-config.component.html',
  styleUrl: './user-config.component.scss',
})
export class UserConfigComponent {
  private readonly formBuilder = inject(FormBuilder);
  private readonly tallyoApiService = inject(TallyoApiService);
  private readonly toast = inject(ToastService);

  loaded = signal(false);
  saving = signal(false);
  form = this.formBuilder.group({
    email: new FormControl({ value: '', disabled: true }),
    firstName: new FormControl({ value: '', disabled: true }),
    phoneNumber: ['', Validators.required],
    lastName: new FormControl({ value: '', disabled: true }),
  });

  constructor() {
    this.tallyoApiService.userInfo().subscribe({
      next: (response: any) => {
        this.form.patchValue({
          email: response.email,
          firstName: response.firstName,
          lastName: response.lastName,
          phoneNumber: response.phoneNumber,
        });
        this.loaded.set(true);
      },
      error: () =>
        this.toast.error(
          'Não foi possível carregar seus dados',
          'Atualize a página para tentar de novo.',
        ),
    });
  }

  update() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    const { firstName, lastName, email, phoneNumber } = this.form.getRawValue();

    this.saving.set(true);
    this.tallyoApiService
      .updateUser({
        id: '',
        firstName: firstName || '',
        lastName: lastName || '',
        email: email || '',
        phoneNumber: phoneNumber || '',
      })
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () =>
          this.toast.success('Tudo certo', 'Seu telefone foi atualizado.'),
        error: () =>
          this.toast.error(
            'O telefone não foi salvo',
            'Verifique sua conexão e tente de novo.',
          ),
      });
  }
}
