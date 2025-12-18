import { Component, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { UserRole } from '../../../shared/models/auth.model';

@Component({
  standalone: true,
  selector: 'app-login',
  imports: [FormsModule],
  templateUrl: './login.component.html',
})
export class LoginComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  roles: UserRole[] = ['ORGANISATOR', 'MEDEWERKER'];

  model: { username: string; role: UserRole | null } = {
    username: '',
    role: null,
  };

  onSubmit(form: NgForm): void {
    if (form.invalid || !this.model.role) return;
    this.auth.login(this.model.username, this.model.role);
    this.router.navigate(['/events']);
  }
}
