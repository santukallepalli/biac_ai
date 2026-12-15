import { Component, OnInit } from '@angular/core';
import { OrganizationService } from '../organization.service';
import { Organization } from '../models/organization.model';
import { General } from '../models/generalData.model';
import { OrganizationAddress } from '../models/orgaddress.model';
import { OrganizationContact } from '../models/orgcontact.model';
import { Address } from '../models/address.model';
import { Contact } from '../models/contact.model';
import { MessageService } from 'primeng/api';

@Component({
  selector: 'app-organization',
  templateUrl: './organization.component.html',
  styleUrls: ['./organization.component.css']
})
export class OrganizationComponent implements OnInit {
  organizationData: Organization;
  index = 0;
  showTabs;
  orgId = 0;
  organization: Organization;
  address: Address;
  contact: Contact;

    constructor(private orgService: OrganizationService, private messageService: MessageService) {
    this.organizationData = new Organization();
   }

  addedGeneralValues(genralData) {
    this.addGeneralData(genralData);
    this.index = 1;
  }

  addGeneralData(genralData: any) {
    genralData.organizationContact = [];
    genralData.organizationAddress = [];
    this.organizationData = genralData;
  }

  addedAddressValues(addressData: any) {
    this.organizationData.address = addressData;
    console.log('AddressDdata', this.organizationData);
    this.index = 2;
  }


  addedContactValues(contactData: any) {

      this.organizationData.contact = contactData;
      if (this.orgId) {
        this.organizationData.orgId = this.orgId;
      }
      console.log(this.organizationData);
      this.orgService.addOrganization(this.organizationData).subscribe((response: any) => {
          
          this.addSuccessMessage();
        this.clearForm();
        this.orgService.notifyOrganizationCreated();
      });

      this.index = 0;
  }

  ngOnInit() {
    this.showTabs = {
      one: true,
      two: true,
      three: true
    };
    this.organization = new Organization();
    this.orgService.orgEditObservable.subscribe((orgId: number) => {
      if (orgId) {
        this.orgId = orgId;
        this.orgService.getOrgDetails(orgId).subscribe((orgDetails: Organization) => {
            this.organization = orgDetails;
            this.address = this.organization.address;
            this.contact = this.organization.contact;
        });
      }
    });
  }

    clearForm() {
        this.organization = null;
        this.address = null;
        this.contact = null;
        this.orgId = undefined;
    }
    addSuccessMessage() {
        this.messageService.add({
            severity: 'success',
            summary: 'Mangae Organization added successfully.', detail: '', sticky: false
        });
    }

}
