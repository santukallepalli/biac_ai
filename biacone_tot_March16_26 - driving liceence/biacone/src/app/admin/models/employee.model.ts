import { Address } from './address.model';

export class Employee {
	employeeId: number;
	companyId: string;
	employeeCode: string;
	firstName: string;
	middleName: string;
	lastName: string;
	userName:string;
	gender: string;
	dob: Date;
	department: string;
	designation: string;
	status: boolean;
	mobile: number;
	email: string;
	unitId: string;
	roleId: number;
	roleName: string;
	departmentId: string;
	designationId: string;
	aadharNumber:number;
	isActive:string;
	addresses: Array<Address>;
}
