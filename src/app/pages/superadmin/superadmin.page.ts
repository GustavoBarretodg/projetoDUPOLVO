import { Component, OnInit } from '@angular/core';
import { AlertController, ToastController } from '@ionic/angular';
import { Router } from '@angular/router';
import { SuperAdminService } from '../../services/superadmin.service';
import { StorageService } from '../../services/storage.service';

@Component({
  selector: 'app-superadmin',
  templateUrl: './superadmin.page.html',
  styleUrls: ['./superadmin.page.scss'],
})
export class SuperAdminPage implements OnInit {

  pendingAdmins: any[] = [];
  loading = true;

  dashboard: any[] = [];
  dashboardLoading = true;

  month = SuperAdminPage.currentMonth();
  view: 'cities' | 'city' | 'cambista' = 'cities';

  cityDetail: any = null;
  cityLoading = false;

  cambistaDetail: any = null;
  cambistaLoading = false;

  hoveredBar: { city: string, label: string, value: number } | null = null;

  constructor(
    private superAdminSvc: SuperAdminService,
    private storage: StorageService,
    private router: Router,
    private alertCtrl: AlertController,
    private toastCtrl: ToastController
  ) {}

  ngOnInit() {
    this.loadPending();
    this.loadDashboard();
  }

  loadPending() {
    this.loading = true;
    this.superAdminSvc.getPendingAdmins().subscribe((res) => {
      this.pendingAdmins = res.data || [];
      this.loading = false;
    }, () => {
      this.showToast('Erro ao carregar pendentes');
      this.loading = false;
    });
  }

  private static currentMonth(): string {
    const d = new Date();
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
  }

  get monthLabel(): string {
    const [y, m] = this.month.split('-').map(Number);
    const name = new Date(y, m - 1, 1).toLocaleDateString('pt-BR', { month: 'long' });
    return `${name} de ${y}`;
  }

  onMonthChange(value: string) {
    if (!value) return;
    this.month = value;
    this.refresh();
  }

  refresh() {
    this.loadDashboard();
    if (this.view === 'city' && this.cityDetail) this.openCity(this.cityDetail.city);
    if (this.view === 'cambista' && this.cambistaDetail) this.openCambista(this.cambistaDetail);
  }

  loadDashboard() {
    this.dashboardLoading = true;
    this.superAdminSvc.getDashboard(this.month).subscribe((res) => {
      this.dashboard = res.data || [];
      this.dashboardLoading = false;
    }, () => {
      this.showToast('Erro ao carregar dashboard');
      this.dashboardLoading = false;
    });
  }

  // Escala comum do grafico: as duas series sao contagem de clientes.
  get chartMax(): number {
    return Math.max(1, ...this.dashboard.map(c => Math.max(c.markedClients, c.winnerClients)));
  }

  barWidth(value: number): string {
    return `${(value / this.chartMax) * 100}%`;
  }

  openCity(city: string) {
    this.view = 'city';
    this.cityLoading = true;
    this.superAdminSvc.getCityDetail(city, this.month).subscribe((res) => {
      this.cityDetail = res;
      this.cityLoading = false;
    }, () => {
      this.showToast('Erro ao carregar a cidade');
      this.cityLoading = false;
    });
  }

  openCambista(cambista: any) {
    this.view = 'cambista';
    this.cambistaLoading = true;
    this.superAdminSvc.getCambistaDetail(cambista.id, this.month).subscribe((res) => {
      this.cambistaDetail = res;
      this.cambistaLoading = false;
    }, () => {
      this.showToast('Erro ao carregar o cambista');
      this.cambistaLoading = false;
    });
  }

  backToCities() {
    this.view = 'cities';
    this.cityDetail = null;
  }

  backToCity() {
    this.view = 'city';
    this.cambistaDetail = null;
  }

  formatNumbers(numbers: number[]): string {
    return (numbers || []).map(n => (n < 10 ? '0' + n : '' + n)).join(' ');
  }

  async approveAdmin(admin: any) {
    const alert = await this.alertCtrl.create({
      header: 'Aprovar administrador',
      message: `Aprovar <strong>${admin.name}</strong> como administrador de <strong>${admin.city}</strong>?`,
      buttons: [
        { text: 'Cancelar', role: 'cancel' },
        {
          text: 'Aprovar',
          handler: () => {
            this.superAdminSvc.approveAdmin(admin.id, true).subscribe(() => {
              this.showToast(`${admin.name} aprovado com sucesso!`);
              this.loadPending();
              this.loadDashboard();
            }, () => this.showToast('Erro ao aprovar'));
          }
        }
      ]
    });
    await alert.present();
  }

  async rejectAdmin(admin: any) {
    const alert = await this.alertCtrl.create({
      header: 'Rejeitar administrador',
      message: `Rejeitar o cadastro de <strong>${admin.name}</strong> (${admin.city})?`,
      buttons: [
        { text: 'Cancelar', role: 'cancel' },
        {
          text: 'Rejeitar',
          cssClass: 'danger',
          handler: () => {
            this.superAdminSvc.approveAdmin(admin.id, false).subscribe(() => {
              this.showToast(`${admin.name} rejeitado.`);
              this.loadPending();
            }, () => this.showToast('Erro ao rejeitar'));
          }
        }
      ]
    });
    await alert.present();
  }

  async confirmReset() {
    const alert = await this.alertCtrl.create({
      header: 'Resetar banco de dados',
      message: 'Isso irá <strong>apagar todos os usuários e apostas</strong> (exceto sua conta). Tem certeza?',
      buttons: [
        { text: 'Cancelar', role: 'cancel' },
        {
          text: 'Apagar tudo',
          cssClass: 'danger',
          handler: () => {
            this.superAdminSvc.resetUsers().subscribe((res) => {
              this.showToast(`${res.deleted_users} usuários removidos.`);
              this.loadPending();
              this.loadDashboard();
            }, () => this.showToast('Erro ao resetar'));
          }
        }
      ]
    });
    await alert.present();
  }

  async logout() {
    await this.storage.removeItem('user');
    await this.storage.removeItem('token');
    this.router.navigate(['/login']);
  }

  showToast(msg: string) {
    this.toastCtrl.create({ message: msg, duration: 2500 }).then(t => t.present());
  }
}
