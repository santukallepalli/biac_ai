import { Component, OnInit, OnDestroy, ViewChild, AfterViewInit } from '@angular/core';
import { DataTableDirective } from 'angular-datatables';
import { Subject } from 'rxjs';
import { VehicleRegistration, VehicleRegistrationModel } from '../../../models/vehicleregistration.model';
import { VehicleRegistrationService } from '../../../services/vehicleregistration.service';
import { VendorbusesListComponent } from '../../vendorbuses/vendorbuses-list/vendorbuses-list.component';
import { FirmRegistrationService } from '../../../../vendor/services/firmregistration.service';
import { FirmRegistrationModel } from '../../../../vendor/models/firmregistration.model';
import { AuthService } from '../../../../auth.service';
import { Router, ActivatedRoute } from '@angular/router';
import { VehicleMasterModel } from '../../../models/vehiclemasters.model';
import { VehicleMastersService } from '../../../services/vehiclemasters.services';
import { MessageService } from 'primeng/api';
@Component({
    selector: 'app-vehicleregistration-list',
    templateUrl: './vehicleregistration-list.component.html',
    styleUrls: ['./vehicleregistration-list.component.css']
})
export class VehicleregistrationListComponent implements OnInit {

    @ViewChild(DataTableDirective, { static: false })
    dtElement: DataTableDirective;

    dtOptions: any = {};
    regdetails: Array<VehicleRegistrationModel>;

    dtTrigger: Subject<any> = new Subject();
    firmReglst: FirmRegistrationModel[] = []; vendorId = 0; unitid: any;
    vehiclemasterlst: VehicleMasterModel[] = [];
    constructor(private router: Router, private route: ActivatedRoute, private messageService: MessageService, private registrationService: VehicleRegistrationService, private firmegSerive: FirmRegistrationService, private authService: AuthService, private vehiclemasterServices: VehicleMastersService) {
        this.route.queryParams.subscribe(params => {
            this.vendorId = params["firmregId"];
        });
        this.unitid = this.authService.getUser().unitId;
    }

    ngOnInit() {

        this.regdetails = [];
        this.retrieveRegistraiondetails();
        this.getvenodrFirmList();
        this.VehicletypeMaters();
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
                    title: 'Vehicle Registration',
                    filename: 'Vehicleregistration',
                    exportOptions: {
                        columns: [0, 1, 2, 3, 4, 5, 6, 7]
                    }, text: '<i class="fa fa-file-pdf-o"></i> ',
                    orientation: 'landscape',
                    titleAttr: 'Pdf'

                }, {
                    extend: 'excel',
                    title: 'Vehicle Registration',
                    filename: 'Vehicleregistration',
                    exportOptions: {
                        columns: [0, 1, 2, 3, 4, 5, 6, 7]
                    },
                    text: '<i class="fa fa-file-excel-o"></i> ',
                    titleAttr: 'Excel'
                }]


        };

    }
    VehicletypeMaters() {
        this.vehiclemasterServices.getallVehicleMasterss().subscribe((masterlst: VehicleMasterModel[]) => {
            masterlst.forEach(data => {
                if (data.status == true) {
                    this.vehiclemasterlst.push(data);
                }
            });

        });
    }
    retrieveRegistraiondetails() {

        var unitID = this.authService.getUser().unitId;
        this.registrationService.getDetailsByVendorId(this.vendorId).subscribe((response: VehicleRegistrationModel[]) => {
            this.regdetails = [];
            // this.regdetails=response;
            response.forEach(element => {
                if (element.unitID == unitID) {
                    this.regdetails.push(element);
                }
            });
            console.log(this.regdetails);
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
    editRegistraion(regId: number) {
        this.registrationService.editVehicleregistrationRequest(regId);
    }
    vehicleStatus(RegistraionData: VehicleRegistrationModel, status: boolean) {
        var vehiclStatus = status == true ? false : true;
        this.registrationService.updatVehicleStatus(RegistraionData.vehicleRegId, vehiclStatus).subscribe((response: any) => {
            RegistraionData.isActive = vehiclStatus;
            this.messageService.add({ severity: 'success', summary: 'Vehicle Registraion update successfully', detail: '', sticky: false });
            this.registrationService.notifyVehicleregistrationCreated();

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
    GetVehicleTypeName(TypeID: number) {
        for (const data of this.vehiclemasterlst) {
            if (data.vehicleTypeID == TypeID) {
                return data.vehicleType;
            }
        }
        return '';
    }

}
