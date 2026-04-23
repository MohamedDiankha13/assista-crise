import dayjs from 'dayjs/esm';

import { IDemande, NewDemande } from './demande.model';

export const sampleWithRequiredData: IDemande = {
  id: 12976,
  titre: 'tightly',
  description: '../fake-data/blob/hipster.txt',
  typeDemande: 'PRET_MATERIEL',
  statut: 'RESOLUE',
  dateCreation: dayjs('2026-04-23T04:42'),
  latitude: 54.41,
  longitude: -176.96,
  archivee: true,
};

export const sampleWithPartialData: IDemande = {
  id: 11739,
  titre: 'internationalize mean',
  description: '../fake-data/blob/hipster.txt',
  typeDemande: 'PRET_MATERIEL',
  statut: 'RESOLUE',
  dateCreation: dayjs('2026-04-23T06:32'),
  dateMiseAJour: dayjs('2026-04-23T16:24'),
  latitude: 80.98,
  longitude: -128.17,
  archivee: true,
};

export const sampleWithFullData: IDemande = {
  id: 5647,
  titre: 'ack adventurously charming',
  description: '../fake-data/blob/hipster.txt',
  typeDemande: 'HEBERGEMENT',
  statut: 'RESOLUE',
  dateCreation: dayjs('2026-04-23T15:45'),
  dateMiseAJour: dayjs('2026-04-23T19:39'),
  latitude: 8.6,
  longitude: -5.08,
  archivee: true,
};

export const sampleWithNewData: NewDemande = {
  titre: 'er impeccable',
  description: '../fake-data/blob/hipster.txt',
  typeDemande: 'LOCAL_STOCKAGE',
  statut: 'FERMEE',
  dateCreation: dayjs('2026-04-23T20:19'),
  latitude: 28.32,
  longitude: 158.39,
  archivee: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
