// The __PLACEHOLDER__ values are replaced with sed by the CI pipeline at deploy time.
export const environment = {
  production: true,
  apiUrl: '__API_URL__',
  entra: {
    clientId: '__ENTRA_CLIENT_ID__',
    authority: 'https://login.microsoftonline.com/__ENTRA_TENANT_ID__',
    redirectUri: '__REDIRECT_URI__',
    apiScope: '__API_SCOPE__',
  },
  ga4MeasurementId: '__GA4_ID__',
};
