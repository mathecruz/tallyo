import { Component, inject, signal } from '@angular/core';
import {
  FormBuilder,
  FormGroup,
  ReactiveFormsModule,
  Validators,
} from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { InputMask } from 'primeng/inputmask';
import { finalize } from 'rxjs';
import { InvalidDirective } from '../../../invalid.directive';
import { TallyoApiService } from '../../../tallyo-api.service';

@Component({
  selector: 'app-sign-up',
  imports: [ReactiveFormsModule, RouterLink, InvalidDirective, InputMask],
  templateUrl: './sign-up.component.html',
  styleUrl: './sign-up.component.scss',
})
export class SignUpComponent {
  formBuilder = inject(FormBuilder);
  submitting = signal(false);
  failure = signal('');
  form: FormGroup = this.formBuilder.group({
    email: ['', [Validators.email, Validators.required]],
    password: [
      '',
      [Validators.minLength(8), Validators.maxLength(32), Validators.required],
    ],
    firstName: ['', [Validators.required, Validators.minLength(1)]],
    lastName: ['', [Validators.required, Validators.minLength(1)]],
    phoneNumber: ['', [Validators.required]],
  });

  constructor(
    private readonly tallyoApiService: TallyoApiService,
    private readonly router: Router,
  ) {}

  invalid(name: string) {
    const control = this.form.get(name)!;
    return control.invalid && control.touched;
  }

  onSubmit() {
    if (this.submitting()) {
      return;
    }

    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }

    this.failure.set('');
    this.submitting.set(true);
    this.tallyoApiService
      .signUp(this.form.value)
      .pipe(finalize(() => this.submitting.set(false)))
      .subscribe({
        next: () => this.router.navigate(['/registered']),
        error: (err) =>
          this.failure.set(
            err.error?.message ??
              'Não foi possível criar a conta. Tente de novo em instantes.',
          ),
      });
  }
}
