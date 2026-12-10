// Local development. Entra values are public identifiers (they appear in every sign-in URL),
// not secrets. Production values are injected by CI (environment.prod.ts placeholders).
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api',
  entra: {
    clientId: '9f9f60ca-3286-48f0-a5f6-0fcec4dc0b2c',
    authority: 'https://login.microsoftonline.com/ee01ab77-a35c-4c3a-80d5-b68fffeeaa97',
    redirectUri: 'http://localhost:4200/',
    apiScope: 'api://9f9f60ca-3286-48f0-a5f6-0fcec4dc0b2c/access_as_user',
  },
  ga4MeasurementId: '',
};
