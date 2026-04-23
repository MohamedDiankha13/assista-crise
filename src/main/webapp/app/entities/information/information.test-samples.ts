import dayjs from 'dayjs/esm';

import { IInformation, NewInformation } from './information.model';

export const sampleWithRequiredData: IInformation = {
  id: 30844,
  titre: 'ick yawningly border',
  contenu: '../fake-data/blob/hipster.txt',
  datePublication: dayjs('2026-04-23T16:28'),
  archivee: true,
};

export const sampleWithPartialData: IInformation = {
  id: 1158,
  titre: 'whoa wrathful',
  contenu: '../fake-data/blob/hipster.txt',
  datePublication: dayjs('2026-04-23T16:28'),
  archivee: false,
};

export const sampleWithFullData: IInformation = {
  id: 23818,
  titre: 'anX',
  contenu: '../fake-data/blob/hipster.txt',
  datePublication: dayjs('2026-04-23T12:48'),
  dateMiseAJour: dayjs('2026-04-23T19:58'),
  archivee: true,
};

export const sampleWithNewData: NewInformation = {
  titre: 'slowly especially though',
  contenu: '../fake-data/blob/hipster.txt',
  datePublication: dayjs('2026-04-23T03:11'),
  archivee: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
