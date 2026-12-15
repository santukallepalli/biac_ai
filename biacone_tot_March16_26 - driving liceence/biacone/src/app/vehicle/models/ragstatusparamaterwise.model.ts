export class Ragstatusparamaterwisemodel {
    parameterheadName:string;
    parameterheadId:number;
    ragstatusParameter:Ragstatusparamatersmodel[]=[];
}

export class Ragstatusparamatersmodel {
    parameterName:string;
    maxScore:number;
    obtained:number;
    remarks:string;
    notApplicable:boolean;
}
export class RagstatusparamaterStatusmodel {
    parameterName:string;
    ragPresentage:number;
    totalPoints:number;
    obtainedPoints:number;
    parameterId:number;
}

