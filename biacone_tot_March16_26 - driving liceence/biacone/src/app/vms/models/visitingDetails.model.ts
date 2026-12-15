import { VisitingSchedule } from './visitingSchedule.model';

export class VisitingDetails {
  visitorDetailsId: number;
  visitorType: string;
  uniqueVisitingCode: string;
  visitingCompanyId: number;
  visitingPersonId: number;
 visitingPurpose: string;
 requestRegisteredEmpCode: string;
 whomToMeet: number;
 noOfVisitors: number;
 listOfVisitors: string;
 isMultiplePersonVisiting: string;
  isMaterial: string;
  blockStatus: string;
  phone: string;
 materialDescription: string;
 vehicleNo: string;
  reason: string;
 patientName: string;
 patientEmployeeCode: string;
 patientUnitId: number;
 typeOfVehicle: string;
 betweenDays: number;
  visitingSchedule: Array<VisitingSchedule> = [];

}
