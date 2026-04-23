import dayjs from 'dayjs/esm';

import { StatutCrise } from 'app/entities/enumerations/statut-crise.model';
import { TypeCrise } from 'app/entities/enumerations/type-crise.model';
import { IUser } from 'app/entities/user/user.model';

export interface ICrise {
  id: number;
  titre?: string | null;
  description?: string | null;
  typeCrise?: keyof typeof TypeCrise | null;
  statut?: keyof typeof StatutCrise | null;
  dateDebut?: dayjs.Dayjs | null;
  dateFermeture?: dayjs.Dayjs | null;
  latitude?: number | null;
  longitude?: number | null;
  commune?: string | null;
  departement?: string | null;
  declarant?: Pick<IUser, 'id' | 'login'> | null;
  sinistreses?: Pick<IUser, 'id' | 'login'>[] | null;
}

export type NewCrise = Omit<ICrise, 'id'> & { id: null };
