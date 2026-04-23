import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../profil-utilisateur.test-samples';

import { ProfilUtilisateurFormService } from './profil-utilisateur-form.service';

describe('ProfilUtilisateur Form Service', () => {
  let service: ProfilUtilisateurFormService;

  beforeEach(() => {
    service = TestBed.inject(ProfilUtilisateurFormService);
  });

  describe('Service methods', () => {
    describe('createProfilUtilisateurFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createProfilUtilisateurFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            telephone: expect.any(Object),
            role: expect.any(Object),
            banni: expect.any(Object),
            dateInscription: expect.any(Object),
            latitude: expect.any(Object),
            longitude: expect.any(Object),
            user: expect.any(Object),
          }),
        );
      });

      it('passing IProfilUtilisateur should create a new form with FormGroup', () => {
        const formGroup = service.createProfilUtilisateurFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            telephone: expect.any(Object),
            role: expect.any(Object),
            banni: expect.any(Object),
            dateInscription: expect.any(Object),
            latitude: expect.any(Object),
            longitude: expect.any(Object),
            user: expect.any(Object),
          }),
        );
      });
    });

    describe('getProfilUtilisateur', () => {
      it('should return NewProfilUtilisateur for default ProfilUtilisateur initial value', () => {
        const formGroup = service.createProfilUtilisateurFormGroup(sampleWithNewData);

        const profilUtilisateur = service.getProfilUtilisateur(formGroup);

        expect(profilUtilisateur).toMatchObject(sampleWithNewData);
      });

      it('should return NewProfilUtilisateur for empty ProfilUtilisateur initial value', () => {
        const formGroup = service.createProfilUtilisateurFormGroup();

        const profilUtilisateur = service.getProfilUtilisateur(formGroup);

        expect(profilUtilisateur).toMatchObject({});
      });

      it('should return IProfilUtilisateur', () => {
        const formGroup = service.createProfilUtilisateurFormGroup(sampleWithRequiredData);

        const profilUtilisateur = service.getProfilUtilisateur(formGroup);

        expect(profilUtilisateur).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IProfilUtilisateur should not enable id FormControl', () => {
        const formGroup = service.createProfilUtilisateurFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewProfilUtilisateur should disable id FormControl', () => {
        const formGroup = service.createProfilUtilisateurFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
