import { HttpResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import { RoleUtilisateur } from 'app/entities/enumerations/role-utilisateur.model';
import { UserService } from 'app/entities/user/service/user.service';
import { IUser } from 'app/entities/user/user.model';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IProfilUtilisateur } from '../profil-utilisateur.model';
import { ProfilUtilisateurService } from '../service/profil-utilisateur.service';

import { ProfilUtilisateurFormGroup, ProfilUtilisateurFormService } from './profil-utilisateur-form.service';

@Component({
  selector: 'jhi-profil-utilisateur-update',
  templateUrl: './profil-utilisateur-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class ProfilUtilisateurUpdate implements OnInit {
  readonly isSaving = signal(false);
  profilUtilisateur: IProfilUtilisateur | null = null;
  roleUtilisateurValues = Object.keys(RoleUtilisateur);

  usersSharedCollection = signal<IUser[]>([]);

  protected profilUtilisateurService = inject(ProfilUtilisateurService);
  protected profilUtilisateurFormService = inject(ProfilUtilisateurFormService);
  protected userService = inject(UserService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: ProfilUtilisateurFormGroup = this.profilUtilisateurFormService.createProfilUtilisateurFormGroup();

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ profilUtilisateur }) => {
      this.profilUtilisateur = profilUtilisateur;
      if (profilUtilisateur) {
        this.updateForm(profilUtilisateur);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const profilUtilisateur = this.profilUtilisateurFormService.getProfilUtilisateur(this.editForm);
    if (profilUtilisateur.id === null) {
      this.subscribeToSaveResponse(this.profilUtilisateurService.create(profilUtilisateur));
    } else {
      this.subscribeToSaveResponse(this.profilUtilisateurService.update(profilUtilisateur));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IProfilUtilisateur | null>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving.set(false);
  }

  protected updateForm(profilUtilisateur: IProfilUtilisateur): void {
    this.profilUtilisateur = profilUtilisateur;
    this.profilUtilisateurFormService.resetForm(this.editForm, profilUtilisateur);

    this.usersSharedCollection.update(users => this.userService.addUserToCollectionIfMissing<IUser>(users, profilUtilisateur.user));
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(map((users: IUser[]) => this.userService.addUserToCollectionIfMissing<IUser>(users, this.profilUtilisateur?.user)))
      .subscribe((users: IUser[]) => this.usersSharedCollection.set(users));
  }
}
