import { Routes } from '@angular/router';
import { Login } from './components/login/login';
import { Register } from './components/register/register';
import { Chat } from './components/chat/chat';
import { Admin } from './components/admin/admin';
import { Profile } from './components/profile/profile';
import { Starred } from './components/starred/starred';
import { JoinGroup } from './components/join-group/join-group';

export const routes: Routes = [
  { path: '', redirectTo: '/login', pathMatch: 'full' },
  { path: 'login', component: Login },
  { path: 'register', component: Register },
  { path: 'chat', component: Chat },
  { path: 'admin', component: Admin },
  {
    path: 'admin/analytics',
    loadComponent: () =>
      import('./components/admin-analytics/admin-analytics').then(m => m.AdminAnalytics)
  },
  { path: 'profile', component: Profile },
  { path: 'starred', component: Starred },
  { path: 'join/:code', component: JoinGroup }
];