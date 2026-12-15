import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Parameter } from './models/parameter.model';

import { environment } from '../../environments/environment';


const configTypeUrl = environment.adminApiUrl + 'api/admin/configType';
const configUrl = environment.adminApiUrl + 'api/admin/config';

const StatusUpdateUrl = environment.adminApiUrl + 'api/admin/configStatusUpdation';


@Injectable({
  providedIn: 'root'
})
export class ParameterService {

  constructor(private httpClient: HttpClient) { }

  retrieveAllParametersData() {
    return this.httpClient.get(configUrl);
  }

  getConfigTypes() {
    return this.httpClient.get(configTypeUrl);
  }

  addConfigParam(configParam: Parameter) {
    return this.httpClient.post(configUrl, configParam);
  }

  // deleteConfigParam(configId: number) {
  //   return this.httpClient.delete(configUrl + '/' + configId);
  // }
  statusUpdationConfigParam(configId: number, status: Boolean ) {
    return this.httpClient.get(StatusUpdateUrl + '?configId=' + configId + '&status=' + status );

    
  }
  getDepartments() {
    return this.httpClient.get(configUrl + '/Department');
  }

  getDesignations() {
    return this.httpClient.get(configUrl + '/Designation');
  }

  getModules() {
    console.log('Modules...');
    return this.httpClient.get(configTypeUrl + '/modules');
  }

  getConfigParams(configTypeId: number) {
    return this.httpClient.get(configUrl + '/configId/' + configTypeId);
  }

    getSubModules(moduleId: number) {
    return this.httpClient.get(configTypeUrl + '/submodules/' + moduleId);
  }
  
}
