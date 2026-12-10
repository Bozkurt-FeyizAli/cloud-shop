// Local development. Entra values are public identifiers, not secrets.
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api',
  entra: {
    clientId: '<CLIENT_ID>',
    authority: 'https://login.microsoftonline.com/<TENANT_ID>',
    redirectUri: 'http://localhost:4200',
    apiScope: 'api://<API_CLIENT_ID>/access_as_user',
  },
  ga4MeasurementId: '',
};
