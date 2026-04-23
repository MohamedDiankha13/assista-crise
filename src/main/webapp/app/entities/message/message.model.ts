import dayjs from 'dayjs/esm';

import { IDemande } from 'app/entities/demande/demande.model';
import { IUser } from 'app/entities/user/user.model';

export interface IMessage {
  id: number;
  contenu?: string | null;
  dateEnvoi?: dayjs.Dayjs | null;
  lu?: boolean | null;
  demande?: Pick<IDemande, 'id' | 'titre'> | null;
  expediteur?: Pick<IUser, 'id' | 'login'> | null;
}

export type NewMessage = Omit<IMessage, 'id'> & { id: null };
