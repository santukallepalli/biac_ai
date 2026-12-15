// This file can be replaced during build by using the `fileReplacements` array.
// `ng build --prod` replaces `environment.ts` with `environment.prod.ts`.
// The list of file replacements can be found in `angular.json`.

export const environment = {
  production: false,
   
    vmsApiUrl: 'https://biacone.com/biac-vms/',
    adminApiUrl: 'https://biacone.com/biac-admin/',
    //adminApiUrl: 'http://localhost:8090/biac-admin/',
    //vmsApiUrl: 'http://localhost:8080/biac-vms/',
    vehicleApiUrl: 'https://biacone.com/biac-vehicle/',
    //vehicleApiUrl: 'http://localhost:8082/biac-vehicle/',
  // fleetReport:'https://biacfar.deoappscenter.com/',
  dashboardApiUrl: 'http://biacdashboards.deoappscenter.com/',
  aiApiUrl: 'http://localhost:8000/biac-ai/',

  enableDebug: false
};

/*
 * For easier debugging in development mode, you can import the following file
 * to ignore zone related error stack frames such as `zone.run`, `zoneDelegate.invokeTask`.
 *
 * This import should be commented out in production mode because it will have a negative impact
 * on performance if an error is thrown.
 */
// import 'zone.js/dist/zone-error';  // Included with Angular CLI.
