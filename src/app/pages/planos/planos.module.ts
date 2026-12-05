import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { IonicModule } from '@ionic/angular';
import { RouterModule, Routes } from '@angular/router';

import { PlanosPage } from './planos.page';

const routes: Routes = [
  {
    path: '',
    component: PlanosPage
  }
];

@NgModule({
  imports: [
    CommonModule,
    IonicModule,
    RouterModule.forChild(routes)
  ],
  declarations: [PlanosPage]
})
export class PlanosPageModule {}
