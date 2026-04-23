import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IProfilUtilisateur } from '../profil-utilisateur.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../profil-utilisateur.test-samples';

import { ProfilUtilisateurService, RestProfilUtilisateur } from './profil-utilisateur.service';

const requireRestSample: RestProfilUtilisateur = {
  ...sampleWithRequiredData,
  dateInscription: sampleWithRequiredData.dateInscription?.toJSON(),
};

describe('ProfilUtilisateur Service', () => {
  let service: ProfilUtilisateurService;
  let httpMock: HttpTestingController;
  let expectedResult: IProfilUtilisateur | IProfilUtilisateur[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(ProfilUtilisateurService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a ProfilUtilisateur', () => {
      const profilUtilisateur = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(profilUtilisateur).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a ProfilUtilisateur', () => {
      const profilUtilisateur = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(profilUtilisateur).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a ProfilUtilisateur', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of ProfilUtilisateur', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a ProfilUtilisateur', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests.length).toBe(1);
    });

    describe('addProfilUtilisateurToCollectionIfMissing', () => {
      it('should add a ProfilUtilisateur to an empty array', () => {
        const profilUtilisateur: IProfilUtilisateur = sampleWithRequiredData;
        expectedResult = service.addProfilUtilisateurToCollectionIfMissing([], profilUtilisateur);
        expect(expectedResult).toEqual([profilUtilisateur]);
      });

      it('should not add a ProfilUtilisateur to an array that contains it', () => {
        const profilUtilisateur: IProfilUtilisateur = sampleWithRequiredData;
        const profilUtilisateurCollection: IProfilUtilisateur[] = [
          {
            ...profilUtilisateur,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addProfilUtilisateurToCollectionIfMissing(profilUtilisateurCollection, profilUtilisateur);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a ProfilUtilisateur to an array that doesn't contain it", () => {
        const profilUtilisateur: IProfilUtilisateur = sampleWithRequiredData;
        const profilUtilisateurCollection: IProfilUtilisateur[] = [sampleWithPartialData];
        expectedResult = service.addProfilUtilisateurToCollectionIfMissing(profilUtilisateurCollection, profilUtilisateur);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(profilUtilisateur);
      });

      it('should add only unique ProfilUtilisateur to an array', () => {
        const profilUtilisateurArray: IProfilUtilisateur[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const profilUtilisateurCollection: IProfilUtilisateur[] = [sampleWithRequiredData];
        expectedResult = service.addProfilUtilisateurToCollectionIfMissing(profilUtilisateurCollection, ...profilUtilisateurArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const profilUtilisateur: IProfilUtilisateur = sampleWithRequiredData;
        const profilUtilisateur2: IProfilUtilisateur = sampleWithPartialData;
        expectedResult = service.addProfilUtilisateurToCollectionIfMissing([], profilUtilisateur, profilUtilisateur2);
        expect(expectedResult).toEqual([profilUtilisateur, profilUtilisateur2]);
      });

      it('should accept null and undefined values', () => {
        const profilUtilisateur: IProfilUtilisateur = sampleWithRequiredData;
        expectedResult = service.addProfilUtilisateurToCollectionIfMissing([], null, profilUtilisateur, undefined);
        expect(expectedResult).toEqual([profilUtilisateur]);
      });

      it('should return initial array if no ProfilUtilisateur is added', () => {
        const profilUtilisateurCollection: IProfilUtilisateur[] = [sampleWithRequiredData];
        expectedResult = service.addProfilUtilisateurToCollectionIfMissing(profilUtilisateurCollection, undefined, null);
        expect(expectedResult).toEqual(profilUtilisateurCollection);
      });
    });

    describe('compareProfilUtilisateur', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareProfilUtilisateur(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 12172 };
        const entity2 = null;

        const compareResult1 = service.compareProfilUtilisateur(entity1, entity2);
        const compareResult2 = service.compareProfilUtilisateur(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 12172 };
        const entity2 = { id: 19603 };

        const compareResult1 = service.compareProfilUtilisateur(entity1, entity2);
        const compareResult2 = service.compareProfilUtilisateur(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 12172 };
        const entity2 = { id: 12172 };

        const compareResult1 = service.compareProfilUtilisateur(entity1, entity2);
        const compareResult2 = service.compareProfilUtilisateur(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
