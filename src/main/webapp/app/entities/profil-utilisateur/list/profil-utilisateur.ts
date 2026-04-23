import { Component, OnInit, effect, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Data, ParamMap, Router, RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap/modal';
import { TranslateModule } from '@ngx-translate/core';
import { Subscription, combineLatest, filter, tap } from 'rxjs';

import { DEFAULT_SORT_DATA, ITEM_DELETED_EVENT, SORT } from 'app/config/navigation.constants';
import { Alert } from 'app/shared/alert/alert';
import { AlertError } from 'app/shared/alert/alert-error';
import { FormatMediumDatetimePipe } from 'app/shared/date';
import { TranslateDirective } from 'app/shared/language';
import { SortByDirective, SortDirective, SortService, type SortState, sortStateSignal } from 'app/shared/sort';
import { ProfilUtilisateurDeleteDialog } from '../delete/profil-utilisateur-delete-dialog';
import { IProfilUtilisateur } from '../profil-utilisateur.model';
import { ProfilUtilisateurService } from '../service/profil-utilisateur.service';

@Component({
  selector: 'jhi-profil-utilisateur',
  templateUrl: './profil-utilisateur.html',
  imports: [
    RouterLink,
    FormsModule,
    FontAwesomeModule,
    AlertError,
    Alert,
    SortDirective,
    SortByDirective,
    TranslateDirective,
    TranslateModule,
    FormatMediumDatetimePipe,
  ],
})
export class ProfilUtilisateur implements OnInit {
  subscription: Subscription | null = null;
  readonly profilUtilisateurs = signal<IProfilUtilisateur[]>([]);

  sortState = sortStateSignal({});

  readonly router = inject(Router);
  protected readonly profilUtilisateurService = inject(ProfilUtilisateurService);
  // eslint-disable-next-line @typescript-eslint/member-ordering
  readonly isLoading = this.profilUtilisateurService.profilUtilisateursResource.isLoading;
  protected readonly activatedRoute = inject(ActivatedRoute);
  protected readonly sortService = inject(SortService);
  protected modalService = inject(NgbModal);

  constructor() {
    effect(() => {
      this.profilUtilisateurs.set(this.fillComponentAttributesFromResponseBody([...this.profilUtilisateurService.profilUtilisateurs()]));
    });
  }

  trackId = (item: IProfilUtilisateur): number => this.profilUtilisateurService.getProfilUtilisateurIdentifier(item);

  ngOnInit(): void {
    this.subscription = combineLatest([this.activatedRoute.queryParamMap, this.activatedRoute.data])
      .pipe(
        tap(([params, data]) => this.fillComponentAttributeFromRoute(params, data)),
        tap(() => {
          if (this.profilUtilisateurs().length === 0) {
            this.load();
          }
        }),
      )
      .subscribe();
  }

  delete(profilUtilisateur: IProfilUtilisateur): void {
    const modalRef = this.modalService.open(ProfilUtilisateurDeleteDialog, { size: 'lg', backdrop: 'static' });
    modalRef.componentInstance.profilUtilisateur = profilUtilisateur;
    // unsubscribe not needed because closed completes on modal close
    modalRef.closed
      .pipe(
        filter(reason => reason === ITEM_DELETED_EVENT),
        tap(() => this.load()),
      )
      .subscribe();
  }

  load(): void {
    this.queryBackend();
  }

  navigateToWithComponentValues(event: SortState): void {
    this.handleNavigation(event);
  }

  protected fillComponentAttributeFromRoute(params: ParamMap, data: Data): void {
    this.sortState.set(this.sortService.parseSortParam(params.get(SORT) ?? data[DEFAULT_SORT_DATA]));
  }

  protected refineData(data: IProfilUtilisateur[]): IProfilUtilisateur[] {
    const { predicate, order } = this.sortState();
    return predicate && order ? data.sort(this.sortService.startSort({ predicate, order })) : data;
  }

  protected fillComponentAttributesFromResponseBody(data: IProfilUtilisateur[]): IProfilUtilisateur[] {
    return this.refineData(data);
  }

  protected queryBackend(): void {
    const queryObject: any = {
      eagerload: true,
      sort: this.sortService.buildSortParam(this.sortState()),
    };
    this.profilUtilisateurService.profilUtilisateursParams.set(queryObject);
  }

  protected handleNavigation(sortState: SortState): void {
    const queryParamsObj = {
      sort: this.sortService.buildSortParam(sortState),
    };

    this.router.navigate(['./'], {
      relativeTo: this.activatedRoute,
      queryParams: queryParamsObj,
    });
  }
}
