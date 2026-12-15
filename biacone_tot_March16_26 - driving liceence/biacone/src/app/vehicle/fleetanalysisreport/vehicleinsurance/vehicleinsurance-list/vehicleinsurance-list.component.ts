import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { VehicleInsurance, VehicleInsuranceModel } from '../../../models/vehicleinsurance.model';
import { VehicleInsuranceService } from '../../../services/vehicleinsurance.service';
import { FirmRegistrationService } from '../../../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../../../vendor/models/firmregistration.model';
import { AuthService } from '../../../../auth.service';
import { VehicleRegistrationModel } from '../../../models/vehicleregistration.model';
import { VehicleRegistrationService } from '../../../services/vehicleregistration.service';
import { Router, ActivatedRoute } from '@angular/router';
@Component({
    selector: 'app-vehicleinsurance-list',
    templateUrl: './vehicleinsurance-list.component.html',
    styleUrls: ['./vehicleinsurance-list.component.css']
})
export class VehicleinsuranceListComponent implements OnInit {
    @ViewChild(DataTableDirective, { static: false })
    dtElement: DataTableDirective;

    dtOptions: any = {};
    insurancedetails: Array<VehicleInsuranceModel>;
    firmReglst: FirmRegistrationModel[] = [];
    dtTrigger: Subject<any> = new Subject();
    regdetails: Array<VehicleRegistrationModel>; vendorId = 0;
    constructor(private router: Router, private route: ActivatedRoute, private registrationService: VehicleRegistrationService, private insuranceService: VehicleInsuranceService, private firmegSerive: FirmRegistrationService, private authService: AuthService) {
        this.route.queryParams.subscribe(params => {
            this.vendorId = params["firmregId"];
        });
    }

    ngOnInit() {
        this.regdetails = [];
        this.insurancedetails = [];
        this.retrieveInsurancedetails();
        this.getvenodrFirmList();
        this.retrieveRegistraiondetails();
        this.insuranceService.VehicleinsuranceCreatedObservable.subscribe((resp: boolean) => {
            if (resp) {
                this.retrieveInsurancedetails();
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
                    title: 'Vehicleinsurance',
                    filename: 'Vehicleinsurance',
                    exportOptions: {
                        columns: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11]
                    },
                    text: '<i class="fa fa-file-pdf-o"></i> ',
                    orientation: 'landscape',
                    titleAttr: 'Pdf'

                }, {
                    extend: 'excel',
                    title: 'Vehicleinsurance',
                    filename: 'Vehicleinsurance',
                    exportOptions: {
                        columns: [0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11]
                    },
                    text: '<i class="fa fa-file-excel-o"></i> ',
                    titleAttr: 'Excel'
                }]


        };

    }
    retrieveInsurancedetails() {
        var unitID = this.authService.getUser().unitId;
        this.insuranceService.getallVehicleinsurancesbyUnitId(unitID).subscribe((response: any) => {           
            var regdata = response; this.insurancedetails = [];
            regdata.forEach(element => {
                if (element.vendorId == this.vendorId) {
                    this.insurancedetails.push(element);
                }
            });
            this.rerender();

        });
    }
    retrieveRegistraiondetails() {
        var unitid = this.authService.getUser().unitId;;
        this.registrationService.getVechilRegbyVendorId(this.vendorId).subscribe((response: any) => {
            this.regdetails = response;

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
    editInsurance(insuranceId: number) {
        this.insuranceService.editVehicleinsuranceRequest(insuranceId);
    }
    InsuranceStatus(insurance: VehicleInsuranceModel, status: boolean) {
        var vehiclStatus = status == true ? false : true;
        this.insuranceService.updatInsuranceStatus(insurance.vehicleInsuranceId, vehiclStatus).subscribe((response: any) => {
            insurance.isActive = vehiclStatus;
            this.rerender();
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
