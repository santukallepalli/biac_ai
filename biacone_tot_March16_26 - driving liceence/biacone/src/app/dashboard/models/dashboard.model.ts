export class TotalVisitorsModel{
    InCount:number;
    OutCount:number;
    RegisteredCount:number;
    Total:number;
}
export class UnitVisitorsModel{
    InCount:number;
    OutCount:number;
    RegCount:number;
    Total:number;
    UnitID:number;
    UnitName:string;
}
export class VisitorTypeVisitors{
    TypeName:string;
    RegCount:number;
    InCount:number;
    OutCount:number;
    Total:number;
    TypeID:number;
}

export class VisitorsDateModel{
    Date:string;
    InCount:number;
    OutCount:number;
    RegCount:number;
    Total:number;
}

export class VisitDetailsListModel{
    ComingFrom:string;
    Date:string;
    MobileNo:string;
    Name:string;
    VisitCompany:string;
    VisitorID:number;
}

export class UnitModel{
    // UnitID:number=0;
    // UnitName:string="IMS";
    //UnitFullName:string="Brandix Apparel India 1"
    UnitID:number=0;
    UnitName:string="IMS";
    UnitFullName:string="Integrated Management System"
}

export class MainScreenerModel{
    INV:number;
    OUTV:number;
    PENV:number;
    TOTEMP:number;
    TOTLAB:number;
    TOTORG:number;
    TOTV:number;
    TOTVEH:number;
    TOTVEN:number;
    INBNOUT:number;
    Msg:any;
}

export class ScreenerGraphModel{
    INV:number;
    OUTV:number;
    PENV:number;
    TOTEMP:number;
    TOTLAB:number;
    TOTORG:number;
    TOTV:number;
    TOTVEH:number;
    TOTVEN:number;
    Msg:any;
}

export class GraphAxisModel{
    Type:string;
    data:any;
}

export class PeersModel{
    UnitID:number;
    UnitName:string;
    VisitorTurnOut:number;
    TOTEMP:number;
    TOTLAB:number;
    TOTV:number;
    TOTVEH:number;
    TOTVEN:number;
}

export class VisitorInOutModel{
    VisitorName :string;
    Phonenumber  :string;
    Companyname  :string;
    VisitngPurpose  :string;
    WhomToMeet  :string;
    RequestedBy  :string;
}

export class MTotPassDetailsMain{
    TOTLAB :number;
    TOTW :number;
    TOTSUP :number;
    TOTVD :number;
    TOTVEH :number;
    Msg:any;
}

export class MPassALLDetails{
    TOTR :number;
    TOTIN :number;
    TOTOUT :number;
    Msg:any;
}

export class MVehicleRequestParamaters{
    UnitID  :number;
    TFromDate  :string;
    TToDate  :string;
    FromDate :string;
    Todate   :string;
    AINFromTime   :string;
    AINToTime  :string;
    AOutFromTime   :string;
    AOutTotime   :string;
    BINFromTime  :string;
    BINToTime   :string;
    BOutFromTime   :string;
    BOutTotime  :string;
    CINFromTime   :string;
    CINToTime   :string;
    COutFromTime  :string;
    COutTotime   :string;
}

export class MVehicleMainParamaters{
    UnitID  :number;
    TFromDate  :string;
    AINFromTime   :string;
    AINToTime  :string;
    AOutFromTime   :string;
    AOutTotime   :string;
    AOnTime   :string;
    BINFromTime  :string;
    BINToTime   :string;
    BOutFromTime   :string;
    BOutTotime  :string;
    BOnTime   :string;
    CINFromTime   :string;
    CINToTime   :string;
    COutFromTime  :string;
    COutTotime   :string;
    COnTime   :string;
}
export class MShiftWiseData{
    Shift :string;
    TOTIN :number;
    TOTOUT :number;
    TOTVEH :number;
    TOTONTIME:number;
}

export class MRouteWiseData{
    RouteName :string;
    Datetime :string;
}


