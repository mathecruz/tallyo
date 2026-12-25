import { Component, inject, signal } from '@angular/core';
import {
  FormBuilder,
  FormControl,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { DatePipe } from '@angular/common';
import { InputMask } from 'primeng/inputmask';
import { finalize } from 'rxjs';
import { InvalidDirective } from '../../invalid.directive';
import { ToastService } from '../../services/toast.service';
import {
  PhoneVerificationResponse,
  TallyoApiService,
  UserInfo,
} from '../../tallyo-api.service';

@Component({
  selector: 'app-user-config',
  imports: [DatePipe, InputMask, InvalidDirective, ReactiveFormsModule],
  templateUrl: './user-config.component.html',
  styleUrl: './user-config.component.scss',
})
export class UserConfigComponent {
  private readonly formBuilder = inject(FormBuilder);
  private readonly tallyoApiService = inject(TallyoApiService);
  private readonly toast = inject(ToastService);

  loaded = signal(false);
  saving = signal(false);
  pendingPhoneNumber = signal<string | null>(null);
  verification = signal<PhoneVerificationResponse | null>(null);
  requestingCode = signal(false);
  form = this.formBuilder.group({
    email: new FormControl({ value: '', disabled: true }),
    firstName: new FormControl({ value: '', disabled: true }),
    phoneNumber: ['', Validators.required],
    lastName: new FormControl({ value: '', disabled: true }),
  });

  constructor() {
    this.tallyoApiService.userInfo().subscribe({
      next: (user) => {
        this.show(user);
        this.loaded.set(true);
      },
      error: () =>
        this.toast.error(
          'Não foi possível carregar seus dados',
          'Atualize a página para tentar de novo.',
        ),
    });
  }

  private show(user: UserInfo) {
    this.form.patchValue({
      email: user.email,
      firstName: user.firstName,
      lastName: user.lastName,
      phoneNumber: user.pendingPhoneNumber ?? user.phoneNumber,
    });
    this.pendingPhoneNumber.set(user.pendingPhoneNumber);
    this.verification.set(null);
  }

  requestCode() {
    this.requestingCode.set(true);
    this.tallyoApiService
      .startPhoneVerification()
      .pipe(finalize(() => this.requestingCode.set(false)))
      .subscribe({
        next: (verification) => this.verification.set(verification),
        error: (err) =>
          this.toast.error(
            'O código não foi gerado',
            err.error?.message ?? 'Verifique sua conexão e tente de novo.',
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
        next: (user) => {
          this.show(user);
          this.toast.success(
            'Tudo certo',
            user.pendingPhoneNumber
              ? 'Falta confirmar o telefone pelo WhatsApp.'
              : 'Seu telefone foi salvo.',
          );
        },
        error: (err) =>
          this.toast.error(
            'O telefone não foi salvo',
            err.error?.message ?? 'Verifique sua conexão e tente de novo.',
          ),
      });
  }
}
