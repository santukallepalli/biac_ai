export class StatutoryDetailsmodel{
    deviations:number;
    fitnessExpired:number;
    insureanceExpired:number;
    noofBusses:number;
    overAllScore:number;
    permitExpired:number;
    pollutionExpired:number;
    roadTaxExpired:number;
    validFitness:number;
    validInsureance:number;
    validPermit:number;
    validPollution:number;
    validRaodTax:number;
    vendorID:number;
    vendorName:string;
}
export class StatutoryDocReportmodel{
    fitnessExpired:number;
    fitnessNotSub:number;
    fitnessSub:number;
    insureanceExpired:number;
    insureanceNotSub:number;
    insureanceSub:number;
    noofBusses:number;
    permitExpired:number;
    permitNotSub:number;
    permitSub:number;
    pollutionExpired:number;
    pollutionNotSub:number;
    pollutionSub:number;
    raodTaxSub:number;
    roadTaxExpired:number;
    roadTaxNotSub:number;
    validFitness:number;
    validInsureance:number;
    validPermit:number;
    validPollution:number;
    validRaodTax:number;
    vendorID:number;
    vendorName:string;
}
export class VehicleDetailsReportModel{
    basicPremium:number;
    dateOfMfg:string;
    dateOfReg:string;
    fitnessIsValid:boolean;
    fitnessSubmitted:boolean;
    fitnessValidity:string;
    insureanceCompany:string;
    insureanceIsvalid:boolean;
    insureanceSunmitted:boolean;
    insureanceValidity:string;
    manfacture:string;
    permitIsValid:boolean;
    permitSubmitted:boolean;
    permitValidity:string;
    pollutionIsvalid:boolean;
    pollutionSumbitted:boolean;
    pollutionValidity:string;
    raodTaxValidity:string;
    registrationNumber:string;
    roadTaxIsvalid:boolean;
    roadTaxSubmitted:boolean;
    routeID:number;
    routeName:string;
    seatingCapacity:number;
    taxes:number;
    totalAmount:number;
    unitID:number;
    unitName:string;
    vehicleModel:string;
    vendorID:number;
    vendorName:string;
}

export class DocumentStatusModel{
    VendorID:number;
    VendorName:string;
}
export class DocstatuslstModel{
    VendorID:number;
    VehicleNumber:string;
    ExprieOn:string;
    Remarks:string;
    unitId:number;
}
export class FleetVendorsModel{
    contractorId:number;
    firmName:string;
    natureOfContractWork:string;
}




