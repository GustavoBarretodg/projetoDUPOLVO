import { NgModule } from '@angular/core';
import { PreloadAllModules, RouterModule, Routes } from '@angular/router';
import { AuthGuard } from './guards/auth.guard';
import { AdminGuard } from './guards/admin.guard';
import { SuperAdminGuard } from './guards/superadmin.guard';

const routes: Routes = [
  {
    path: '',
    loadChildren: () => import('./pages/landing/landing.module').then(m => m.LandingPageModule)
  },
  {
    path: '',
    loadChildren: () => import('./pages/tabs/tabs.module').then(m => m.TabsPageModule)
  },
  {
    path: 'property-detail',
    canActivate: [AuthGuard],
    loadChildren: () => import('./pages/property-detail/property-detail.module').then(m => m.PropertyDetailPageModule)
  },
  {
    path: 'property-random',
    canActivate: [AuthGuard],
    loadChildren: () => import('./pages/property-random/property-random.module').then(m => m.PropertyRandomPageModule)
  },
  {
    path: 'property-unfolding',
    canActivate: [AuthGuard],
    loadChildren: () => import('./pages/property-unfolding/property-unfolding.module').then(m => m.PropertyUnfoldingPageModule)
  },
  {
    path: 'jogar',
    loadChildren: () => import('./pages/jogo/jogo.module').then(m => m.JogoPageModule)
  },
  {
    path: 'carrinho',
    loadChildren: () => import('./pages/carrinho/carrinho.module').then(m => m.CarrinhoPageModule)
  },
  {
    path: 'pagamento',
    loadChildren: () => import('./pages/pagamento/pagamento.module').then(m => m.PagamentoPageModule)
  },
  {
    path: 'login',
    loadChildren: () => import('./pages/login/login.module').then(m => m.LoginPageModule)
  },
  {
    path: 'register',
    loadChildren: () => import('./pages/register/register.module').then(m => m.RegisterPageModule)
  },
  {
    path: 'forgot',
    loadChildren: () => import('./pages/forgot/forgot.module').then(m => m.ForgotPageModule)
  },
  {
    path: 'change-password',
    loadChildren: () => import('./pages/change-password/change-password.module').then(m => m.ChangePasswordPageModule)
  },
  {
    path: 'conta',
    canActivate: [AuthGuard],
    loadChildren: () => import('./pages/conta/conta.module').then(m => m.ContaPageModule)
  },
  {
    path: 'planos',
    loadChildren: () => import('./pages/planos/planos.module').then(m => m.PlanosPageModule)
  },
  {
    path: 'meus-jogos',
    canActivate: [AuthGuard],
    loadChildren: () => import('./pages/meus-jogos/meus-jogos.module').then(m => m.MeusJogosPageModule)
  },
  {
    path: 'admin',
    canActivate: [AdminGuard],
    loadChildren: () => import('./pages/admin/admin.module').then(m => m.AdminPageModule)
  },
  {
    path: 'admin-global',
    canActivate: [SuperAdminGuard],
    loadChildren: () => import('./pages/superadmin/superadmin.module').then(m => m.SuperAdminPageModule)
  },
  {
    path: 'bolao',
    loadChildren: () => import('./pages/bolao/bolao.module').then(m => m.BolaoPageModule)
  },
  {
    path: 'dashboard',
    canActivate: [AuthGuard],
    loadChildren: () => import('./pages/dashboard/dashboard.module').then(m => m.DashboardPageModule)
  },
];

@NgModule({
  imports: [
    RouterModule.forRoot(routes, { preloadingStrategy: PreloadAllModules })
  ],
  exports: [RouterModule]
})
export class AppRoutingModule { }
