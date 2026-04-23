import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import dayjs from 'dayjs/esm';

import { DATE_TIME_FORMAT } from 'app/config/input.constants';
import { IProfilUtilisateur, NewProfilUtilisateur } from '../profil-utilisateur.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IProfilUtilisateur for edit and NewProfilUtilisateurFormGroupInput for create.
 */
type ProfilUtilisateurFormGroupInput = IProfilUtilisateur | PartialWithRequiredKeyOf<NewProfilUtilisateur>;

/**
 * Type that converts some properties for forms.
 */
type FormValueOf<T extends IProfilUtilisateur | NewProfilUtilisateur> = Omit<T, 'dateInscription'> & {
  dateInscription?: string | null;
};

type ProfilUtilisateurFormRawValue = FormValueOf<IProfilUtilisateur>;

type NewProfilUtilisateurFormRawValue = FormValueOf<NewProfilUtilisateur>;

type ProfilUtilisateurFormDefaults = Pick<NewProfilUtilisateur, 'id' | 'banni' | 'dateInscription'>;

type ProfilUtilisateurFormGroupContent = {
  id: FormControl<ProfilUtilisateurFormRawValue['id'] | NewProfilUtilisateur['id']>;
  telephone: FormControl<ProfilUtilisateurFormRawValue['telephone']>;
  role: FormControl<ProfilUtilisateurFormRawValue['role']>;
  banni: FormControl<ProfilUtilisateurFormRawValue['banni']>;
  dateInscription: FormControl<ProfilUtilisateurFormRawValue['dateInscription']>;
  latitude: FormControl<ProfilUtilisateurFormRawValue['latitude']>;
  longitude: FormControl<ProfilUtilisateurFormRawValue['longitude']>;
  user: FormControl<ProfilUtilisateurFormRawValue['user']>;
};

export type ProfilUtilisateurFormGroup = FormGroup<ProfilUtilisateurFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class ProfilUtilisateurFormService {
  createProfilUtilisateurFormGroup(profilUtilisateur?: ProfilUtilisateurFormGroupInput): ProfilUtilisateurFormGroup {
    const profilUtilisateurRawValue = this.convertProfilUtilisateurToProfilUtilisateurRawValue({
      ...this.getFormDefaults(),
      ...(profilUtilisateur ?? { id: null }),
    });
    return new FormGroup<ProfilUtilisateurFormGroupContent>({
      id: new FormControl(
        { value: profilUtilisateurRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      telephone: new FormControl(profilUtilisateurRawValue.telephone, {
        validators: [Validators.maxLength(20)],
      }),
      role: new FormControl(profilUtilisateurRawValue.role, {
        validators: [Validators.required],
      }),
      banni: new FormControl(profilUtilisateurRawValue.banni, {
        validators: [Validators.required],
      }),
      dateInscription: new FormControl(profilUtilisateurRawValue.dateInscription, {
        validators: [Validators.required],
      }),
      latitude: new FormControl(profilUtilisateurRawValue.latitude, {
        validators: [Validators.min(-90), Validators.max(90)],
      }),
      longitude: new FormControl(profilUtilisateurRawValue.longitude, {
        validators: [Validators.min(-180), Validators.max(180)],
      }),
      user: new FormControl(profilUtilisateurRawValue.user, {
        validators: [Validators.required],
      }),
    });
  }

  getProfilUtilisateur(form: ProfilUtilisateurFormGroup): IProfilUtilisateur | NewProfilUtilisateur {
    return this.convertProfilUtilisateurRawValueToProfilUtilisateur(
      form.getRawValue() as ProfilUtilisateurFormRawValue | NewProfilUtilisateurFormRawValue,
    );
  }

  resetForm(form: ProfilUtilisateurFormGroup, profilUtilisateur: ProfilUtilisateurFormGroupInput): void {
    const profilUtilisateurRawValue = this.convertProfilUtilisateurToProfilUtilisateurRawValue({
      ...this.getFormDefaults(),
      ...profilUtilisateur,
    });
    form.reset({
      ...profilUtilisateurRawValue,
      id: { value: profilUtilisateurRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): ProfilUtilisateurFormDefaults {
    const currentTime = dayjs();

    return {
      id: null,
      banni: false,
      dateInscription: currentTime,
    };
  }

  private convertProfilUtilisateurRawValueToProfilUtilisateur(
    rawProfilUtilisateur: ProfilUtilisateurFormRawValue | NewProfilUtilisateurFormRawValue,
  ): IProfilUtilisateur | NewProfilUtilisateur {
    return {
      ...rawProfilUtilisateur,
      dateInscription: dayjs(rawProfilUtilisateur.dateInscription, DATE_TIME_FORMAT),
    };
  }

  private convertProfilUtilisateurToProfilUtilisateurRawValue(
    profilUtilisateur: IProfilUtilisateur | (Partial<NewProfilUtilisateur> & ProfilUtilisateurFormDefaults),
  ): ProfilUtilisateurFormRawValue | PartialWithRequiredKeyOf<NewProfilUtilisateurFormRawValue> {
    return {
      ...profilUtilisateur,
      dateInscription: profilUtilisateur.dateInscription ? profilUtilisateur.dateInscription.format(DATE_TIME_FORMAT) : undefined,
    };
  }
}
