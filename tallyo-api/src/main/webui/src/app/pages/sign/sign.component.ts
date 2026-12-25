import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { PromenadeComponent } from '../../components/promenade/promenade.component';

@Component({
  selector: 'app-sign',
  imports: [RouterOutlet, PromenadeComponent],
  templateUrl: './sign.component.html',
  styleUrl: './sign.component.scss',
})
export class SignComponent {}
