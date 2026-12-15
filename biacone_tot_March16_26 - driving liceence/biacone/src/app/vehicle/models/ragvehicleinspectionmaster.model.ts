export class RagVehicleInspectionmaster {
    inspectionMasterId: number;
    paramaterParentId: number;
    parameterParentName:string;
    maxMarks:number;
    isActive: boolean;
    effectiveDate: string;
    effectiveToDate:string;
    remarks:string;
    sno:number;
    inspectionParameterId:number;
    editing:boolean;
}  

export class RagVehicleInspectionmasterModel {
    inspectionMasterId: number;
    inspectionParameterId: number;
    inspectionParameterName:string;
    maxMarks:number;
    isActive: boolean;
    effectiveDate: string;
    effectiveToDate:string;
    remarks:string;
    paramaterParentId:number;
   
}   