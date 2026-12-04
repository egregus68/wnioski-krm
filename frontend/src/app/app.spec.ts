import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';

describe('App', () => {
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    http = TestBed.inject(HttpTestingController);
  });

  it('nie pokazuje nawigacji niezalogowanemu', async () => {
    const fixture = TestBed.createComponent(App);
    http.expectOne('/api/auth/me').flush({ uzytkownik: null, dostawcy: [], logowanieTestowe: false });
    await fixture.whenStable();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('.brand')?.textContent).toContain('Wnioski o przyznanie Karty');
    expect(el.querySelector('nav')).toBeNull();
  });

  it('pokazuje zalogowaną osobę i przycisk wylogowania', async () => {
    const fixture = TestBed.createComponent(App);
    http.expectOne('/api/auth/me').flush({
      uzytkownik: { identyfikator: '44051401359', imiona: 'Jan', nazwisko: 'Kowalski', pesel: '44051401359', dostawca: 'bank' },
      dostawcy: [],
      logowanieTestowe: false,
    });
    await fixture.whenStable();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.querySelector('.user__name')?.textContent).toContain('Jan Kowalski');
    expect(el.querySelector('nav')?.textContent).toContain('Moje wnioski');
  });
});
