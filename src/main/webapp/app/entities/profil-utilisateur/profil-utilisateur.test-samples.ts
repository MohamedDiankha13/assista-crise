import dayjs from 'dayjs/esm';

import { IProfilUtilisateur, NewProfilUtilisateur } from './profil-utilisateur.model';

export const sampleWithRequiredData: IProfilUtilisateur = {
  id: 29246,
  role: 'ADMINISTRATEUR',
  banni: false,
  dateInscription: dayjs('2026-04-23T04:08'),
};

export const sampleWithPartialData: IProfilUtilisateur = {
  id: 16333,
  telephone: '986.327.9877 x4185',
  role: 'ADMINISTRATEUR',
  banni: true,
  dateInscription: dayjs('2026-04-23T04:01'),
};

export const sampleWithFullData: IProfilUtilisateur = {
  id: 17229,
  telephone: '1-476-287-8772 x348',
  role: 'AGENT_SECOURS',
  banni: false,
  dateInscription: dayjs('2026-04-23T15:28'),
  latitude: -49.57,
  longitude: -135.61,
};

export const sampleWithNewData: NewProfilUtilisateur = {
  role: 'CITOYEN',
  banni: true,
  dateInscription: dayjs('2026-04-23T17:22'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
