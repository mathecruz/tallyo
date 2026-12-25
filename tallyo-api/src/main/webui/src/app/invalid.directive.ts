import { Directive, ElementRef, effect, inject, input } from '@angular/core';

/** Marks a field, or the input inside a PrimeNG field, as invalid and links it to its message. */
@Directive({ selector: '[appInvalid]' })
export class InvalidDirective {
  private readonly host: HTMLElement = inject(ElementRef).nativeElement;
  appInvalid = input.required<boolean>();
  message = input.required<string>();

  constructor() {
    effect(() => {
      const field = this.host.matches('input')
        ? this.host
        : this.host.querySelector('input');
      field?.setAttribute('aria-invalid', String(this.appInvalid()));
      field?.setAttribute('aria-describedby', this.message());
    });
  }
}
