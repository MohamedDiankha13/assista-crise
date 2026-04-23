import dayjs from 'dayjs/esm';

import { ICrise, NewCrise } from './crise.model';

export const sampleWithRequiredData: ICrise = {
  id: 26287,
  titre: 'quick past',
  description: '../fake-data/blob/hipster.txt',
  typeCrise: 'ACCIDENT_INDUSTRIEL',
  statut: 'ACTIVE',
  dateDebut: dayjs('2026-04-23T13:59'),
  latitude: -52.18,
  longitude: -168.3,
  commune: 'reopen likely',
  departement: 'live faint',
};

export const sampleWithPartialData: ICrise = {
  id: 4743,
  titre: 'case gleefully',
  description: '../fake-data/blob/hipster.txt',
  typeCrise: 'INONDATION',
  statut: 'FERMEE',
  dateDebut: dayjs('2026-04-23T08:37'),
  latitude: -34.49,
  longitude: 42.89,
  commune: 'list',
  departement: 'when lox not',
};

export const sampleWithFullData: ICrise = {
  id: 6698,
  titre: 'helplessly emphasise',
  description: '../fake-data/blob/hipster.txt',
  typeCrise: 'AUTRE',
  statut: 'FERMEE',
  dateDebut: dayjs('2026-04-23T10:11'),
  dateFermeture: dayjs('2026-04-23T11:23'),
  latitude: 12.95,
  longitude: 78.97,
  commune: 'spirited',
  departement: 'opposite',
};

export const sampleWithNewData: NewCrise = {
  titre: 'eulogise contrast',
  description: '../fake-data/blob/hipster.txt',
  typeCrise: 'ACCIDENT_INDUSTRIEL',
  statut: 'FERMEE',
  dateDebut: dayjs('2026-04-23T12:17'),
  latitude: 19.57,
  longitude: -129.43,
  commune: 'grok whoever taro',
  departement: 'eek quietly save',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
