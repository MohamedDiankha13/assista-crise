import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import dayjs from 'dayjs/esm';
import { Observable, map } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IProfilUtilisateur, NewProfilUtilisateur } from '../profil-utilisateur.model';

export type PartialUpdateProfilUtilisateur = Partial<IProfilUtilisateur> & Pick<IProfilUtilisateur, 'id'>;

type RestOf<T extends IProfilUtilisateur | NewProfilUtilisateur> = Omit<T, 'dateInscription'> & {
  dateInscription?: string | null;
};

export type RestProfilUtilisateur = RestOf<IProfilUtilisateur>;

export type NewRestProfilUtilisateur = RestOf<NewProfilUtilisateur>;

export type PartialUpdateRestProfilUtilisateur = RestOf<PartialUpdateProfilUtilisateur>;

@Injectable()
export class ProfilUtilisateursService {
  readonly profilUtilisateursParams = signal<
    Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined
  >(undefined);
  readonly profilUtilisateursResource = httpResource<RestProfilUtilisateur[]>(() => {
    const params = this.profilUtilisateursParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of profilUtilisateur that have been fetched. It is updated when the profilUtilisateursResource emits a new value.
   * In case of error while fetching the profilUtilisateurs, the signal is set to an empty array.
   */
  readonly profilUtilisateurs = computed(() =>
    (this.profilUtilisateursResource.hasValue() ? this.profilUtilisateursResource.value() : []).map(item =>
      this.convertValueFromServer(item),
    ),
  );
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/profil-utilisateurs');

  protected convertValueFromServer(restProfilUtilisateur: RestProfilUtilisateur): IProfilUtilisateur {
    return {
      ...restProfilUtilisateur,
      dateInscription: restProfilUtilisateur.dateInscription ? dayjs(restProfilUtilisateur.dateInscription) : undefined,
    };
  }
}

@Injectable({ providedIn: 'root' })
export class ProfilUtilisateurService extends ProfilUtilisateursService {
  protected readonly http = inject(HttpClient);

  create(profilUtilisateur: NewProfilUtilisateur): Observable<IProfilUtilisateur> {
    const copy = this.convertValueFromClient(profilUtilisateur);
    return this.http.post<RestProfilUtilisateur>(this.resourceUrl, copy).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(profilUtilisateur: IProfilUtilisateur): Observable<IProfilUtilisateur> {
    const copy = this.convertValueFromClient(profilUtilisateur);
    return this.http
      .put<RestProfilUtilisateur>(`${this.resourceUrl}/${encodeURIComponent(this.getProfilUtilisateurIdentifier(profilUtilisateur))}`, copy)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(profilUtilisateur: PartialUpdateProfilUtilisateur): Observable<IProfilUtilisateur> {
    const copy = this.convertValueFromClient(profilUtilisateur);
    return this.http
      .patch<RestProfilUtilisateur>(
        `${this.resourceUrl}/${encodeURIComponent(this.getProfilUtilisateurIdentifier(profilUtilisateur))}`,
        copy,
      )
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<IProfilUtilisateur> {
    return this.http
      .get<RestProfilUtilisateur>(`${this.resourceUrl}/${encodeURIComponent(id)}`)
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<HttpResponse<IProfilUtilisateur[]>> {
    const options = createRequestOption(req);
    return this.http
      .get<RestProfilUtilisateur[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => res.clone({ body: this.convertResponseArrayFromServer(res.body!) })));
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getProfilUtilisateurIdentifier(profilUtilisateur: Pick<IProfilUtilisateur, 'id'>): number {
    return profilUtilisateur.id;
  }

  compareProfilUtilisateur(o1: Pick<IProfilUtilisateur, 'id'> | null, o2: Pick<IProfilUtilisateur, 'id'> | null): boolean {
    return o1 && o2 ? this.getProfilUtilisateurIdentifier(o1) === this.getProfilUtilisateurIdentifier(o2) : o1 === o2;
  }

  addProfilUtilisateurToCollectionIfMissing<Type extends Pick<IProfilUtilisateur, 'id'>>(
    profilUtilisateurCollection: Type[],
    ...profilUtilisateursToCheck: (Type | null | undefined)[]
  ): Type[] {
    const profilUtilisateurs: Type[] = profilUtilisateursToCheck.filter(isPresent);
    if (profilUtilisateurs.length > 0) {
      const profilUtilisateurCollectionIdentifiers = profilUtilisateurCollection.map(profilUtilisateurItem =>
        this.getProfilUtilisateurIdentifier(profilUtilisateurItem),
      );
      const profilUtilisateursToAdd = profilUtilisateurs.filter(profilUtilisateurItem => {
        const profilUtilisateurIdentifier = this.getProfilUtilisateurIdentifier(profilUtilisateurItem);
        if (profilUtilisateurCollectionIdentifiers.includes(profilUtilisateurIdentifier)) {
          return false;
        }
        profilUtilisateurCollectionIdentifiers.push(profilUtilisateurIdentifier);
        return true;
      });
      return [...profilUtilisateursToAdd, ...profilUtilisateurCollection];
    }
    return profilUtilisateurCollection;
  }

  protected convertValueFromClient<T extends IProfilUtilisateur | NewProfilUtilisateur | PartialUpdateProfilUtilisateur>(
    profilUtilisateur: T,
  ): RestOf<T> {
    return {
      ...profilUtilisateur,
      dateInscription: profilUtilisateur.dateInscription?.toJSON() ?? null,
    };
  }

  protected convertResponseFromServer(res: RestProfilUtilisateur): IProfilUtilisateur {
    return this.convertValueFromServer(res);
  }

  protected convertResponseArrayFromServer(res: RestProfilUtilisateur[]): IProfilUtilisateur[] {
    return res.map(item => this.convertValueFromServer(item));
  }
}
