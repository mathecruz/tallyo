import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { tallyoLocalStorageKey } from '../../../constants';
import { InvalidDirective } from '../../../invalid.directive';
import { TallyoApiService } from '../../../tallyo-api.service';

@Component({
  selector: 'app-sign-in',
  imports: [ReactiveFormsModule, RouterLink, InvalidDirective],
  templateUrl: './sign-in.component.html',
  styleUrl: './sign-in.component.scss',
})
export class SignInComponent {
  private formBuilder = inject(FormBuilder);
  submitting = signal(false);
  failure = signal('');

  constructor(
    private readonly tallyoApiService: TallyoApiService,
    private readonly router: Router,
  ) {}

  form = this.formBuilder.group({
    email: ['', [Validators.email, Validators.required]],
    password: ['', [Validators.minLength(6), Validators.required]],
  });

  invalid(name: 'email' | 'password') {
    const control = this.form.controls[name];
    return control.invalid && control.touched;
  }

  onSubmit() {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.failure.set('');
    this.submitting.set(true);
    this.tallyoApiService
      .signIn(this.form.value)
      .pipe(finalize(() => this.submitting.set(false)))
      .subscribe({
        next: (value) => {
          localStorage.setItem(tallyoLocalStorageKey, JSON.stringify(value));
          this.router.navigate(['/home']);
        },
        error: (err) =>
          this.failure.set(
            err.status === 429
              ? err.error.message
              : 'Não foi possível entrar. Confira o e-mail e a senha e tente de novo.',
          ),
      });
  }
}
