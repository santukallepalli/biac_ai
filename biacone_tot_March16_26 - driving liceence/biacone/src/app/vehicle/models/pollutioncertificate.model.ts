export class PollutionCertificate {
    vehiclepollutionId: number;
    vendorId: number;
    vehicleRegId: number;
    pollutionValidity: Date;
    isPollutionSubmitted: boolean;
    isPollutionValid: boolean;
    isActive: boolean;
    createDate: Date;
    description: string;
    unitID:number;
    documentUpload:string;
}
export class PollutionCertificateModel {
    vehiclepollutionId: number;
    vendorId: number;
    vehicleRegId: number;
    pollutionValidity: Date;
    isPollutionSubmitted: boolean;
    isPollutionValid: boolean;
    isActive: boolean;
    createDate: Date;
    description: string;
    vendorName:string;
    vehicleRegNo:string;
    unitID:number;
    documentUpload:string;
}