import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { HttpResponse } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { IProfilUtilisateur } from '../profil-utilisateur.model';
import { ProfilUtilisateurService } from '../service/profil-utilisateur.service';

import { ProfilUtilisateurFormService } from './profil-utilisateur-form.service';
import { ProfilUtilisateurUpdate } from './profil-utilisateur-update';

describe('ProfilUtilisateur Management Update Component', () => {
  let comp: ProfilUtilisateurUpdate;
  let fixture: ComponentFixture<ProfilUtilisateurUpdate>;
  let activatedRoute: ActivatedRoute;
  let profilUtilisateurFormService: ProfilUtilisateurFormService;
  let profilUtilisateurService: ProfilUtilisateurService;
  let userService: UserService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot()],
      providers: [
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    });

    fixture = TestBed.createComponent(ProfilUtilisateurUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    profilUtilisateurFormService = TestBed.inject(ProfilUtilisateurFormService);
    profilUtilisateurService = TestBed.inject(ProfilUtilisateurService);
    userService = TestBed.inject(UserService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should call User query and add missing value', () => {
      const profilUtilisateur: IProfilUtilisateur = { id: 19603 };
      const user: IUser = { id: 3944 };
      profilUtilisateur.user = user;

      const userCollection: IUser[] = [{ id: 3944 }];
      vitest.spyOn(userService, 'query').mockReturnValue(of(new HttpResponse({ body: userCollection })));
      const additionalUsers = [user];
      const expectedCollection: IUser[] = [...additionalUsers, ...userCollection];
      vitest.spyOn(userService, 'addUserToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ profilUtilisateur });
      comp.ngOnInit();

      expect(userService.query).toHaveBeenCalled();
      expect(userService.addUserToCollectionIfMissing).toHaveBeenCalledWith(
        userCollection,
        ...additionalUsers.map(i => expect.objectContaining(i) as typeof i),
      );
      expect(comp.usersSharedCollection()).toEqual(expectedCollection);
    });

    it('should update editForm', () => {
      const profilUtilisateur: IProfilUtilisateur = { id: 19603 };
      const user: IUser = { id: 3944 };
      profilUtilisateur.user = user;

      activatedRoute.data = of({ profilUtilisateur });
      comp.ngOnInit();

      expect(comp.usersSharedCollection()).toContainEqual(user);
      expect(comp.profilUtilisateur).toEqual(profilUtilisateur);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IProfilUtilisateur>();
      const profilUtilisateur = { id: 12172 };
      vitest.spyOn(profilUtilisateurFormService, 'getProfilUtilisateur').mockReturnValue(profilUtilisateur);
      vitest.spyOn(profilUtilisateurService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ profilUtilisateur });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(profilUtilisateur);
      saveSubject.complete();

      // THEN
      expect(profilUtilisateurFormService.getProfilUtilisateur).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(profilUtilisateurService.update).toHaveBeenCalledWith(expect.objectContaining(profilUtilisateur));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IProfilUtilisateur>();
      const profilUtilisateur = { id: 12172 };
      vitest.spyOn(profilUtilisateurFormService, 'getProfilUtilisateur').mockReturnValue({ id: null });
      vitest.spyOn(profilUtilisateurService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ profilUtilisateur: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(profilUtilisateur);
      saveSubject.complete();

      // THEN
      expect(profilUtilisateurFormService.getProfilUtilisateur).toHaveBeenCalled();
      expect(profilUtilisateurService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IProfilUtilisateur>();
      const profilUtilisateur = { id: 12172 };
      vitest.spyOn(profilUtilisateurService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ profilUtilisateur });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(profilUtilisateurService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareUser', () => {
      it('should forward to userService', () => {
        const entity = { id: 3944 };
        const entity2 = { id: 6275 };
        vitest.spyOn(userService, 'compareUser');
        comp.compareUser(entity, entity2);
        expect(userService.compareUser).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
