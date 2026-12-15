export class LabourPassRequestModel{
    labourPassId:number;
    requestUnitId:number;
    contractorId:number;
    requestDate:string;
    purpose:string;
    workUnitId:number;
    letterNo:string;
    passFor:string;
    typeOfPass:string;
    passValidityMonths:string;
    name:string;
    village:string;
    vehicleNo:string;
    aadharNumber:string;
    mobileNo:string;
    photo:string;
    remarks:string;
    status:string;
    isActive:boolean;
    rejectedRemarks:string;
    submission:string;

}
export class Labourpasslistmodel{
    labourPassId:number;
    sno:number;
    name:string;
    village:string;
    vehicleNo:string;
    aadharNumber:string;
    mobileNo:string;
    photo:string;
    remarks:string;
}
