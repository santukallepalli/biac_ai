import { NgIf } from "@angular/common";

export class shiftWiseVehicleStatusReportModel{
    unitname:string;
    totalVehicles:number;
    inAndOut:number;
    inAndOutPercentage:number;
}
export class TotalShiftVehicleStatusReportModel{
    totalVehicles:any;
    inAndOut:any;
    inAndOutPercentage:any;

}
export class VehicleEntryExistStatusModel{
    id:string;
    routeNo:string;
    empID:string;
    inAndOutTime:string;
    vehicleNumber:string;
    unitName:string;
    remarks:string;
}
export class VehicleStatusNotAvailableModel{
    routeNo:string;
    vehicleNo:string;
    vehicleID:number;
    deptID:number;
}
export class VehicleStatusReportModel{
    totalVehicles:number;
    incount:number;
    intransit:number;
    inPercentage:number;
    unitName:string;
}
export class VehicleEventsModel{
    idAutoEvents:number;
    idEmpSlot:number;
    dtEventReal:string;
    idReader:number;
    idDoor:number;
    idPanel:number;
    iEventType:number;
    iEventSubType:number;
    iEventSource:number;
    idCardSlot:number;
    eAlarmHandler:number;
    bCameraPopup:boolean;
    dtEventUpload:string;
    idEmpNum:number;
    iEventNum:number;
    idInput:number;
    idOutput:number;
    iSiteCode:number;
    iCardCode:string;
    tFullName:string;
    CameraId:number;
    wCarParkingSubGroup:number;
    iSiteCodeInt:number;
    TerminalId:number;
    remarks:string;
}
export class RouteNoModel{
    id:number;
    routeNo:string;
    vehicleNo:string;
}
export class VehicleEmployeeModel{
    iEmployeeNum:number;
    tFirstName:string;
    tMiddleName:string;
    tLastName:string;
    idDepartment:number;
    tAddress:string;
    dtEmpDate:string;
    tEmail:string;
    tTel:string
    tCodePIN:string;
    idAccessGroup:number;
    dtStartDate:string;
    dtStopDate:string;
    bValidDate:boolean;
    tFax:string;
    tMobile:string;
    tPosition:string;
    tCar:string;
    tNotes:string;
    bExtended:boolean;
    bHandicap:boolean;
    tHomeTel:string;
    vColor:string;
    bAntpImmun:boolean;
    imgPicture:string;
    idTimeGroup:Number;
    idOutputsGroup:number;
    bMasterUser:boolean;
}
export class VehicleReportRouteStatusModel{
    routeNumbers:string;
    unitName:string;
    incount:number;
    inPrecentage:number;

}