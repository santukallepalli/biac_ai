import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Organization } from './models/organization.model';
import { environment } from '../../environments/environment';
import { Subject } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class OrganizationService {

   baseUrl = environment.adminApiUrl + 'api/admin/organization';

  private orgCreatedSubject = new Subject<any>();
  orgCreatedObservable = this.orgCreatedSubject.asObservable();

  private orgEditSubject = new Subject<any>();
  orgEditObservable = this.orgEditSubject.asObservable();

  constructor(private httpClient: HttpClient) { }

  addOrganization(organizationData: Organization) {
    return  this.httpClient.post(this.baseUrl, organizationData);
  }

  getOrganizations() {
    return  this.httpClient.get(this.baseUrl);
  }

  getOrganization(orgId: number) {
    return  this.httpClient.get(this.baseUrl + '/' + orgId);
  }

  getParentOrganizations() {
    return  this.httpClient.get(this.baseUrl + '/parentOrganizations');
  }

  getOrganizationUnits() {
    return  this.httpClient.get(this.baseUrl);
  }

  notifyOrganizationCreated( ) {
    this.orgCreatedSubject.next(true);
  }

  statusUpdationOrganization(orgId: number, orgStatus: boolean ) {
    return this.httpClient.get(this.baseUrl + '/orgStatusUpdation' + '?orgId=' + orgId + '&orgStatus=' + orgStatus );
  }
  editOrginization(orgId: number) {
    this.orgEditSubject.next(orgId);
  }
  getOrgDetails(orgId: number) {
    return this.httpClient.get(this.baseUrl  + '/' + orgId , {});
  }

  getOrgForEdit(orgId: number) {
    throw new Error('Method not implemented.');
  }

}
