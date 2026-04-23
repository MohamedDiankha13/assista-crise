import dayjs from 'dayjs/esm';

import { IOffre, NewOffre } from './offre.model';

export const sampleWithRequiredData: IOffre = {
  id: 11043,
  titre: 'ick tune abscond',
  description: '../fake-data/blob/hipster.txt',
  typeOffre: 'off generally instead',
  dateCreation: dayjs('2026-04-23T00:12'),
  latitude: -27.74,
  longitude: 56.03,
  archivee: false,
  active: true,
};

export const sampleWithPartialData: IOffre = {
  id: 17112,
  titre: 'repeatedly among slake',
  description: '../fake-data/blob/hipster.txt',
  typeOffre: 'soft along',
  dateCreation: dayjs('2026-04-23T16:42'),
  latitude: 58.29,
  longitude: 79.33,
  archivee: false,
  active: false,
};

export const sampleWithFullData: IOffre = {
  id: 14500,
  titre: 'redevelop how boohoo',
  description: '../fake-data/blob/hipster.txt',
  typeOffre: 'grandson hospitable',
  dateCreation: dayjs('2026-04-23T04:50'),
  dateMiseAJour: dayjs('2026-04-23T00:07'),
  latitude: -72.91,
  longitude: -134.77,
  archivee: false,
  active: true,
};

export const sampleWithNewData: NewOffre = {
  titre: 'that',
  description: '../fake-data/blob/hipster.txt',
  typeOffre: 'beside',
  dateCreation: dayjs('2026-04-23T11:37'),
  latitude: 43.82,
  longitude: 134.32,
  archivee: false,
  active: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
