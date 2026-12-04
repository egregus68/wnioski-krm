import { Component, OnInit, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService, Dostawca } from '../core/auth.service';
import { peselValidator } from '../core/pesel';

@Component({
  selector: 'app-logowanie',
  imports: [ReactiveFormsModule],
  templateUrl: './logowanie.html',
  styleUrl: './logowanie.scss',
})
export class Logowanie implements OnInit {
  private readonly router = inject(Router);
  readonly auth = inject(AuthService);

  /** Parametry z adresu: ?powrot=/wnioski&blad=1&wygasla=1 */
  readonly powrot = input<string>();
  readonly blad = input<string>();
  readonly wygasla = input<string>();

  readonly bladTestowy = signal<string | null>(null);
  readonly wysylanie = signal(false);

  readonly testowy = inject(FormBuilder).nonNullable.group({
    imiona: ['Jan', [Validators.required, Validators.maxLength(100)]],
    nazwisko: ['Kowalski', [Validators.required, Validators.maxLength(100)]],
    pesel: ['44051401359', [Validators.required, peselValidator]],
  });

  async ngOnInit(): Promise<void> {
    const stan = await this.auth.zaladowany();
    if (stan.uzytkownik) this.przejdzDalej();
  }

  zalogujPrzez(d: Dostawca): void {
    this.auth.zalogujPrzez(d, this.cel());
  }

  zalogujTestowo(): void {
    this.testowy.markAllAsTouched();
    if (this.testowy.invalid) return;
    this.wysylanie.set(true);
    this.bladTestowy.set(null);
    this.auth.zalogujTestowo(this.testowy.getRawValue()).subscribe({
      next: () => this.przejdzDalej(),
      error: () => {
        this.wysylanie.set(false);
        this.bladTestowy.set('Nie udało się zalogować. Sprawdź dane.');
      },
    });
  }

  private cel(): string {
    const p = this.powrot();
    return p && p.startsWith('/') && !p.startsWith('//') && !p.startsWith('/logowanie') ? p : '/wniosek';
  }

  private przejdzDalej(): void {
    this.router.navigateByUrl(this.cel(), { replaceUrl: true });
  }
}
