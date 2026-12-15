export class VisitorGateTransactionModel{
    visitorGateTransactionId:number;
    visitorId:number;
    date:string;
    gateStatus:string;
    gateCheckInAndCheckOut:string;
    unitID:number;
    visitingScheduleId:number;
}
export class VisitorUnitTransactionModel{
    visitorUnitTransactionId:number;
    visitorId:number;
    date:string;
    unitID:number;
    unitSStatus:string;
    unitCheckInAndCheckOut:string;
    visitingScheduleId:number;
}
export class AdditionalVisitorGateTransactionModel{
    additionalVisitorGateTransactionId:number;
    visitorId:number;
    additionalVisitorId:number;
    date:string;
    gateStatus:string;
    gateCheckInAndCheckOut:string;
    unitID:number;
}
export class AdditionalVisitorUnitTransactionModel{
    additionalVisitorUnitTransactionId:number;
    visitorId:number;
    additionalVisitorId:number;
    date:string;
    unitID:number;
    unitStatus:string;
    unitCheckInAndCheckOut:string;
}
export class MVisitorTransactionModel{
    Name:string;
    Date:string;
    Status:string;
    InOutTime:string;
}