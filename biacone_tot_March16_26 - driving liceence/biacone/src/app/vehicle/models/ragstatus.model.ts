export class RagStatusModel{
    noofBusses:number;
    ragStatusPresent:number;
    vendorID:number;
    vendorName:string;
    ambergranPrecentage:number;
    greenPrecentage:number;
    redPrecentage:number;
    ambergranList:any;
    greenList:any;
    redList:any;
    noofExceptionBusses:number;
}


export class RagStatusTableModel{
    sno:number;
    vendor:string;
    noofbus:string;
    ragstatus:RagStatusModel[]=[];
}

export class RagVehStatusDetailsModel{
    model:string;
    registrationNumber:string;
    vehRegID:number;
    routeID:number;
    routeNo:string;
    unitID:number;
    unitName:string;
}

