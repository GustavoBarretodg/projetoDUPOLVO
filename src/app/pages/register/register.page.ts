import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ToastController } from '@ionic/angular';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-register',
  templateUrl: './register.page.html',
  styleUrls: ['./register.page.scss'],
})
export class RegisterPage implements OnInit {

  selectedRole: string = 'USER';

  constructor(
    private router: Router,
    private route: ActivatedRoute,
    private toastCtrl: ToastController,
    private authSvc: AuthService
) { }

  ngOnInit() {
    if (this.route.snapshot.queryParams['role'] === 'ADMIN') {
      this.selectedRole = 'ADMIN';
    }
  }

  goToLogin() {
    this.router.navigate(['/login']);
  }

  goHome() {
    this.router.navigate(['/']);
  }

  async onRegister(name: any, email: any, phone: any, password: any, city: any, birthDate: any) {
    if (!name.value.trim() || !email.value.trim() || !phone.value.trim() || !password.value.trim() || !city.value.trim() || !birthDate.value) {
      this.showToast('Favor preencher todos os campos!');
      return false;
    }

    if (!this.isAtLeast18(birthDate.value)) {
      this.showToast('É necessário ter 18 anos ou mais para se cadastrar.');
      return false;
    }

    let params: any = {
      name: name.value.trim(),
      email: email.value.trim(),
      phone: phone.value.trim(),
      password: password.value.trim(),
      role: this.selectedRole,
      city: city.value.trim(),
      birthDate: birthDate.value
    };

    this.authSvc.register(params).subscribe((res) => {
      if (res.message === 'email_already_exists') {
        this.showToast('Este e-mail já está cadastrado.');
        return;
      }
      if (res.message === 'city_admin_exists') {
        this.showToast(`Já existe um administrador em ${params.city}.`);
        return;
      }
      if (res.message === 'city_required') {
        this.showToast('Informe a cidade.');
        return;
      }
      if (res.message === 'birth_date_required' || res.message === 'birth_date_invalid') {
        this.showToast('Informe uma data de nascimento válida.');
        return;
      }
      if (res.message === 'underage') {
        this.showToast('É necessário ter 18 anos ou mais para se cadastrar.');
        return;
      }
      this.showToast('Usuário criado com sucesso!');
      this.router.navigate(['/login']);
    }, () => {
      this.showToast('Falha ao criar Usuário. Tente novamente.');
    });
  }

  // Confere 18 anos completos considerando mes/dia, nao so o ano.
  private isAtLeast18(birthDateValue: string): boolean {
    const birth = new Date(birthDateValue);
    if (isNaN(birth.getTime())) {
      return false;
    }

    const today = new Date();
    let age = today.getFullYear() - birth.getFullYear();
    const hasHadBirthdayThisYear =
      today.getMonth() > birth.getMonth() ||
      (today.getMonth() === birth.getMonth() && today.getDate() >= birth.getDate());

    if (!hasHadBirthdayThisYear) {
      age--;
    }

    return age >= 18;
  }

  showToast(msg: string) {
    this.toastCtrl.create({
      message: msg,
      duration: 2000
    }).then((toastData) => {
      toastData.present();
    });
  }

}
