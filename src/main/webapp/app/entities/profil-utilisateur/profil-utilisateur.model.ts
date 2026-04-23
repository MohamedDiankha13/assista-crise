import dayjs from 'dayjs/esm';

import { RoleUtilisateur } from 'app/entities/enumerations/role-utilisateur.model';
import { IUser } from 'app/entities/user/user.model';

export interface IProfilUtilisateur {
  id: number;
  telephone?: string | null;
  role?: keyof typeof RoleUtilisateur | null;
  banni?: boolean | null;
  dateInscription?: dayjs.Dayjs | null;
  latitude?: number | null;
  longitude?: number | null;
  user?: Pick<IUser, 'id' | 'login'> | null;
}

export type NewProfilUtilisateur = Omit<IProfilUtilisateur, 'id'> & { id: null };
