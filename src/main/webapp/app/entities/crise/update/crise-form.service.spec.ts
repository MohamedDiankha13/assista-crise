import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../crise.test-samples';

import { CriseFormService } from './crise-form.service';

describe('Crise Form Service', () => {
  let service: CriseFormService;

  beforeEach(() => {
    service = TestBed.inject(CriseFormService);
  });

  describe('Service methods', () => {
    describe('createCriseFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createCriseFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            titre: expect.any(Object),
            description: expect.any(Object),
            typeCrise: expect.any(Object),
            statut: expect.any(Object),
            dateDebut: expect.any(Object),
            dateFermeture: expect.any(Object),
            latitude: expect.any(Object),
            longitude: expect.any(Object),
            commune: expect.any(Object),
            departement: expect.any(Object),
            declarant: expect.any(Object),
            sinistreses: expect.any(Object),
          }),
        );
      });

      it('passing ICrise should create a new form with FormGroup', () => {
        const formGroup = service.createCriseFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            titre: expect.any(Object),
            description: expect.any(Object),
            typeCrise: expect.any(Object),
            statut: expect.any(Object),
            dateDebut: expect.any(Object),
            dateFermeture: expect.any(Object),
            latitude: expect.any(Object),
            longitude: expect.any(Object),
            commune: expect.any(Object),
            departement: expect.any(Object),
            declarant: expect.any(Object),
            sinistreses: expect.any(Object),
          }),
        );
      });
    });

    describe('getCrise', () => {
      it('should return NewCrise for default Crise initial value', () => {
        const formGroup = service.createCriseFormGroup(sampleWithNewData);

        const crise = service.getCrise(formGroup);

        expect(crise).toMatchObject(sampleWithNewData);
      });

      it('should return NewCrise for empty Crise initial value', () => {
        const formGroup = service.createCriseFormGroup();

        const crise = service.getCrise(formGroup);

        expect(crise).toMatchObject({});
      });

      it('should return ICrise', () => {
        const formGroup = service.createCriseFormGroup(sampleWithRequiredData);

        const crise = service.getCrise(formGroup);

        expect(crise).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ICrise should not enable id FormControl', () => {
        const formGroup = service.createCriseFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewCrise should disable id FormControl', () => {
        const formGroup = service.createCriseFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
