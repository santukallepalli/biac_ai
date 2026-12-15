import { VisitingDetails } from './visitingDetails.model';


export class Visitor {
  visitorId: number;
  visitorFullName: string;
  gender: string;
  dob: string;
  email: string;
  phoneNo: string;
  alternatePhoneNo: string;
  visitorAddress: string;
  addressline1: string;
  addressline2: string;
  city: string;
  state: string;
  country: string;
  postalcode: string;
  companyname: string;
  companyaddress: string;
  companyphone: string;
  identityType: string;
  identityNo: string;
  status: string;
  aadharNumber: string;

  isVIP: string;
  ispersonVip: string;
  comingFrom: string;
    createdBy: string;
    createdDate: string;
    updatedBy: string;
    updatedDate: string;
    upload: string;

    nationality: string;
    passportNumber: string;
    visaType: string;
    visaNumber: string;
    profilePicture: string;
    nightPermission:boolean;
    visaExpiryDate:string;
    multipleEntry:boolean;
    singleEntry:boolean;
    idProofType:string;
    idProofNumber:string;
  visitingDetails: Array<VisitingDetails> = [];
  additionalVisitor:Array<AdditionalVisitor>=[];
  approveStatus:string;
  rejectedRemarks:string;
  interViewDoc:string;
  cleanerName:string;
  containerNo:string;
  visaFile:string;
  passportFile:string;
  cForm:string;
  vehicleType:string;
  betweenDays:number;

}
export class AdditionalVisitor {
  additionalVisitorId: number;
  personName: string;
  actualCheckIn: string;
  actualCheckOut: string;
  status:string;
  unitCheckIn:string;
  unitCheckOut:string;
  unitStatus:string;
  mainGateStatus:string;
  remarks:string;
 
}
