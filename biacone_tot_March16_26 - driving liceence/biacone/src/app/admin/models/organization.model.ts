import { Address } from './address.model';
import { OrganizationContact } from './orgcontact.model';
import { OrganizationAddress } from './orgaddress.model';
import { Contact } from './contact.model';

export class Organization {

	orgId: number;
	orgName: string ;
	orgDisplayName: string;
	orgDescription: string;
	orgStatus: string;
	orgCode: string;
	orgLocation: string;
	orgDivision: string;
	orgRemarks: string;
	isParentOrg: boolean;
	parentOrgId: number;
	orgWebsite: string;
	orgEmail: string;
	orgPhoneNo: string;
	orgLogo: string;
    contact: Contact;
    address: Address;
}
