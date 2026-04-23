import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import ProfilUtilisateurResolve from './route/profil-utilisateur-routing-resolve.service';

const profilUtilisateurRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/profil-utilisateur').then(m => m.ProfilUtilisateur),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/profil-utilisateur-detail').then(m => m.ProfilUtilisateurDetail),
    resolve: {
      profilUtilisateur: ProfilUtilisateurResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/profil-utilisateur-update').then(m => m.ProfilUtilisateurUpdate),
    resolve: {
      profilUtilisateur: ProfilUtilisateurResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/profil-utilisateur-update').then(m => m.ProfilUtilisateurUpdate),
    resolve: {
      profilUtilisateur: ProfilUtilisateurResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default profilUtilisateurRoute;
