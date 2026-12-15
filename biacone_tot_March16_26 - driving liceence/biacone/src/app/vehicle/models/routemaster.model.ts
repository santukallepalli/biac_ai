export class RouteMasterModel {
    routeID: number;
    unitID: number;
    route_name: string;
    routecode: string;
    isactive: boolean
}

export class RouteTransModel {
    revisedID: any;
    route_ID: number;
    route_Name: string;
    disb: number;
    isIn: number
}
export class RevisedroutesModel {
    routeID: number;
    unitID: number;
    shiftID: number;
    revisedDate: string;
}