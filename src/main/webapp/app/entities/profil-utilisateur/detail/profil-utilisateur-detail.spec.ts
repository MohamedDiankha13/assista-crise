import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';

import { FaIconLibrary } from '@fortawesome/angular-fontawesome';
import { faArrowLeft, faPencilAlt } from '@fortawesome/free-solid-svg-icons';
import { TranslateModule } from '@ngx-translate/core';
import { of } from 'rxjs';

import { ProfilUtilisateurDetail } from './profil-utilisateur-detail';

describe('ProfilUtilisateur Management Detail Component', () => {
  let comp: ProfilUtilisateurDetail;
  let fixture: ComponentFixture<ProfilUtilisateurDetail>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot()],
      providers: [
        provideRouter(
          [
            {
              path: '**',
              loadComponent: () => import('./profil-utilisateur-detail').then(m => m.ProfilUtilisateurDetail),
              resolve: { profilUtilisateur: () => of({ id: 12172 }) },
            },
          ],
          withComponentInputBinding(),
        ),
      ],
    });
    const library = TestBed.inject(FaIconLibrary);
    library.addIcons(faArrowLeft);
    library.addIcons(faPencilAlt);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ProfilUtilisateurDetail);
    comp = fixture.componentInstance;
  });

  describe('OnInit', () => {
    it('should load profilUtilisateur on init', async () => {
      const harness = await RouterTestingHarness.create();
      const instance = await harness.navigateByUrl('/', ProfilUtilisateurDetail);

      // THEN
      expect(instance.profilUtilisateur()).toEqual(expect.objectContaining({ id: 12172 }));
    });
  });

  describe('PreviousState', () => {
    it('should navigate to previous state', () => {
      vitest.spyOn(globalThis.history, 'back');
      comp.previousState();
      expect(globalThis.history.back).toHaveBeenCalled();
    });
  });
});
