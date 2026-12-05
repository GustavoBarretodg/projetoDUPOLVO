import { Component } from '@angular/core';
import { NavController, ToastController } from '@ionic/angular';
import { formatBRL } from 'src/app/shared/game-config';

interface Plan {
  key: string;
  name: string;
  price: number;
  color: string;
  highlight?: boolean;
  perks: string[];
}

// Planos de amostra - valores e beneficios ainda nao foram definidos.
const PLANS: Plan[] = [
  {
    key: 'silver',
    name: 'Silver',
    price: 9.9,
    color: '#8A9BAE',
    perks: [
      'Impressão ilimitada dos cartões em PDF',
      'Sem taxa de serviço nas apostas',
      'Aviso de resultado dos seus jogos',
    ],
  },
  {
    key: 'gold',
    name: 'Gold',
    price: 19.9,
    color: '#E0A526',
    highlight: true,
    perks: [
      'Tudo do Silver',
      'Prioridade nas cotas de bolão',
      'Estatísticas das dezenas mais sorteadas',
      'Suporte prioritário',
    ],
  },
  {
    key: 'diamante',
    name: 'Diamante',
    price: 39.9,
    color: '#2F89C5',
    perks: [
      'Tudo do Gold',
      'Cashback em todas as apostas',
      'Bolões exclusivos para assinantes',
      'Gerador de jogos inteligente',
    ],
  },
];

@Component({
  selector: 'app-planos',
  templateUrl: './planos.page.html',
  styleUrls: ['./planos.page.scss'],
})
export class PlanosPage {

  public plans = PLANS;

  constructor(
    private navCtrl: NavController,
    private toastCtrl: ToastController
  ) {}

  formatPrice(value: number): string {
    return formatBRL(value);
  }

  subscribe(plan: Plan) {
    this.toastCtrl.create({
      message: `Assinatura do plano ${plan.name} em breve!`,
      duration: 1800
    }).then(t => t.present());
  }

  goBack() {
    this.navCtrl.back();
  }
}
