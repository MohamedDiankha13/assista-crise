import dayjs from 'dayjs/esm';

import { IMessage, NewMessage } from './message.model';

export const sampleWithRequiredData: IMessage = {
  id: 10168,
  contenu: '../fake-data/blob/hipster.txt',
  dateEnvoi: dayjs('2026-04-23T00:30'),
  lu: false,
};

export const sampleWithPartialData: IMessage = {
  id: 53,
  contenu: '../fake-data/blob/hipster.txt',
  dateEnvoi: dayjs('2026-04-23T18:34'),
  lu: true,
};

export const sampleWithFullData: IMessage = {
  id: 2775,
  contenu: '../fake-data/blob/hipster.txt',
  dateEnvoi: dayjs('2026-04-23T16:50'),
  lu: false,
};

export const sampleWithNewData: NewMessage = {
  contenu: '../fake-data/blob/hipster.txt',
  dateEnvoi: dayjs('2026-04-23T12:57'),
  lu: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
