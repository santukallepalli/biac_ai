export class VehicleFitness {
    vehiclefitnessId: number;
    vendorId: number;
    vehicleRegId: number;
    fitnessValidity: Date;
    isFitnessSubmitted: boolean;
    isFitnessValid: boolean;
    isActive: boolean;
    createDate: Date;
    description: string;
    unitID:number;
    documentUpload:string;
}

export class VehicleFitnessModel {
    vehiclefitnessId: number;
    vendorId: number;
    vehicleRegId: number;
    fitnessValidity: Date;
    isFitnessSubmitted: boolean;
    isFitnessValid: boolean;
    isActive: boolean;
    createDate: Date;
    description: string;
    vendorName:string;
    vehicleRegNo:string;
    unitID:number;
    documentUpload:string;
}