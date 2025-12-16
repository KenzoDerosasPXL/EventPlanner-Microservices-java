import { Routes } from '@angular/router';
import { LoginComponent } from './features/auth/login/login.component';
import { EventListComponent } from './features/events/event-list/event-list.component';
import { EventDetailComponent } from './features/events/event-detail/event-detail.component';
import { EventCreateComponent } from './features/events/event-create/event-create.component';
import { authGuard } from './core/auth/auth.guard';
import { roleGuard } from './core/auth/role.guard';
import {EventEditComponent} from './features/events/event-edit/event-edit.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent },
  {
    path: '',
    pathMatch: 'full',
    redirectTo: 'events',
  },
  {
    path: 'events',
    component: EventListComponent,
    canActivate: [authGuard],
  },
  {
    path: 'events/new',
    component: EventCreateComponent,
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ORGANISATOR'] },
  },
  {
    path: 'events/:id',
    component: EventDetailComponent,
    canActivate: [authGuard],
  },
  {
    path: 'events/:id/edit',
    component: EventEditComponent, // see below
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ORGANISATOR'] }, // US2
  },
  // registrations, feedback routes here
  { path: '**', redirectTo: 'events' },
];
