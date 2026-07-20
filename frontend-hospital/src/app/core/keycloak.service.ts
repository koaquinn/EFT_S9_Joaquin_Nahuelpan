import { Injectable } from '@angular/core';
import Keycloak from 'keycloak-js';
import { APP_CONFIG } from './app-config';

@Injectable({ providedIn: 'root' })
export class KeycloakService {
  private keycloak: Keycloak | null = null;

  async init(): Promise<boolean> {
    this.keycloak = new Keycloak({
      url: APP_CONFIG.keycloak.url,
      realm: APP_CONFIG.keycloak.realm,
      clientId: APP_CONFIG.keycloak.clientId
    });

    const authenticated = await this.keycloak.init({
      onLoad: 'login-required',
      pkceMethod: 'S256',
      checkLoginIframe: false
    });

    if (authenticated) {
      setInterval(() => this.keycloak?.updateToken(60).catch(() => this.login()), 30000);
    }
    return authenticated;
  }

  login(): void {
    this.keycloak?.login();
  }

  logout(): void {
    this.keycloak?.logout({ redirectUri: window.location.origin });
  }

  get token(): string | undefined {
    return this.keycloak?.token;
  }

  get username(): string {
    return (this.keycloak?.tokenParsed?.['preferred_username'] as string) ?? '';
  }

  get nombreCompleto(): string {
    return (this.keycloak?.tokenParsed?.['name'] as string) ?? this.username;
  }

  get roles(): string[] {
    return this.keycloak?.tokenParsed?.realm_access?.roles ?? [];
  }

  get autenticado(): boolean {
    return !!this.keycloak?.authenticated;
  }
}
