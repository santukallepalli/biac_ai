import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { VehiclePermit, VehiclePermimodel } from '../../../models/vehiclepermit.model';
import { VehiclePermitService } from '../../../services/vehiclepermit.service';
import { FirmRegistrationService } from '../../../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../../../vendor/models/firmregistration.model';
import { AuthService } from '../../../../auth.service';
import { VehicleRegistrationModel } from '../../../models/vehicleregistration.model';
import { VehicleRegistrationService } from '../../../services/vehicleregistration.service';
import { Router, ActivatedRoute } from '@angular/router';
@Component({
    selector: 'app-vehiclepermit-list',
    templateUrl: './vehiclepermit-list.component.html',
    styleUrls: ['./vehiclepermit-list.component.css']
})
export class VehiclepermitListComponent implements OnInit {

    @ViewChild(DataTableDirective, { static: false })
    dtElement: DataTableDirective;

    dtOptions: any = {};
    permitdetails: Array<VehiclePermimodel>;
    firmReglst: FirmRegistrationModel[] = [];
    dtTrigger: Subject<any> = new Subject();
    regdetails: Array<VehicleRegistrationModel>; vendorId = 0;
    constructor(private router: Router, private route: ActivatedRoute, private registrationService: VehicleRegistrationService, private permitService: VehiclePermitService, private firmegSerive: FirmRegistrationService, private authService: AuthService) {
        this.route.queryParams.subscribe(params => {
            this.vendorId = params["firmregId"];
        });
    }

    ngOnInit() {
        this.regdetails = [];
        this.permitdetails = [];
        this.retrievepermitdetails();
        this.getvenodrFirmList();
        this.retrieveRegistraiondetails();
        this.permitService.VehiclepermitCreatedObservable.subscribe((resp: boolean) => {
            if (resp) {
                this.retrievepermitdetails();
            }
        });
        this.registrationService.VehicleregistrationCreatedObservable.subscribe((resp: boolean) => {
            if (resp) {
                this.retrieveRegistraiondetails();
            }
        });
     
        this.dtOptions = {
            dom: 'Bfrtip',
            searching: true,
            buttons: [
                {
                    extend: 'print',
                    text: '  <i class="fa fa-print"></i> ',
                    titleAttr: 'Print'
                },
                {
                    extend: 'pdf',
                    title: 'Vehicle Permit',
                    filename: 'Vehicle_Permit',
                    exportOptions: {
                        columns: [0, 1, 2, 3, 4, 5, 6, 7]
                    },
                    text: '<i class="fa fa-file-pdf-o"></i> ',
                    orientation: 'landscape',
                    titleAttr: 'Pdf'

                }, {
                    extend: 'excel',
                    title: 'Vehicle Permit',
                    filename: 'Vehicle_Permit',
                    exportOptions: {
                        columns: [0, 1, 2, 3, 4, 5, 6, 7]
                    },
                    text: '<i class="fa fa-file-excel-o"></i> ',
                    titleAttr: 'Excel'
                }]


        };

    }
    retrievepermitdetails() {
        var unitID = this.authService.getUser().unitId;
        this.permitService.getallVehiclepermitbyunitId(unitID).subscribe((response: any) => {
            var regdata = response; this.permitdetails = [];
            regdata.forEach(element => {
                if (element.vendorId == this.vendorId) {
                    this.permitdetails.push(element);
                }
            });
            this.rerender();
        });
    }
    ngOnDestroy(): void {
        // Do not forget to unsubscribe the event
        this.dtTrigger.unsubscribe();
    }
    ngAfterViewInit(): void {
        this.dtTrigger.next();
    }
    rerender(): void {
        this.dtElement.dtInstance.then((dtInstance: DataTables.Api) => {
            // Destroy the table first
            dtInstance.destroy();
            // Call the dtTrigger to rerender again
            this.dtTrigger.next();
        });
    }
    editpermit(permitId: number) {
        this.permitService.editvehiclepermitRequest(permitId);
    }
    vehicleStatus(permitdata: VehiclePermimodel, status: boolean) {
        var vehiclStatus = status == true ? false : true;
        this.permitService.updatPermitStatus(permitdata.vehiclepermitId, vehiclStatus).subscribe((response: any) => {
            permitdata.isActive = vehiclStatus;
            this.rerender();
        });
    }
    retrieveRegistraiondetails() {
        var unitid = this.authService.getUser().unitId;
        this.registrationService.getVechilRegbyVendorId(this.vendorId).subscribe((response: any) => {
            this.regdetails = response;

        });
    }
    getvenodrFirmList() {
        this.firmegSerive.getallfirmregistration().subscribe((response: any) => {
            
            this.firmReglst = response;

        });
    }
    GetVendroName(vendorId: number) {
        for (const data of this.firmReglst) {
            if (data.contractorId == vendorId) {
                return data.firmName;
            }
        }
        return '';
    }
    GetVehicleRegNo(RegId: number) {
        for (const data of this.regdetails) {
            if (data.vehicleRegId == RegId) {
                return data.vehicleRegNo;
            }
        }
        return '';
    }
}

