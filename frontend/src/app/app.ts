import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {
  private readonly router = inject(Router);
  readonly auth = inject(AuthService);

  constructor() {
    // powrót od dostawcy tożsamości: przejdź na stronę, z której rozpoczęto logowanie
    this.auth.zaladowany().then((s) => {
      const powrot = this.auth.pobierzPowrot();
      if (s.uzytkownik && powrot) this.router.navigateByUrl(powrot);
    });
  }

  wyloguj(): void {
    this.auth.wyloguj().subscribe((przekierowanie) => {
      if (przekierowanie) {
        window.location.href = przekierowanie; // dostawca wróci na /logowanie
      } else {
        this.router.navigate(['/logowanie']);
      }
    });
  }
}
