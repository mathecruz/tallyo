import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';

@Component({
  selector: 'app-registered',
  imports: [RouterLink],
  templateUrl: './registered.component.html',
  styleUrl: './registered.component.scss',
})
export class RegisteredComponent implements OnInit, OnDestroy {
  time = signal(3);
  router = inject(Router);
  private interval?: ReturnType<typeof setInterval>;

  ngOnInit(): void {
    this.interval = setInterval(() => {
      if (this.time() === 1) {
        clearInterval(this.interval);
        this.router.navigate(['']);
      } else {
        this.time.update((value) => value - 1);
      }
    }, 1000);
  }

  ngOnDestroy(): void {
    clearInterval(this.interval);
  }
}
