export class RagVehicleInspection{
    inspectionId: number;
    inspectionMasterId: number;
    obtained:number;
    effectiveDate:string;
    vehicleRegId: number;
    rootId: number;
    remarks:string;
    notapplicable:boolean;
    year:string;
    period:string;

}

export class RagVehicleInspectionmodel{
    inspectionId: number;
    inspectionMasterId: number;
    obtained:number;
    parameterParentName:string;
    maxMarks:number;
    remarks:string;
    sno:number;
    editing:boolean;
    notapplicable:boolean;

}